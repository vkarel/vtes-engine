package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for all 20 Wave 8E Group 6 (V5) crypt vampires — completing Group 6 to 100%
 * special-text coverage ({@code 201627}–{@code 201786}).
 */
class VampireWave8ETest {

    private static final String VAMP_OLDER_NOS = "201649";      // Richard de Worde (Nosferatu, cap 8, unique)
    private static final String VAMP_YOUNG_CAP3 = "200312";     // Dan Murdock (cap 3)
    private static final String VAMP_MITHRAS = "201645";        // Mithras (G6)
    private static final String VAMP_CARDINAL = "200070";       // Ambrosio Luis Moncada (Cardinal)
    private static final String VAMP_TOREADOR = "201650";       // Rose Abawi (Toreador)
    private static final String ALLY_CARLTON = "100298";        // Carlton Van Wyk (Ally, life 2)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment)
    private static final String CARD_LOCATION = "100037";       // Alamut (Location, 2 pool)
    private static final String CARD_GANGREL_ACT = "100827";    // Gift of Proteus (Gangrel Action)

    @Test
    void evanKleinCoinFlipAndAdelinoRescueDiscountAndAdisaAndAyseWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView adelino = t.spawnVampire(t.alice(), "201635", 5);
        CardView olderTorpor = t.spawnTorporVampire(t.alice(), VAMP_OLDER_NOS, 0);
        CardView adisa = t.spawnVampire(t.alice(), "201636", 3);
        CardView ayse = t.spawnVampire(t.alice(), "201637", 2);
        CardView rusher = t.spawnVampire(t.alice(), "200512", 10); // Ghede (enter combat)
        CardView evan = t.spawnVampire(t.bob(), "201627", 5);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_CARLTON, 2);
        t.game().reconcile();

        // Adelino: rescuing older vampire (cap 8 > 5) costs 0 blood instead of 2
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), adelino, olderTorpor)).isEqualTo(0);

        // Evan Klein: directed action targeting Evan with TAILS fails immediately
        evan.set(Attributes.EVAN_KLEIN_FORCED_FLIP, "TAILS");
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200512:enter_combat", rusher, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, evan));
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Adisa: rushes ally, and skips next unlock after hunting
        t.playAction(t.alice(), "201636:enter_combat", adisa, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.resolveHandStrikeCombat();
        adisa.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, adisa, null);
        t.resolveCurrentActionUnblocked();
        assertThat(adisa.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // Ayse: spend 1 discard phase action to add 1 blood to Ayse
        t.enterDiscardPhase(t.alice());
        t.playAction(t.alice(), "201637:discard_blood", t.alice(), ayse);
        assertThat(ayse.blood()).isEqualTo(3);
        assertThat(t.alice().optionalInteger(Attributes.DISCARD_ACTIONS, 0)).isEqualTo(0);
    }

    @Test
    void dariaTheGuardianLadyScarlettMickeyAndReginaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView daria = t.spawnVampire(t.alice(), "201639", 5);
        CardView otherNos = t.spawnVampire(t.alice(), VAMP_OLDER_NOS, 8);
        CardView guardian = t.spawnVampire(t.bob(), "201641", 4);
        CardView scarlett = t.spawnVampire(t.alice(), "201643", 5);
        CardView mickey = t.spawnVampire(t.alice(), "201644", 5);
        CardView regina = t.spawnTorporVampire(t.alice(), "201648", 5);
        CardView bobOlder = t.spawnVampire(t.bob(), VAMP_CARDINAL, 10);
        t.game().reconcile();

        // Lady Scarlett Churchill satisfies Toreador card requirements
        assertThat(CardRequirements.meetsClanRequirement("Toreador").test(t.game(), scarlett)).isTrue();

        // Mickey Wheeler gets +1 strength (1 -> 2) in combat with older vampire (cap 10 > 5)
        assertThat(mickey.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        t.startStandaloneCombat(mickey, bobOlder);
        assertThat(mickey.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        t.resolveHandStrikeCombat();

        // Regina Blake (even in torpor) contributes 1 blood during PAY_COST toward a location card
        CardView locHand = t.spawnHandCard(t.alice(), CARD_LOCATION);
        Card loc = t.game().cards().byId(CARD_LOCATION);
        assertThat(CardCostCalculator.canPayEffectiveCost(new CostModifier.CostContext(
                t.game(), loc, locHand, GameActionType.MASTER, null, t.alice(), null, 0, 2, 0, 0))).isTrue();
        net.vekn.vtes.model.Entity reginaPay = net.vekn.vtes.model.Entity.builder()
                .id(java.util.UUID.randomUUID())
                .type(net.vekn.vtes.enums.EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "0")
                .attribute(Attributes.POOL_COST_REMAINING, "2")
                .attribute(Attributes.COST_PAYING_PLAYER, t.alice().id())
                .attribute(Attributes.COST_SOURCE_CARD, locHand.id())
                .build();
        t.game().registerEntity(reginaPay);
        t.game().view().set(Attributes.GAME_ACTION, reginaPay.id());
        t.game().view().setWindow(GameWindow.PAY_COST);
        t.game().reconcile();
        int alicePoolBeforeLoc = t.alice().pool();
        t.playAction(t.alice(), "201648:pay_location_blood", t.alice(), regina);
        assertThat(regina.blood()).isEqualTo(4);
        // After Regina pays 1 blood, auto-complete pays the remaining 1 pool from Alice (instead of 2)
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeLoc - 1);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        // Daria locks to give another Nosferatu +1 stealth when blocked; directed action by Daria costs +1 blood
        t.enterMinionPhase(t.alice());
        ActionView nosBleed = t.declareBleed(t.alice(), otherNos);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), guardian).passActionImpulse(t.bob());
        t.playAction(t.alice(), "201639:lock_stealth", t.alice(), daria);
        assertThat(daria.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(nosBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // The Guardian (bob) can retaliate into combat against otherNos after successful bleed against Bob!
        assertThat(guardian.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET)).contains(otherNos.id());
        t.playAction(t.bob(), "201641:retaliate_combat", t.bob(), guardian);
        assertThat(guardian.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentCombat().actingMinionId()).isEqualTo(otherNos.id());
        t.resolveHandStrikeCombat();

        // Daria directed action costs +1 blood
        daria.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), daria);
        t.resolveCurrentActionUnblocked();
        assertThat(daria.blood()).isEqualTo(4);

        // The Guardian cannot perform directed actions without a ready unique older Nosferatu
        guardian.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        assertThatThrownBy(() -> t.declareBleed(t.bob(), guardian))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void richardRoseRowenaSriSansaAndKeeganWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView richard = t.spawnVampire(t.alice(), "201649", 8);
        CardView rose = t.spawnVampire(t.alice(), "201650", 4);
        t.spawnVampire(t.alice(), VAMP_MITHRAS, 10);
        CardView rowena = t.spawnVampire(t.alice(), "201651", 7);
        CardView sri = t.spawnTorporVampire(t.alice(), "201652", 3);
        CardView mortalAlly = t.spawnAlly(t.alice(), ALLY_CARLTON, 1);
        mortalAlly.set(Card.SUBTYPE, "Mortal");
        CardView keegan = t.spawnVampire(t.alice(), "201659", 8);
        CardView gangrelAct = t.spawnHandCard(t.alice(), CARD_GANGREL_ACT);

        CardView bobCard = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        CardView werewolf = t.spawnAlly(t.bob(), ALLY_CARLTON, 3);
        werewolf.set(Card.SUBTYPE, "Werewolf");
        t.game().reconcile();

        // Sri Sansa (even in torpor) moves 1 blood to mortal ally during unlock (1 -> 2 life, 3 -> 2 blood)
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201652:unlock_transfer", t.alice(), sri,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, mortalAlly),
                CardTestHarness.Arg.of(Attributes.OPTION, "TO_ALLY"));
        assertThat(sri.blood()).isEqualTo(2);
        assertThat(mortalAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Rose Abawi gets +1 bleed while controlling Mithras (1 -> 2)
        t.enterMinionPhase(t.alice());
        ActionView roseBleed = t.declareBleed(t.alice(), rose);
        assertThat(roseBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Richard de Worde bleeds Bob -> looks at Bob's hand & burns 1 blood to discard bobCard
        t.declareBleed(t.alice(), richard);
        t.resolveCurrentActionUnblocked();
        t.playAction(t.alice(), "201649:discard_hand_card", t.alice(), richard,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobCard));
        assertThat(richard.blood()).isEqualTo(7);
        assertThat(bobCard.region()).isEqualTo(Region.ASH_HEAP);

        // Keegan unlocks optionally during POST_ACTION of a successful Gangrel action (once per turn)
        t.playCardAction(t.alice(), gangrelAct, 0, keegan);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(keegan.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), "201659:unlock", t.alice(), keegan);
        t.passActionImpulse(t.alice());
        assertThat(keegan.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Outside POST_ACTION / after once-per-turn use, Keegan cannot unlock even if locked again
        keegan.set(Attributes.LOCKED, true);
        assertThat(t.alice().gameActionEntries().stream()
                .filter(e -> "201659:unlock".equals(e.definition().id()))
                .anyMatch(e -> e.definition().isUsable(t.game(), keegan, t.alice())))
                .isFalse();

        // Rowena has 1 non-agg prevention per round AND combat-ends strike vs Werewolf
        CombatView cRow = t.startCombatAtStep(rowena, werewolf, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(cRow.attachedEffects().stream()
                .flatMap(e -> e.definition().preventionSpecs().stream())
                .anyMatch(p -> "201651:prevent".equals(p.grantId())))
                .isTrue();
        t.chooseCardStrike(t.alice(), StrikeKind.COMBAT_ENDS, rowena, "201651:werewolf_sce");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cRow.step()).isEqualTo(CombatStep.END_OF_COMBAT);
    }

    @Test
    void adrinoAnnabelleDonalDamianRextonAndSaankalaxtWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView adrino = t.spawnVampire(t.alice(), "201664", 8);
        CardView annabelle = t.spawnTorporVampire(t.alice(), "201693", 9); // locked in torpor!
        CardView toreador = t.spawnVampire(t.alice(), VAMP_TOREADOR, 4);
        CardView donal = t.spawnTorporVampire(t.alice(), "201695", 8); // locked in torpor
        CardView damian = t.spawnVampire(t.alice(), "201747", 8);
        t.spawnVampire(t.alice(), VAMP_CARDINAL, 10);
        CardView rexton = t.spawnVampire(t.alice(), "201770", 8);
        CardView saankalaxt = t.spawnVampire(t.alice(), "201786", 7);

        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_YOUNG_CAP3, 3);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_CARLTON, 2);
        CardView bobBig = t.spawnVampire(t.bob(), VAMP_OLDER_NOS, 8);
        CardView magnum = t.attachInPlayCard(t.bob(), bobBig, CARD_MAGNUM);
        t.game().reconcile();

        // Adrino has press-to-continue combat grant
        CombatView cAdr = t.startStandaloneCombat(adrino, bobBig);
        assertThat(cAdr.attachedEffects().stream()
                .flatMap(e -> e.definition().pressGrants().stream())
                .anyMatch(p -> "201664:press".equals(p.grantId())))
                .isTrue();
        t.resolveHandStrikeCombat();

        // Annabelle locked (even in torpor) gives other controlled Toreador +1 stealth
        t.enterMinionPhase(t.alice());
        assertThat(annabelle.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        ActionView torBleed = t.declareBleed(t.alice(), toreador);
        assertThat(torBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Donal O'Connor burns 1 blood to unlock during minion phase (even in torpor)
        t.playAction(t.alice(), "201695:unlock", donal, null);
        assertThat(donal.blood()).isEqualTo(7);
        assertThat(donal.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Damian gets +1 bleed while controlling ready Cardinal (1 -> 2)
        ActionView damBleed = t.declareBleed(t.alice(), damian);
        assertThat(damBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Rexton cannot be blocked by allies or capacity <= 3 vampires
        t.declareBleed(t.alice(), rexton);
        t.passActionImpulseTo(t.bob());
        assertThatThrownBy(() -> t.declareBlock(t.bob(), bobAlly))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.declareBlock(t.bob(), bobSmall))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.resolveCurrentActionUnblocked();

        // Saankalaxt steals .44 Magnum as a 1-blood D action
        t.playAction(t.alice(), "201786:steal_equipment", saankalaxt, null,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, magnum));
        t.resolveCurrentActionUnblocked();
        assertThat(saankalaxt.blood()).isEqualTo(6);
        assertThat(magnum.attachedToId()).contains(saankalaxt.id());
        assertThat(magnum.controllerId()).isEqualTo(t.alice().id());
    }
}
