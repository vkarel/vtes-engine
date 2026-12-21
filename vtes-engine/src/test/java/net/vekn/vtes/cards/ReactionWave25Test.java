package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 25 — final 7 {@code Reaction} cards bringing {@code Reaction} to 100%:
 * <ul>
 *   <li>{@code 100432} — Coterie Tactics</li>
 *   <li>{@code 100534} — Determine</li>
 *   <li>{@code 100621} — Elder Michaelis's Hold</li>
 *   <li>{@code 100815} — Gestalt</li>
 *   <li>{@code 101049} — Kindred Coercion</li>
 *   <li>{@code 101058} — King's Favor</li>
 *   <li>{@code 102186} — Winged Second</li>
 * </ul>
 */
class ReactionWave25Test {

    // Jennie "Cassie247" Orne (Imbued, inn jud viz)
    private static final String IMBUED_VIZ = "200689";
    // Jeremy MacNeil (Vampire, Anarch, cap 8)
    private static final String VAMPIRE_ANARCH = "200694";
    // Hadrian Garrick (Vampire, Independent, cap 4)
    private static final String VAMPIRE_IND = "200558";

    @Test
    void shouldMarkAllSevenFinalReactionCardsImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : new String[]{"100432", "100534", "100621", "100815", "101049", "101058", "102186"}) {
            assertThat(t.cards().byId(id).isImplemented()).as("card %s implemented", id).isTrue();
        }
    }

    @Test
    void shouldCombineInterceptAndLockBothVampiresWithCoterieTactics() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_IND, 4);
        actor.set(Attributes.STEALTH, 2);
        CardView blocker = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        blocker.set(Attributes.INTERCEPT, 1);
        CardView partner = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        partner.set(Attributes.INTERCEPT, 1);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        CardView coterie = t.spawnHandCard(t.bob(), "100432");
        t.playAction(t.bob(), "100432", blocker, coterie,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, partner));

        ActionView action = t.currentAction();
        assertThat(action.blockingMinionId()).contains(blocker.id());
        assertThat(action.intercept()).isEqualTo(2);

        // Block succeeds -> both lock before combat and Bob chooses which vampire becomes the blocker
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        if (t.game().view().currentGameAction().isPresent()) {
            t.provideArg(t.bob(), Attributes.TARGET_MINION, partner.id().toString());
        }
        assertThat(blocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(partner.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        if (t.game().view().currentCombat().isPresent()) {
            assertThat(t.game().view().currentCombat().get().defendingMinionId()).isEqualTo(partner.id());
            t.resolveHandStrikeCombat();
        }
    }

    @Test
    void shouldBounceBleedAndCancelActionWithDetermine() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView imbued = t.spawnVampire(t.bob(), IMBUED_VIZ, 5);
        imbued.set(Attributes.LIFE, 5);
        imbued.set(Attributes.CONVICTION, 2);
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 6);

        // 1. Bounce Alice's bleed on Bob to Bob's predator's predator (Carol)
        t.enterMinionPhase(t.alice());
        int carolPoolBefore = t.carol().pool();
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        CardView det1 = t.spawnHandCard(t.bob(), "100534");
        t.playAction(t.bob(), "100534:bounce", imbued, det1);
        assertThat(imbued.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);
        assertThat(t.currentAction().targetPlayerId()).contains(t.carol().id());

        t.resolveCurrentActionUnblocked();
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 1);

        // 2. Cancel an action card played by predator's vampire during CANCEL_WINDOW
        imbued.set(Attributes.LOCKED, false);
        CardView actor2 = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 6);
        CardView actionCard = t.spawnHandCard(t.alice(), "100999"); // Intimidation [pre]
        t.chooseAction(t.alice(), "100999", actor2, actionCard);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        CardView det2 = t.spawnHandCard(t.bob(), "100534");
        t.playAction(t.bob(), "100534:cancel", imbued, det2);
        assertThat(imbued.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(StandardGameActions.convictionCount(imbued)).isZero();
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void shouldAttachElderMichaelissHoldIncreaseModifierCostAndDiscardToBurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 6);
        CardView reactor = t.spawnVampire(t.bob(), VAMPIRE_IND, 4);
        // Put Conditioning (100401, Action Modifier) in Alice's ash heap
        CardView ashMod = t.spawnAshHeapCard(t.alice(), "100401");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        CardView hold = t.spawnHandCard(t.bob(), "100621");
        t.playAction(t.bob(), "100621", reactor, hold,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ashMod));

        assertThat(reactor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hold.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hold.controllerId()).isEqualTo(t.alice().id());
        assertThat(ashMod.attachedToId()).contains(hold.id());

        // Conditioning now costs Alice's vampires +1 additional blood (base 1 -> 2)
        Card condCard = t.cards().byId("100401");
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                t.game(), condCard, null, GameActionType.MODIFIER,
                actor, t.alice(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(ctx).bloodCost()).isEqualTo(2);

        t.resolveCurrentActionUnblocked();

        // During Alice's discard phase, discard a copy of Conditioning to burn Elder Michaelis's Hold
        t.enterDiscardPhase(t.alice());
        CardView handCopy = t.spawnHandCard(t.alice(), "100401");
        t.playAction(t.alice(), "100621:discard_burn", t.alice(), hold,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, handCopy));

        assertThat(hold.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashMod.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(handCopy.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldGrantInterceptAndShareDisciplinesWithSuperiorGestalt() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 6);
        actor.set(Attributes.STEALTH, 2);

        CardView bb1 = t.spawnVampire(t.bob(), VAMPIRE_IND, 4);
        bb1.set(Card.CLAN, "Blood Brothers");
        bb1.set(Card.SUBTYPE, "Torrance");
        bb1.set(Disciplines.SANGUINUS, "SUPERIOR");
        CardView bb2 = t.spawnVampire(t.bob(), VAMPIRE_IND, 4);
        bb2.set(Card.CLAN, "Blood Brothers");
        bb2.set(Card.SUBTYPE, "Torrance");
        bb2.set(Disciplines.FORTITUDE, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bb1);
        t.passActionImpulseTo(t.bob());

        CardView gestalt = t.spawnHandCard(t.bob(), "100815");
        t.playAction(t.bob(), "100815:sup", bb1, gestalt,
                CardTestHarness.Arg.of(Attributes.TARGET_MINIONS, bb1.id() + "," + bb2.id()));

        assertThat(bb1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(bb2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t.currentAction().intercept()).isEqualTo(2);
        // bb1 temporarily has bb2's superior Fortitude during the action
        assertThat(CardRequirements.vampireWithSuperior("for").test(t.game(), bb1)).isTrue();
    }

    @Test
    void shouldForceAbstainWithKindredCoercionAndPutKingsFavorInPlay() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMPIRE_ANARCH, 6);
        caller.set(Attributes.TITLE, Title.PRINCE); // 2 votes
        CardView youngerVoter = t.spawnVampire(t.carol(), VAMPIRE_IND, 4);
        youngerVoter.set(Attributes.TITLE, Title.PRIMOGEN); // 1 vote
        CardView elderVoter = t.spawnVampire(t.carol(), VAMPIRE_ANARCH, 7);
        elderVoter.set(Attributes.TITLE, Title.PRIMOGEN); // 1 vote (not coerced)
        CardView reactor = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        reactor.set(Disciplines.DOMINATE, "INFERIOR");
        CardView guruhi = t.spawnVampire(t.bob(), VAMPIRE_IND, 1);
        guruhi.set(Card.CLAN, "Guruhi");

        // Call Kine Resources Contested (101056) — starts with 1 inherent vote FOR
        t.enterMinionPhase(t.alice());
        CardView krc = t.spawnHandCard(t.alice(), "101056");
        t.playAction(t.alice(), "101056", caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse()
                .provideArg(t.alice(), Attributes.ALLOCATIONS, t.bob().id() + "=2," + t.carol().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Advance referendum impulse to Carol so Carol casts 2 votes AGAINST (1 younger, 1 elder)
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.castVotes(t.carol(), youngerVoter, VoteSide.AGAINST, 1);
        t.castVotes(t.carol(), elderVoter, VoteSide.AGAINST, 1);
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(2);

        // Pass impulse around to Bob so Bob plays Kindred Coercion [dom] on youngerVoter
        t.passReferendumImpulse(t.carol());
        t.passReferendumImpulse(t.alice());
        CardView coercion = t.spawnHandCard(t.bob(), "101049");
        t.playAction(t.bob(), "101049:inf", reactor, coercion,
                CardTestHarness.Arg.of(Attributes.TARGET_MINIONS, youngerVoter.id().toString()));
        assertThat(reactor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(ref.isForcedToAbstain(youngerVoter.id())).isTrue();
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(1);

        // Bob's Guruhi plays King's Favor (+3 votes) and casts 3 votes FOR:
        // effective FOR = 1 (inherent) + 3 = 4 vs 1 AGAINST => margin = 3 <= 3 -> enters play!
        CardView kingsFavor = t.spawnHandCard(t.bob(), "101058");
        t.playAction(t.bob(), "101058", guruhi, kingsFavor);
        t.resolveReferendum(t.bob(), guruhi, VoteSide.FOR, 3);

        assertThat(kingsFavor.region()).isEqualTo(Region.IN_PLAY);

        // Acting vampire (caller) cannot block guruhi while King's Favor is in play
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), guruhi);
        assertThat(t.currentAction().isBlockingForbidden(caller)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Burn King's Favor during any unlock phase to steal up to 3 blood from caller to guruhi
        t.enterUnlockPhase(t.carol());
        int callerBloodBefore = caller.optionalInteger(Attributes.BLOOD, 0);
        int guruhiBloodBefore = guruhi.optionalInteger(Attributes.BLOOD, 0);
        t.playAction(t.bob(), "101058:burn_steal", t.bob(), kingsFavor,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "3"));

        assertThat(kingsFavor.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(caller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(callerBloodBefore - 3);
        assertThat(guruhi.optionalInteger(Attributes.BLOOD, 0)).isGreaterThan(guruhiBloodBefore);
    }

    @Test
    void shouldLockFlightMinionAndDealStrikeDamageWithWingedSecond() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView attacker = t.spawnVampire(t.alice(), VAMPIRE_IND, 5);
        CardView defenderInCombat = t.spawnVampire(t.bob(), VAMPIRE_IND, 5);
        CardView second = t.spawnVampire(t.bob(), VAMPIRE_ANARCH, 5);
        second.set(Disciplines.FLIGHT, "INFERIOR");

        t.startCombatAtStep(attacker, defenderInCombat, CombatStep.BEFORE_RANGE, t.bob());
        CardView ws = t.spawnHandCard(t.bob(), "102186");
        t.playAction(t.bob(), "102186", second, ws);

        assertThat(second.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ws.region()).isEqualTo(Region.ASH_HEAP);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Answer Winged Second's interactive strike choice with a hand strike
        t.provideArg(t.bob(), Attributes.OPTION, "HAND");
        t.finishCombat();

        // Attacker took 2 damage from defenderInCombat (Hadrian Garrick str 2) + 1 damage from Winged Second (5 -> 2)
        assertThat(attacker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }
}
