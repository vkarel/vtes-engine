package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;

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
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 10C Group 3 crypt vampires (20 special-text Group 3 vampires:
 * {@code 200651}, {@code 200661}, {@code 200679}, {@code 200694}, {@code 200695}, {@code 200708},
 * {@code 200716}, {@code 200726}, {@code 200742}, {@code 200762}, {@code 200764}, {@code 200766},
 * {@code 200839}, {@code 200872}, {@code 200873}, {@code 200903}, {@code 200904}, {@code 200915},
 * {@code 200916}, {@code 200927}).
 */
class VampireWave10CTest {

    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Ranged Weapon, 2R)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_FLAK_JACKET = "100739";    // Flak Jacket (Non-Weapon Equipment)
    private static final String CARD_OUTCAST_MAGE = "101337";   // Outcast Mage (Ally, 2 pool)
    private static final String CARD_TASHA = "101943";          // Tasha Morgan (Retainer)
    private static final String CARD_TELEPATHIC = "101950";     // Telepathic Tracking ([aus] Combat)
    private static final String VAMP_CAM_SMALL = "200080";      // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_SABBAT = "200246";         // Carmen (Sabbat, cap 5)
    private static final String VAMP_BRUJAH = "200244";         // Carlak (Camarilla Brujah Prince, cap 8)
    private static final String VAMP_PRIMOGEN = "200103";       // Annabelle Triabell (Camarilla Primogen)

    @Test
    void ozzyJacobJasonJeremyMacNeilJeremyTalbotAndJohnPaleologusWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ozzy = t.spawnVampire(t.alice(), "200651", 8);
        CardView jason = t.spawnVampire(t.alice(), "200679", 8);
        CardView jeremyMac = t.spawnVampire(t.alice(), "200694", 8);
        CardView jeremyTalbot = t.spawnVampire(t.alice(), "200695", 2);
        CardView johnPaleo = t.spawnVampire(t.alice(), "200716", 9);
        CardView jacob = t.spawnVampire(t.bob(), "200661", 2);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 5);
        CardView aliceMaster = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.bob(), CARD_MAGNUM);
        t.spawnLibraryCard(t.bob(), CARD_MAGNUM);
        t.game().reconcile();

        // Jacob, The Glitch (200661): capacity 2 + 4 = 6 while controlled
        assertThat(jacob.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(6);

        // Jeremy MacNeil (ADV) [MERGED]: Baron title
        jeremyMac.set(Attributes.MERGED, true);
        assertThat(jeremyMac.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);

        // Unlock phase: Ozzy forced roll 1 -> +1 stealth; Jeremy Talbot even pool (30) -> +1 blood;
        // John Paleologus burns 2 blood to burn 1 pool from prey (Bob)
        ozzy.set(CryptCardHelpers.OZZY_FORCED_ROLL, 1);
        t.alice().set(Attributes.POOL, 30);
        t.advanceToNextUnlock(t.alice());
        assertThat(isProvidedUsable(t, jeremyTalbot, "200695:unlock_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "200695:unlock_blood", t.alice(), jeremyTalbot);
        assertThat(jeremyTalbot.blood()).isEqualTo(3);

        int bobPoolBefore = t.bob().pool();
        int johnBefore = johnPaleo.blood();
        assertThat(isProvidedUsable(t, johnPaleo, "200716:unlock_burn_prey_pool", t.alice())).isTrue();
        t.playAction(t.alice(), "200716:unlock_burn_prey_pool", t.alice(), johnPaleo);
        assertThat(johnPaleo.blood()).isEqualTo(johnBefore - 2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Jacob, The Glitch (200661): Alice (Bob's predator) spends master action & discards Blood Doll -> Bob redraws hand
        t.enterMasterPhase(t.alice(), 1);
        assertThat(isProvidedUsable(t, jacob, "200661:predator_hand_wipe", t.alice())).isTrue();
        t.playAction(t.alice(), "200661:predator_hand_wipe", t.alice(), jacob,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceMaster));
        assertThat(t.alice().masterActions()).isEqualTo(0);
        assertThat(aliceMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().hand()).allMatch(c -> CARD_MAGNUM.equals(c.optionalString(Attributes.CARD_ID).orElse(null)));

        // Minion phase: Ozzy roll 1 gives +1 stealth
        t.enterMinionPhase(t.alice());
        ActionView ozzyBleed1 = t.declareBleed(t.alice(), ozzy);
        assertThat(ozzyBleed1.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Ozzy forced roll 6 + Jeremy Talbot odd pool (29 -> burns 1 blood; advance through Bob's turn to a fresh Alice unlock)
        ozzy.set(CryptCardHelpers.OZZY_FORCED_ROLL, 6);
        t.game().view().set(Attributes.EDGE_HOLDER, (java.util.UUID) null);
        t.alice().set(Attributes.POOL, 29);
        t.advanceToNextUnlock(t.bob());
        t.advanceToNextUnlock(t.alice());
        assertThat(isProvidedUsable(t, jeremyTalbot, "200695:unlock_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "200695:unlock_blood", t.alice(), jeremyTalbot);
        assertThat(jeremyTalbot.blood()).isEqualTo(2);
        t.enterMinionPhase(t.alice());
        ActionView ozzyBleed6 = t.declareBleed(t.alice(), ozzy);
        assertThat(ozzyBleed6.bleedAmount()).isEqualTo(0); // 1 - 1
        t.resolveCurrentActionUnblocked();
        CombatView ozzyCombat = t.startStandaloneCombat(ozzy, bobSmall);
        assertThat(ozzyCombat.effectiveStrength(ozzy.id())).isEqualTo(2); // 1 + 1
        ozzyCombat.enterEndOfCombat();
        t.finishCombat();

        // Jason, The World's Voice (200679): once/action burn 1 blood for +1 bleed, AND blocker burns 1 blood after combat
        ActionView jasonAct = t.declareBleed(t.alice(), jason);
        int jasonBefore = jason.blood();
        assertThat(isProvidedUsable(t, jason, "200679:burn_for_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200679:burn_for_bleed", t.alice(), jason);
        assertThat(jason.blood()).isEqualTo(jasonBefore - 1);
        assertThat(jasonAct.bleedAmount()).isEqualTo(2);
        assertThat(isProvidedUsable(t, jason, "200679:burn_for_bleed", t.alice())).isFalse();
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        int blockerBefore = bobSmall.blood();
        t.declareBlock(t.bob(), bobSmall);
        t.passAllActionImpulse(); // blocked -> enters combat
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.resolveHandStrikeCombat(); // bobSmall takes 1 combat damage + 1 post-combat burn = 2
        assertThat(bobSmall.blood()).isEqualTo(blockerBefore - 2);

        // Jeremy MacNeil (ADV) (200694): D enter combat with younger predator/prey vampire (bobSmall cap 3 < 8)
        bobSmall.set(Attributes.BLOOD, 5);
        t.playAction(t.alice(), "200694:enter_combat_younger", jeremyMac, jeremyMac,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void joaquinJoshuaKahinaKatarinaKatherineKazimirLisaAndLucinaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView joaquin = t.spawnVampire(t.alice(), "200708", 9);
        CardView magnum = t.attachInPlayCard(t.alice(), joaquin, CARD_MAGNUM);
        CardView joshua = t.spawnVampire(t.alice(), "200726", 7);
        CardView kahina = t.spawnVampire(t.alice(), "200742", 9);
        CardView katarina = t.spawnVampire(t.alice(), "200762", 8);
        CardView katherine = t.spawnVampire(t.alice(), "200764", 4);
        CardView lisa = t.spawnVampire(t.alice(), "200839", 1);
        CardView lucina = t.spawnVampire(t.alice(), "200872", 5);
        CardView alicePrince = t.spawnVampire(t.alice(), VAMP_BRUJAH, 8);
        CardView kazimir = t.spawnVampire(t.bob(), "200766", 7);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 4);
        CardView allyCard = t.spawnHandCard(t.alice(), CARD_OUTCAST_MAGE);
        CardView ausCard = t.spawnHandCard(t.alice(), CARD_TELEPATHIC);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Lucina (200872): unlock phase with The Edge -> +1 blood (5 -> 6)
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.advanceToNextUnlock(t.alice());
        assertThat(lucina.blood()).isEqualTo(6);

        t.enterMinionPhase(t.alice());

        // Katherine Stoddard (200764): once/turn discard [aus] card and draw back up to hand size
        assertThat(isProvidedUsable(t, katherine, "200764:discard_aus_draw", t.alice())).isTrue();
        t.playAction(t.alice(), "200764:discard_aus_draw", t.alice(), katherine,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ausCard));
        assertThat(ausCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.HAND);
        assertThat(isProvidedUsable(t, katherine, "200764:discard_aus_draw", t.alice())).isFalse();

        // Katarina Kornfeld (200762): +1 stealth when another ready controlled vampire is a prince (alicePrince)
        assertThat(alicePrince.region()).isEqualTo(Region.READY);
        ActionView katBleed = t.declareBleed(t.alice(), katarina);
        assertThat(katBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Joaquin Murietta (200708): round 1 limited additional strike + long-range gun (+1 damage: 2R -> 3)
        CombatView joaqCombat = t.startStandaloneCombat(joaquin, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        joaqCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        int sabbatBefore = bobSabbat.blood();
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "200708:round1_additional_strike", joaquin, joaquin);
        assertThat(t.findCombatEffect("200708:add_strike_effect")).isNotNull();
        assertThat(joaqCombat.additionalStrikes(joaquin.id())).isEqualTo(1);
        joaqCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(bobSabbat.blood()).isEqualTo(sabbatBefore - 3);

        // Joshua Tarnopolski (200726): -1 ally/retainer cost + +2 strength vs Sabbat vampire (1 -> 3)
        Card allyDef = allyCard.card();
        CardCostCalculator.EffectiveCost joshCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), allyDef, allyCard, GameActionType.ACTION, joshua, t.alice(), null,
                        0, CardCostCalculator.parsePrintedCost(allyDef, Card.POOL_COST), 0, 0));
        assertThat(joshCost.poolCost()).isEqualTo(
                Math.max(0, CardCostCalculator.parsePrintedCost(allyDef, Card.POOL_COST) - 1));

        bobSabbat.set(Attributes.BLOOD, 5);
        CombatView joshCombat = t.startStandaloneCombat(joshua, bobSabbat);
        assertThat(joshCombat.effectiveStrength(joshua.id())).isEqualTo(3); // 1 + 2 vs Sabbat
        joshCombat.enterEndOfCombat();
        t.finishCombat();

        // Lisa Noble (200839): -1 strength on round 1 (1 -> 0); Lucina (200872): +1 strength vs cap <= 4 (1 -> 2)
        CombatView lisaCombat = t.startStandaloneCombat(lisa, bobSmall);
        assertThat(lisaCombat.effectiveStrength(lisa.id())).isEqualTo(0);
        lisaCombat.enterEndOfCombat();
        t.finishCombat();

        CombatView lucinaCombat = t.startStandaloneCombat(lucina, bobSmall);
        assertThat(lucinaCombat.effectiveStrength(lucina.id())).isEqualTo(2);
        lucinaCombat.enterEndOfCombat();
        t.finishCombat();

        // Kazimir Savostin (200766): gets 1 optional press when blocking
        t.declareBleed(t.alice(), joshua);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), kazimir);
        t.passAllActionImpulse(); // enters combat with Kazimir as defending blocker
        CombatView kazCombat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.passCombatImpulse(t.alice());
        t.pressFromEffect(t.bob(), "200766:combat", "200766:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(kazCombat.round()).isEqualTo(2);
        kazCombat.enterEndOfCombat();
        t.finishCombat();

        // Kahina the Sorceress (200742): +1 stealth political action inflicting 1 damage on corrupted minions
        StandardGameActions.addCorruptionCounter(bobSmall, t.alice().id(), 2);
        int bobSmallBefore = bobSmall.blood();
        t.playAction(t.alice(), "200742:corruption_ref", kahina, kahina);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), kahina, VoteSide.FOR, 1);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(bobSmall.blood()).isEqualTo(bobSmallBefore - 1); // 1 damage total despite 2 counters
    }

    @Test
    void lucindeMaldavisBaseAndAdvMarcusBaseAndAdvAndMarieFaucignyWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lucinde = t.spawnVampire(t.alice(), "200873", 8);
        CardView maldavisBase = t.spawnVampire(t.alice(), "200903", 4);
        CardView maldavisAdv = t.spawnVampire(t.alice(), "200904", 4);
        CardView marcusBase = t.spawnVampire(t.alice(), "200915", 10);
        CardView marie = t.spawnVampire(t.alice(), "200927", 7);
        CardView alicePrimogen = t.spawnVampire(t.alice(), VAMP_PRIMOGEN, 9);
        CardView aliceBrujah = t.spawnVampire(t.alice(), VAMP_BRUJAH, 8);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobPrimogen = t.spawnVampire(t.bob(), VAMP_PRIMOGEN, 9);
        CardView bobMarcusAdv = t.spawnVampire(t.bob(), "200916", 10);
        CardView bobRetainer = t.attachInPlayCard(t.bob(), bobSabbat, CARD_TASHA);
        CardView flakCard = t.spawnHandCard(t.alice(), CARD_FLAK_JACKET);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        // Marcus Vitel (ADV) (200916): fixed sect SABBAT; Maldavis (ADV) [MERGED]: Baron
        assertThat(bobMarcusAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        maldavisAdv.set(Attributes.MERGED, true);
        assertThat(maldavisAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);

        // Lucinde, Alastor (200873): unlock phase burn The Edge for +1 blood (8 -> 9)
        t.enterUnlockPhase(t.alice());
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        assertThat(isProvidedUsable(t, lucinde, "200873:unlock_burn_edge", t.alice())).isTrue();
        t.playAction(t.alice(), "200873:unlock_burn_edge", t.alice(), lucinde);
        assertThat(lucinde.blood()).isEqualTo(9);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();

        t.enterMinionPhase(t.alice());

        // Lucinde, Alastor (200873): D enter combat with opponent non-Camarilla vampire (bobSabbat)
        t.playAction(t.alice(), "200873:enter_combat_non_cam", lucinde, lucinde,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSabbat));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Maldavis (200903): -1 bleed vs Methuselah controlling a ready primogen (bobPrimogen -> 1 - 1 = 0)
        ActionView malBleed = t.declareBleed(t.alice(), maldavisBase);
        assertThat(malBleed.bleedAmount()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Maldavis (200903): any ready primogen (alicePrimogen) can burn 1 blood from Maldavis (+1 stealth D)
        int malBefore = maldavisBase.blood();
        t.playAction(t.alice(), "200903:primogen_burn_blood", alicePrimogen, maldavisBase,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, maldavisBase));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(maldavisBase.blood()).isEqualTo(malBefore - 1);

        // Maldavis (ADV) (200904): Primogen get +1 vote in referendums she calls (1 -> 2 votes)
        t.playFirstUsableAction(t.alice(), maldavisAdv, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(alicePrimogen)).isEqualTo(2);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        // Close POST_REFERENDUM window
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Marcus Vitel (200915): +1 stealth D action burning retainer (bobRetainer)
        t.playAction(t.alice(), "200915:burn_retainer", marcusBase, marcusBase,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobRetainer));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobRetainer.region()).isEqualTo(Region.ASH_HEAP);

        // Marcus Vitel (200915): ready Prince -> controlled Sabbat (Marie) gets +1 bleed vs Camarilla (bobPrimogen)
        ActionView marieBleed = t.declareBleed(t.alice(), marie);
        assertThat(marieBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Marcus Vitel (ADV) (200916): any Brujah (aliceBrujah) D enter combat with Marcus (ADV)
        t.playAction(t.alice(), "200916:rushed_by_brujah", aliceBrujah, bobMarcusAdv);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Marcus Vitel (ADV) [MERGED]: ready Sabbat -> Bob's Sabbat (bobSabbat) gets +1 bleed vs Alice (controls Camarilla)
        bobMarcusAdv.set(Attributes.MERGED, true);
        t.enterMinionPhase(t.bob());
        ActionView bobSabBleed = t.declareBleed(t.bob(), bobSabbat);
        assertThat(bobSabBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Marie Faucigny (200927): non-weapon equipment -1 cost + once/combat burn 1 blood to strike: dodge
        Card flakDef = flakCard.card();
        CardCostCalculator.EffectiveCost marieCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), flakDef, flakCard, GameActionType.ACTION, marie, t.alice(), null,
                        CardCostCalculator.parsePrintedCost(flakDef, Card.BLOOD_COST),
                        CardCostCalculator.parsePrintedCost(flakDef, Card.POOL_COST), 0, 0));
        int baseFlakTotal = CardCostCalculator.parsePrintedCost(flakDef, Card.BLOOD_COST)
                + CardCostCalculator.parsePrintedCost(flakDef, Card.POOL_COST);
        assertThat(marieCost.bloodCost() + marieCost.poolCost()).isEqualTo(Math.max(0, baseFlakTotal - 1));

        CombatView marieCombat = t.startStandaloneCombat(marie, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int marieBefore = marie.blood();
        t.playAction(t.alice(), "200927:dodge_ability", marie, marie);
        assertThat(marie.blood()).isEqualTo(marieBefore - 1);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(marie.blood()).isEqualTo(marieBefore - 1); // dodged Bob's hand strike!
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
