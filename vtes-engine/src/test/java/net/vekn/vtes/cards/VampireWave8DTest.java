package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for all 20 Wave 8D Group 6 (V5) crypt vampires ({@code 200897}–{@code 201626}).
 */
class VampireWave8DTest {

    private static final String VAMP_YOUNG_CAP3 = "200312";     // Dan Murdock (cap 3, untitled)
    private static final String VAMP_SAMEDI_CAP8 = "200685";    // Jean Lisle (Samedi, cap 8)
    private static final String VAMP_ANARCH = "201528";         // Boleslaw Gutowski (Anarch, Malkavian, cap 6)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_MELEE = "100720";          // Flaming Candle / Tzimisce melee weapon (+1 str)
    private static final String CARD_TARGET_VITALS = "101942";  // Target Vitals (Aim)
    private static final String CARD_THEFT_VITAE = "101966";    // Theft of Vitae (Blood Sorcery [tha])
    private static final String CARD_KRC = "101053";            // Kine Resources Contested
    private static final String CARD_LOCATION = "100037";       // Alamut (Master: Location)

    @Test
    void madeleineBurnsOpposingPoolOnLeaveReadyAndMariePierreFollowupAndBlockRestriction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView madeleine = t.spawnVampire(t.alice(), "200897", 9);
        CardView mariePierre = t.spawnVampire(t.alice(), "200928", 4);
        CardView otherSamedi = t.spawnVampire(t.alice(), VAMP_SAMEDI_CAP8, 8);
        CardView oppOlder = t.spawnVampire(t.bob(), "201292", 7); // Sir Walter Nash (cap 7 > 4)
        CardView oppSmall = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 1);
        t.game().reconcile();

        // Madeleine: opposing minion leaves ready in combat -> Bob burns 1 pool
        int bobPoolBefore = t.bob().pool();
        CombatView cMad = t.startStandaloneCombat(madeleine, oppSmall);
        t.pushAndHandle(Events.changeMinionRegion(oppSmall.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        cMad.enterEndOfCombat();
        t.finishCombat();

        // Marie-Pierre cannot block older vampire (cap 7 > 4)
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), oppOlder);
        t.passActionImpulseTo(t.alice());
        assertThatThrownBy(() -> t.declareBlock(t.alice(), mariePierre))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.resolveCurrentActionUnblocked();

        // After combat involving another controlled Samedi, Marie-Pierre locks to enter combat with opposing minion
        t.enterMinionPhase(t.alice());
        t.startStandaloneCombat(otherSamedi, oppOlder);
        t.resolveHandStrikeCombat();
        assertThat(mariePierre.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET)).contains(oppOlder.id());
        t.playAction(t.alice(), "200928:followup_combat", t.alice(), mariePierre);
        assertThat(mariePierre.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentCombat()).isPresent();
    }

    @Test
    void martinoMateuszMatthewMikaelAndNitidasWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView martino = t.spawnVampire(t.alice(), "200944", 7);
        CardView mateusz = t.spawnVampire(t.alice(), "200959", 4);
        CardView matthew = t.spawnVampire(t.alice(), "200961", 7);
        CardView mikael = t.spawnVampire(t.alice(), "200988", 8);
        CardView nitidas = t.spawnTorporVampire(t.alice(), "201061", 5);
        nitidas.set(Attributes.LOCKED, false);
        CardView defender = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        for (int i = 0; i < 8; i++) {
            t.spawnHandCard(t.alice(), CARD_MAGNUM);
        }
        CardView aim = t.spawnLibraryCard(t.alice(), CARD_TARGET_VITALS);
        t.game().reconcile();

        // Martino: equipment costs 1 fewer pool
        Card magnum = t.game().cards().byId(CARD_MAGNUM);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), magnum, null, GameActionType.ACTION, martino, t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(1);

        // Matthew: activate -1 pool Master discount during master phase
        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), "200961:master_discount", t.alice(), matthew);
        Card locCard = t.game().cards().byId(CARD_LOCATION);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), locCard, null, GameActionType.MASTER, t.alice(), t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(1);

        // Mikael: +1 hand size (7 -> 8), cannot use Celerity, uses first Aim from library free on gun strike
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        mikael.set(Disciplines.CELERITY, "SUPERIOR");
        assertThat(CardRequirements.hasDiscipline("cel").test(t.game(), mikael)).isFalse();
        t.attachInPlayCard(t.alice(), mikael, CARD_MAGNUM);
        t.startCombatAtStep(mikael, defender, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "200988:search_aim", t.alice(), mikael);
        assertThat(aim.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentCombat().attachedEffects().stream()
                .anyMatch(e -> "101942:aim".equals(e.definitionId()))).isTrue();
        t.resolveHandStrikeCombat();

        // Nitidas: lock (even in torpor) for +1 hand size until EOT (8 -> 9, restored after discard phase)
        t.playAction(t.alice(), "201061:lock_hand_size", t.alice(), nitidas);
        assertThat(nitidas.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(9);

        // Mateusz: +1 stealth action costing 1 blood to become Black Hand
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200959:become_black_hand", mateusz, null);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(mateusz.blood()).isEqualTo(3);
        assertThat(Boolean.parseBoolean(mateusz.get(Card.BLACK_HAND))).isTrue();
    }

    @Test
    void nurielPorphyryScoutSerennaShalmathSilasWinterlichAndWiseFrogWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nuriel = t.spawnVampire(t.alice(), "201069", 8);
        CardView melee = t.attachInPlayCard(t.alice(), nuriel, CARD_MELEE);
        CardView porphyry = t.spawnVampire(t.alice(), "201130", 4);
        t.spawnVampire(t.alice(), "200979", 5); // Tremere master so Tremere slave Porphyry can act!
        CardView scout = t.spawnVampire(t.alice(), "201253", 8);
        CardView serenna = t.spawnVampire(t.bob(), "201266", 8);
        CardView shalmath = t.spawnVampire(t.alice(), "201274", 10);
        shalmath.set(Attributes.LOCKED, true);
        CardView silas = t.spawnVampire(t.alice(), "201287", 5);
        CardView winterlich = t.spawnVampire(t.alice(), "201471", 7);
        CardView wiseFrog = t.spawnVampire(t.alice(), "201472", 5);

        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        t.spawnInPlayCard(t.bob(), CARD_LOCATION);
        t.game().reconcile();

        // Scout: unlock phase burns 2 blood to lock prey's younger vampire; reactions cost +1 blood
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201253:unlock_lock", t.alice(), scout,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobYoung));
        assertThat(scout.blood()).isEqualTo(6);
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        Card reactCard = CardBuilder.create("sample:react").name("Sample React").type("Reaction").bloodCost(1).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), reactCard, null, GameActionType.REACTION, scout, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(2);

        // Shalmath unlocks once per turn and cannot use Celerity
        shalmath.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "201274:unlock", shalmath, null);
        assertThat(shalmath.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        shalmath.set(Disciplines.CELERITY, "INFERIOR");
        assertThat(CardRequirements.hasDiscipline("cel").test(t.game(), shalmath)).isFalse();

        // Winterlich: changelings cost 1 fewer pool while ready
        Card changeling = CardBuilder.create("sample:chg").name("Sample Changeling").type("Ally")
                .subtype("Changeling").poolCost(3).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), changeling, null, GameActionType.ACTION, winterlich, t.alice(), null, 0, 3, 0, 0)).poolCost())
                .isEqualTo(2);

        // Porphyry: Flight + +2 bleed vs location controller (1 + 2 = 3); Serenna burns 1 blood to reduce bleed by 2 (3 -> 1)
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), porphyry)).isTrue();
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), porphyry);
        assertThat(bleed.bleedAmount()).isEqualTo(3);
        t.passActionImpulse(t.alice());
        t.playAction(t.bob(), "201266:reduce_bleed", t.bob(), serenna);
        assertThat(serenna.blood()).isEqualTo(7);
        assertThat(bleed.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Nuriel: round-1 limited additional strike + +1 damage with melee weapon (1 str + 1 weapon + 1 Nuriel = 3)
        CombatView c1 = t.startCombatAtStep(nuriel, bobYoung, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), melee);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(t.damagePacketFor(bobYoung).initialAmount()).isEqualTo(3);
        t.finishCombat();

        CombatView c1Add = t.startCombatAtStep(nuriel, serenna, CombatStep.GAIN_ADDITIONAL_STRIKE, t.alice());
        t.playAction(t.alice(), "201069:add_strike", t.alice(), nuriel);
        assertThat(c1Add.additionalStrikes(nuriel.id())).isEqualTo(1);
        c1Add.enterEndOfCombat();
        t.finishCombat();

        // Wise Frog: first strike vs younger vampire (cap 3 < cap 5) -> Bob's 1-blood young vamp goes to torpor before striking back!
        CardView bobFragile = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 0);
        int frogBloodBefore = wiseFrog.blood();
        t.startCombatAtStep(wiseFrog, bobFragile, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobFragile.region()).isEqualTo(Region.TORPOR);
        assertThat(wiseFrog.blood()).isEqualTo(frogBloodBefore);

        // Silas: discard phase burn 1 blood for +1 discard phase action (1 -> 2)
        t.enterDiscardPhase(t.alice());
        t.playAction(t.alice(), "201287:discard_action", t.alice(), silas);
        assertThat(silas.blood()).isEqualTo(4);
        assertThat(t.alice().optionalInteger(Attributes.DISCARD_ACTIONS, 0)).isEqualTo(2);
    }

    @Test
    void boleslawAlineGilbertAbrahamAndCedrickWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView boleslaw = t.spawnVampire(t.alice(), VAMP_ANARCH, 6);
        CardView aline = t.spawnVampire(t.alice(), "201576", 7);
        aline.set(Attributes.LOCKED, true);
        CardView gilbert = t.spawnVampire(t.alice(), "201617", 7);
        CardView abraham = t.spawnVampire(t.alice(), "201623", 8);
        CardView cedrick = t.spawnVampire(t.alice(), "201626", 7);
        CardView nonTitled = t.spawnVampire(t.alice(), VAMP_YOUNG_CAP3, 3);
        CardView bobPrince = t.spawnVampire(t.bob(), "200107", 8); // Anson (2 votes)

        // Put a Boleslaw (Malkavian) on top of Alice's crypt
        CardView topCrypt = t.spawnCryptCard(t.alice(), VAMP_ANARCH);
        CardView thaCard = t.spawnHandCard(t.alice(), CARD_THEFT_VITAE);
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.game().reconcile();

        // Boleslaw: burn 1 blood during block attempt when stealth is needed, reveals copy of Boleslaw -> +1 stealth ([ANK 20231031]); action enters POST_ACTION for Aline!
        t.enterMinionPhase(t.alice());
        ActionView b1 = t.declareBleed(t.alice(), boleslaw);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bobPrince);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "201528:reveal_crypt", boleslaw, null);
        assertThat(boleslaw.blood()).isEqualTo(5);
        assertThat(b1.stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.POST_ACTION);

        // Aline: POST_ACTION opens for another controlled Anarch vampire's successful action -> player decides to burn 1 blood to unlock
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(aline.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), "201576:unlock", t.alice(), aline);
        t.passActionImpulse(t.alice());
        assertThat(aline.blood()).isEqualTo(6);
        assertThat(aline.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Outside POST_ACTION (and once-per-turn already spent), Aline cannot unlock even if locked again
        aline.set(Attributes.LOCKED, true);
        assertThat(t.alice().gameActionEntries().stream()
                .filter(e -> "201576:unlock".equals(e.definition().id()))
                .anyMatch(e -> e.definition().isUsable(t.game(), aline, t.alice())))
                .isFalse();

        // Abraham DuSable (non-Anarch): succeeding does NOT open POST_ACTION for Aline even on a fresh turn
        t.enterMinionPhase(t.alice());
        aline.set(Attributes.LOCKED, true);
        ActionView b2 = t.declareBleed(t.alice(), abraham);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobPrince).passActionImpulse(t.bob());
        t.playAction(t.alice(), "201623:discard_tha", t.alice(), abraham,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, thaCard));
        assertThat(b2.stealth()).isEqualTo(1);
        assertThat(thaCard.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();
        assertThat(aline.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Cedrick Calhoun: referendum fails -> goes to torpor after resolution
        t.playAction(t.alice(), CARD_KRC, cedrick, krc);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendum(t.bob(), bobPrince, VoteSide.AGAINST, 2);
        assertThat(cedrick.region()).isEqualTo(Region.TORPOR);

        // Gilbert Duane: influence phase burn 1 blood, removes top crypt card (Malkavian) -> makes nonTitled Anarch
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.playAction(t.alice(), "201617:influence_anarch", t.alice(), gilbert,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, nonTitled));
        assertThat(gilbert.blood()).isEqualTo(6);
        assertThat(topCrypt.region()).isEqualTo(Region.REMOVED);
        assertThat(nonTitled.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
    }
}
