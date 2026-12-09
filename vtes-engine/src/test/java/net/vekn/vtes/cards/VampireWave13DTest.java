package net.vekn.vtes.cards;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 13D vampires (completing Any, G1, and G7 to 100%).
 */
class VampireWave13DTest {

    private static final String CARD_ANCILLA_EMP = "100065";
    private static final String CARD_BARRENS = "100135";
    private static final String CARD_DELAYING_TACTICS = "100519";
    private static final String CARD_MAJESTY = "101144";
    private static final String CARD_TORN_SIGNPOST = "101993";
    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String VAMP_BANU_HAQIM = "200162"; // Bajazet al-Nasir (Banu Haqim)
    private static final String VAMP_SABBAT = "200246"; // Carmen (Sabbat)
    private static final String VAMP_CAMARILLA = "200080"; // Andre LeRoux (Camarilla)

    private static boolean isProvidedUsable(CardTestHarness t, View provider, String actionId, View subject) {
        return subject.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, subject));
    }

    @Test
    void anyAndG1PartialsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 1. New Blood (201052): entering play during influence phase arms mandatory circle choice & crypt draw
        CardView cryptCard = t.spawnCryptCard(alice, "200001");
        CardView newBlood = t.spawnVampire(alice, "201052", 2);
        t.enterPhase(alice, Phase.INFLUENCE);
        t.pushAndHandle(Events.checkGameState());
        assertThat(isProvidedUsable(t, newBlood, "201052:choose_circle", alice)).isTrue();
        t.playAction(alice, "201052:choose_circle", alice, newBlood,
                Arg.of(VampireWave13DFactories.NEW_BLOOD_CIRCLE, "Chicago"));
        assertThat(newBlood.optionalString(VampireWave13DFactories.NEW_BLOOD_CIRCLE)).contains("Chicago");
        assertThat(newBlood.optionalString(Card.SUBTYPE)).contains("Chicago");
        assertThat(cryptCard.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(isProvidedUsable(t, newBlood, "201052:choose_circle", alice)).isFalse();

        // 2. Appolonius (200125): 1 optional press each combat
        CardView appolonius = t.spawnVampire(alice, "200125", 10);
        CardView bobVamp = t.spawnVampire(bob, "200001", 4);
        CombatView pressCombat = t.startCombatAtStep(appolonius, bobVamp, CombatStep.PRESS, alice);
        t.pressFromEffect(alice, "200125:combat", "200125:press", PressDirection.CONTINUE);
        assertThat(pressCombat.pressContinues()).isTrue();
        pressCombat.enterEndOfCombat();
        t.finishCombat();

        // 3. Cassandra, Magus Prime (200253): +1 hand size while ready
        int handSizeBefore = alice.effectiveHandSize();
        CardView cassandra = t.spawnVampire(alice, "200253", 10);
        assertThat(alice.effectiveHandSize()).isEqualTo(handSizeBefore + 1);
        cassandra.moveTo(Region.TORPOR);
        assertThat(alice.effectiveHandSize()).isEqualTo(handSizeBefore);

        // 4. Crusher (200304): once/combat dodge strike costing 1 blood
        CardView crusher = t.spawnVampire(alice, "200304", 9);
        CombatView dodgeCombat = t.startCombatAtStep(crusher, bobVamp, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(isProvidedUsable(t, crusher, "200304:dodge", crusher)).isTrue();
        int crusherBefore = crusher.blood();
        t.playAction(alice, "200304:dodge", crusher, crusher);
        assertThat(crusher.blood()).isEqualTo(crusherBefore - 1);
        assertThat(dodgeCombat.attachedEffects().stream()
                .anyMatch(e -> e.definition().strikeDefinition()
                        .map(s -> s.kind() == StrikeKind.DODGE)
                        .orElse(false)))
                .isTrue();
        assertThat(isProvidedUsable(t, crusher, "200304:dodge", crusher)).isFalse();
        dodgeCombat.enterEndOfCombat();
        t.finishCombat();

        // 5. Democritus (200335): Methuselah contesting a card with you burns 1 extra pool to avoid yielding
        CardView democritus = t.spawnVampire(alice, "200335", 10);
        CardView aliceBarrens = t.spawnInPlayCard(alice, CARD_BARRENS);
        CardView bobBarrens = t.spawnInPlayCard(bob, CARD_BARRENS);
        t.game().checkContest(bobBarrens);
        assertThat(aliceBarrens.isAnyContested()).isTrue();
        assertThat(bobBarrens.isAnyContested()).isTrue();
        t.advanceToNextUnlock(bob);
        int bobPoolBefore = bob.pool();
        t.playAction(bob, StandardGameActions.PAY_PERMANENT_CONTEST, bobBarrens, bobBarrens);
        assertThat(bob.pool()).isEqualTo(bobPoolBefore - 2);
        // Democritus's controller pays normal 1 pool
        t.advanceToNextUnlock(alice);
        int alicePoolBefore = alice.pool();
        t.playAction(alice, StandardGameActions.PAY_PERMANENT_CONTEST, aliceBarrens, aliceBarrens);
        assertThat(alice.pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(democritus.region()).isEqualTo(Region.READY);

        // 6. Masika (200950): during any Methuselah's discard phase, may unlock (even in torpor)
        CardView masika = t.spawnVampire(alice, "200950", 10);
        masika.set(Attributes.LOCKED, true);
        t.enterDiscardPhase(bob);
        assertThat(isProvidedUsable(t, masika, "200950:discard_unlock", alice)).isTrue();
        t.playAction(alice, "200950:discard_unlock", alice, masika);
        assertThat(masika.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Also works in torpor on next discard phase
        t.advanceToNextUnlock(alice);
        masika.moveTo(Region.TORPOR);
        masika.set(Attributes.LOCKED, true);
        t.enterDiscardPhase(alice);
        assertThat(isProvidedUsable(t, masika, "200950:discard_unlock", alice)).isTrue();
        t.playAction(alice, "200950:discard_unlock", alice, masika);
        assertThat(masika.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 7. Natasha Volfchek (201038): +1 stealth on political actions (0 on bleed)
        CardView natasha = t.spawnVampire(alice, "201038", 9);
        CardView ancilla = t.spawnHandCard(alice, CARD_ANCILLA_EMP);
        t.enterMinionPhase(alice);
        t.playFirstUsableAction(alice, natasha, ancilla);
        ActionView polAct = t.currentAction();
        assertThat(polAct.stealth()).isEqualTo(2);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(polAct.id());
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        ActionView bleedAct = t.declareBleed(alice, natasha);
        assertThat(bleedAct.stealth()).isZero();
    }

    @Test
    void g7PartialsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 8. Diana Iadanza (201694): during referendum she calls, burn 1 blood to cancel a reaction card as played
        CardView diana = t.spawnVampire(alice, "201694", 9);
        CardView bobVamp = t.spawnVampire(bob, VAMP_CAMARILLA, 3);
        CardView ancilla = t.spawnHandCard(alice, CARD_ANCILLA_EMP);
        CardView delaying = t.spawnHandCard(bob, CARD_DELAYING_TACTICS);
        t.enterMinionPhase(alice);
        t.playFirstUsableAction(alice, diana, ancilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        ref.set(Attributes.IMPULSE_PLAYER, bob.id());
        int dianaBefore = diana.blood();
        // Bob plays Delaying Tactics -> cancel window opens -> Alice uses Diana to cancel it
        t.chooseAction(bob, CARD_DELAYING_TACTICS, bobVamp, delaying);
        assertThat(isProvidedUsable(t, diana, "201694:cancel_referendum_reaction", alice)).isTrue();
        t.playAction(alice, "201694:cancel_referendum_reaction", alice, diana);
        t.passCancelWindow();
        assertThat(diana.blood()).isEqualTo(dianaBefore - 1);
        assertThat(delaying.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentReferendum()).isPresent();
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            PlayerView imp = t.game().view().player(cur.impulsePlayerId().orElseThrow());
            t.passReferendumImpulse(imp);
        }

        // 9. Djeneba (201782): in combat, strike cards cost opposing minion +1 blood/life (non-strike cards unaffected)
        CardView djeneba = t.spawnVampire(alice, "201782", 9);
        CardView majestyCard = t.spawnHandCard(bob, CARD_MAJESTY);
        CardView signpostCard = t.spawnHandCard(bob, CARD_TORN_SIGNPOST);
        CombatView djenebaCombat = t.startStandaloneCombat(djeneba, bobVamp);
        Card majestyDef = t.env().cards().byId(CARD_MAJESTY);
        Card signpostDef = t.env().cards().byId(CARD_TORN_SIGNPOST);
        CostModifier.CostContext strikeCtx = new CostModifier.CostContext(
                t.game(), majestyDef, majestyCard, GameActionType.COMBAT, bobVamp, bob, null, 0, 0, 0, 0);
        CostModifier.CostContext nonStrikeCtx = new CostModifier.CostContext(
                t.game(), signpostDef, signpostCard, GameActionType.COMBAT, bobVamp, bob, null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(strikeCtx).bloodCost()).isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(nonStrikeCtx).bloodCost()).isEqualTo(1);
        djenebaCombat.enterEndOfCombat();
        t.finishCombat();

        // 10. Ian Carfax (201697): once/turn after combat ends, may unlock if opposing minion is not ready
        CardView ian = t.spawnVampire(alice, "201697", 9);
        ian.set(Attributes.LOCKED, true);
        CombatView ianCombat = t.startStandaloneCombat(ian, bobVamp);
        bobVamp.moveTo(Region.TORPOR);
        ianCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(isProvidedUsable(t, ian, "201697:post_combat_unlock", alice)).isTrue();
        t.playAction(alice, "201697:post_combat_unlock", alice, ian);
        assertThat(ian.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Once per turn: a second combat this turn cannot unlock Ian again
        ian.set(Attributes.LOCKED, true);
        bobVamp.moveTo(Region.READY);
        CombatView ianCombat2 = t.startStandaloneCombat(ian, bobVamp);
        bobVamp.moveTo(Region.TORPOR);
        ianCombat2.enterEndOfCombat();
        t.finishCombat();
        assertThat(isProvidedUsable(t, ian, "201697:post_combat_unlock", alice)).isFalse();
        bobVamp.moveTo(Region.READY);

        // 11. Lucinde, Alastor (201700): master phase burn 1 blood to mark vampire; controlled Camarilla can enter combat (D)
        CardView lucinde = t.spawnVampire(alice, "201700", 10);
        CardView aliceCam = t.spawnVampire(alice, VAMP_CAMARILLA, 3);
        CardView bobTarget = t.spawnVampire(bob, VAMP_SABBAT, 5);
        t.advanceToNextUnlock(alice);
        t.enterMasterPhase(alice, 1);
        int lucindeBefore = lucinde.blood();
        assertThat(isProvidedUsable(t, lucinde, "201700:mark_vampire", alice)).isTrue();
        t.playAction(alice, "201700:mark_vampire", alice, lucinde,
                Arg.of(Attributes.TARGET_MINION, bobTarget));
        assertThat(lucinde.blood()).isEqualTo(lucindeBefore - 1);
        t.enterMinionPhase(alice);
        assertThat(isProvidedUsable(t, lucinde, "201700:enter_combat_marked", aliceCam)).isTrue();
        assertThat(isProvidedUsable(t, lucinde, "201700:self_enter_combat_marked", lucinde)).isTrue();
        t.playAction(alice, "201700:enter_combat_marked", aliceCam, lucinde,
                Arg.of(Attributes.TARGET_MINION, bobTarget));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 12. Molly MacDonald (201704): +1 vote and +1 bleed if prey controls a non-Camarilla vampire
        CardView molly = t.spawnVampire(alice, "201704", 10);
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        // Bob (prey) controls bobTarget (Sabbat -> non-Camarilla): Molly gets +1 bleed (1 base + 1 = 2)
        ActionView mollyBleed = t.declareBleed(alice, molly);
        assertThat(mollyBleed.bleedAmount()).isEqualTo(2);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(mollyBleed.id());
        // Vote bonus check
        ReferendumView mollyRef = ReferendumView.builder(t.game())
                .referendumDefinitionId(CARD_ANCILLA_EMP)
                .callingMinionId(molly.id())
                .callingPlayerId(alice.id())
                .build();
        assertThat(VampireSpecialRules.minionReferendumVoteBonus(t.game(), mollyRef, molly)).isEqualTo(1);
        // Burn Bob's non-Camarilla vampire -> Molly loses both bonuses
        bobTarget.moveTo(Region.ASH_HEAP);
        assertThat(VampireSpecialRules.minionReferendumVoteBonus(t.game(), mollyRef, molly)).isZero();
        t.game().removeEntity(mollyRef.id());
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        ActionView mollyBleed2 = t.declareBleed(alice, molly);
        assertThat(mollyBleed2.bleedAmount()).isEqualTo(1);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(mollyBleed2.id());

        // 13. Sreelekha (201687): if ready at start of your discard phase, +1 discard phase action (1 -> 2)
        CardView sreelekha = t.spawnVampire(alice, "201687", 8);
        t.enterDiscardPhase(alice);
        assertThat(alice.discardActions()).isEqualTo(2);
        sreelekha.moveTo(Region.TORPOR);
        t.advanceToNextUnlock(alice);
        t.enterDiscardPhase(alice);
        assertThat(alice.discardActions()).isEqualTo(1);

        // 14. Victoria Ash (201619): while ready, discard 1 card during bleed action to give acting Banu Haqim +1 bleed
        CardView victoria = t.spawnVampire(alice, "201619", 6);
        CardView banuHaqim = t.spawnVampire(alice, VAMP_BANU_HAQIM, 8);
        CardView discardFodder = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        ActionView bhBleed = t.declareBleed(alice, banuHaqim);
        int bhBleedBefore = bhBleed.bleedAmount();
        assertThat(isProvidedUsable(t, victoria, "201619:discard_for_bleed", alice)).isTrue();
        t.playAction(alice, "201619:discard_for_bleed", alice, victoria,
                Arg.of(Attributes.SOURCE_CARD, discardFodder));
        assertThat(discardFodder.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bhBleed.bleedAmount()).isEqualTo(bhBleedBefore + 1);
    }
}
