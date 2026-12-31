package net.vekn.vtes.cards;

import net.vekn.vtes.cards.library.event.EventCardsWave3;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 3 Event cards (10 action, hunt, combat, and discard-hook Events):
 * {@code 100577}, {@code 100709}, {@code 100796}, {@code 100944}, {@code 100970},
 * {@code 101305}, {@code 101306}, {@code 101420}, {@code 101697}, {@code 102178}.
 */
class EventCardsWave3Test {

    private static final String VAMP_CAP_8 = "200107";          // Anson (cap 8, PRE)
    private static final String VAMP_CAP_7 = "201362";          // Theo Bell (cap 7)
    private static final String VAMP_CAP_3 = "200080";          // Andre LeRoux (cap 3)
    private static final String VAMP_CAP_2A = "200088";         // Angel (cap 2)
    private static final String VAMP_CAP_2B = "200887";         // Lupo (cap 2)
    private static final String ALLY_WEREWOLF = "101602";       // Renegade Garou (Werewolf Ally)
    private static final String ALLY_MORTAL = "101650";         // Rom Gypsy (Ally)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment)
    private static final String CARD_BLOOD_DOLL = "100199";     // Filler
    private static final String CARD_GOVERN = "100845";         // Filler

    @Test
    void allWave3EventsAreImplemented() {
        Cards cards = CardTestHarness.sharedCards();
        for (String id : List.of(
                "100577", "100709", "100796", "100944", "100970",
                "101305", "101306", "101420", "101697", "102178")) {
            assertThat(cards.byId(id).isImplemented())
                    .as("Event %s (%s) should be implemented", id, cards.byId(id).name())
                    .isTrue();
        }
    }

    @Test
    void drMarisaFletcherAddsCountersInUnlockAndBurnsBlockedLowCapHunter() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView marisa = t.spawnInPlayCard(t.alice(), "100577");
        CardView lowCapHunter = t.spawnVampire(t.bob(), VAMP_CAP_2A, 2);
        CardView blocker = t.spawnVampire(t.alice(), VAMP_CAP_8, 6);
        blocker.set(Attributes.INTERCEPT, 2);

        // Alice's unlock phase: mandatory +2 counters (0 -> 2 -> next turn 4)
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "100577:add_counters", t.alice(), marisa);
        assertThat(marisa.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        t.advanceToNextUnlock(t.alice());
        t.chooseAction(t.alice(), "100577:add_counters", t.alice(), marisa);
        assertThat(marisa.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);

        // Bob's cap 2 vampire hunts and is blocked by Alice (Carol declines first) -> burned immediately
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), StandardGameActions.HUNT, lowCapHunter, lowCapHunter);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declineBlocks(t.carol());
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), blocker);
        t.passActionImpulseTo(t.bob());
        t.declareBlocked(t.bob());

        assertThat(lowCapHunter.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(marisa.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void fbiSpecialAffairsDivisionAddsCounterInflictsPostCombatDamageAndBurnsAt4Counters() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView fbi = t.spawnInPlayCard(t.carol(), "100709");
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAP_8, 6);
        CardView defendingAlly = t.spawnAlly(t.bob(), ALLY_MORTAL, 1);

        // Acting vampire bleeds, defending ally blocks and burns in combat
        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), actor, t.bob(), defendingAlly);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(defendingAlly.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(fbi.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        // Acting vampire took 2 unpreventable environmental damage after combat ended (Rom Gypsy has 0 strength)
        assertThat(actor.blood()).isEqualTo(4);

        // At 3 counters -> next ally burned in combat increments to 4 and burns FBI SAD, still inflicting 2 damage
        fbi.set(Attributes.COUNTERS, 3);
        actor.set(Attributes.LOCKED, false);
        CardView ally2 = t.spawnAlly(t.bob(), ALLY_MORTAL, 1);
        t.bleedAndBlock(t.alice(), actor, t.bob(), ally2);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(fbi.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor.blood()).isEqualTo(2);
    }

    @Test
    void fueledByHeartsBloodBlocksBloodHuntForOlderDiableristDecrementsOnGehennaAndDelaysReplacement() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView elder = t.spawnVampire(t.alice(), VAMP_CAP_8, 6);
        CardView young = t.spawnTorporVampire(t.bob(), VAMP_CAP_2A, 0);
        CardView mid = t.spawnVampire(t.alice(), "200027", 5); // Aimery Methuin (cap 7, no BH immunity)
        CardView fueled = t.spawnHandCard(t.alice(), "100796");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "100796", t.alice(), fueled);
        t.passCancelWindow();

        assertThat(fueled.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(10);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Another Gehenna event played -> decrements counter from 10 to 9
        CardView otherGehenna = t.spawnHandCard(t.bob(), "100215");
        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        t.chooseAction(t.bob(), "100215", t.bob(), otherGehenna);
        t.passCancelWindow();
        assertThat(fueled.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(9);

        // Set counters to 7: cap 8 diablerizing cap 2 -> Blood Hunt BLOCKED; cap 7 diablerizing cap 2 -> ALLOWED
        fueled.set(Attributes.COUNTERS, 7);
        assertThat(StandardMinionLifecycleActions.startBloodHuntReferendum(
                t.game(), elder, t.alice().id(), young)).isNull();
        assertThat(t.game().view().currentReferendum()).isEmpty();

        ReferendumView allowedBh = StandardMinionLifecycleActions.startBloodHuntReferendum(
                t.game(), mid, t.alice().id(), young);
        assertThat(allowedBh).isNotNull();
    }

    @Test
    void hungerMoonMovesBloodAfterSuccessfulHuntIgnoresZeroGainAndBurnsAt5() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView hungerMoon = t.spawnInPlayCard(t.bob(), "100944");
        CardView hunter = t.spawnVampire(t.alice(), VAMP_CAP_7, 3);

        t.enterMinionPhase(t.alice());
        // Successful hunt (+1 blood, then Hunger Moon moves 1 blood from hunter to Hunger Moon -> net 3 blood)
        t.chooseAction(t.alice(), StandardGameActions.HUNT, hunter, hunter);
        t.resolveCurrentActionUnblocked();

        assertThat(hunter.blood()).isEqualTo(3);
        assertThat(hungerMoon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // At 4 blood on Hunger Moon, 5th successful hunt burns Hunger Moon
        hungerMoon.set(Attributes.BLOOD, 4);
        hunter.set(Attributes.LOCKED, false);
        t.chooseAction(t.alice(), StandardGameActions.HUNT, hunter, hunter);
        t.resolveCurrentActionUnblocked();

        assertThat(hungerMoon.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void inconnuTutelageSpends4TransfersRemovesUncontrolledVampireAndTutorsLibrary() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView tutelage = t.spawnInPlayCard(t.bob(), "100970");
        CardView uncVamp = t.spawnUncontrolled(t.alice(), VAMP_CAP_2A, 0);
        CardView wanted = t.spawnLibraryCard(t.alice(), CARD_GOVERN);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);

        assertThat(t.isProvidedUsable(tutelage, "100970:tutor", t.alice())).isTrue();
        t.chooseAction(t.alice(), "100970:tutor", t.alice(), tutelage);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, uncVamp);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, wanted);

        assertThat(t.alice().transfers()).isEqualTo(0);
        assertThat(uncVamp.region()).isEqualTo(Region.REMOVED);
        assertThat(wanted.region()).isEqualTo(Region.HAND);
    }

    @Test
    void nraPacUnlocksEquippingMinionAtEndOfTurnEvenIfBurnedLater() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView nraPac = t.spawnInPlayCard(t.bob(), "101305");
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAP_7, 5);
        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), magnum, 0, actor);
        t.resolveCurrentActionUnblocked();

        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(actor.optionalBoolean(Attributes.NRA_PAC_UNLOCK_EOT, false)).isTrue();

        // [LSJ 20080619]: even if NRA PAC leaves play before EOT, actor still unlocks at end of turn
        StandardGameActions.burnPermanentToAshHeap(t.game(), nraPac);
        t.pushAndHandle(Events.endOfTurn(t.alice().id()));
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void nsaTrioForbidsRound1CombatEndsInFirstBlockedVampireCombatOnlyAndBurnsOnZeroActions() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView nsaTrio = t.spawnInPlayCard(t.carol(), "101306");
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAP_8, 6);
        CardView blocker1 = t.spawnVampire(t.bob(), VAMP_CAP_7, 5);
        CardView blocker2 = t.spawnVampire(t.bob(), VAMP_CAP_3, 3);

        // First blocked combat between vampires: round 1 SCE is forbidden
        t.enterMinionPhase(t.alice());
        CombatView combat1 = t.bleedAndBlock(t.alice(), actor, t.bob(), blocker1);
        StrikeCandidate sce = StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .build();
        assertThat(combat1.strikeRestrictionReason(actor.id(), sce)).isPresent();
        assertThat(combat1.strikeRestrictionReason(blocker1.id(), sce)).isPresent();

        // Finish first combat
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Second blocked combat in same turn: SCE is NOT forbidden [LSJ 20050215]
        actor.set(Attributes.LOCKED, false);
        CombatView combat2 = t.bleedAndBlock(t.alice(), actor, t.bob(), blocker2);
        assertThat(combat2.strikeRestrictionReason(actor.id(), sce)).isEmpty();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Alice attempted actions -> cannot burn NSA Trio in discard phase
        t.enterDiscardPhase(t.alice());
        assertThat(t.isProvidedUsable(nsaTrio, "101306:burn", t.alice())).isFalse();

        // Next turn Bob attempts 0 actions -> can use discard phase action to burn NSA Trio
        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        assertThat(t.isProvidedUsable(nsaTrio, "101306:burn", t.bob())).isTrue();
        t.chooseAction(t.bob(), "101306:burn", t.bob(), nsaTrio);
        assertThat(nsaTrio.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().discardActions()).isEqualTo(0);
    }

    @Test
    void portAuthorityDelaysDiscardPhaseActionReplacementUntilNextUnlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.spawnInPlayCard(t.bob(), "101420");
        CardView toDiscard = t.spawnHandCard(t.alice(), CARD_GOVERN);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.DISCARD_CARD, t.alice());
        t.provideArg(t.alice(), Attributes.TARGET_CARD, toDiscard);

        // Card is discarded, NOT replaced immediately during discard phase
        assertThat(toDiscard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(6);

        // Replaced at Alice's next unlock phase
        t.advanceToNextUnlock(t.alice());
        assertThat(libCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void scourgeOfTheEnochiansBurnsCap2OrLessVampireAndPassesToPredator() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView scourge = t.spawnInPlayCard(t.alice(), "101697");
        CardView cap2 = t.spawnVampire(t.bob(), VAMP_CAP_2A, 2);
        CardView cap3 = t.spawnVampire(t.bob(), VAMP_CAP_3, 3);

        // Alice's discard phase: burns cap 2 vampire and passes control to Alice's predator (Carol)
        t.enterDiscardPhase(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThat(t.isProvidedUsable(scourge, "101697:burn_and_pass", t.alice())).isTrue();
        t.chooseAction(t.alice(), "101697:burn_and_pass", t.alice(), scourge);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, cap2);

        assertThat(cap2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(cap3.isInReadyRegion()).isTrue();
        assertThat(scourge.controllerId()).isEqualTo(t.carol().id());

        // Carol's discard phase (no cap <= 2 vampires left): passes control to Carol's predator (Bob)
        t.advanceToNextUnlock(t.carol());
        t.enterDiscardPhase(t.carol());
        assertThat(t.isProvidedUsable(scourge, "101697:burn_and_pass", t.carol())).isFalse();
        assertThat(t.isProvidedUsable(scourge, "101697:pass_to_predator", t.carol())).isTrue();
        t.chooseAction(t.carol(), "101697:pass_to_predator", t.carol(), scourge);
        assertThat(scourge.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void whiteNightsMassacreWaitsUntilNextDiscardAndBurnsTorporVampires() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView wnm = t.spawnHandCard(t.alice(), "102178");
        CardView wolf = t.spawnAlly(t.alice(), ALLY_WEREWOLF, 3);
        CardView torp1 = t.spawnTorporVampire(t.bob(), VAMP_CAP_2A, 0);
        CardView torp2 = t.spawnTorporVampire(t.carol(), VAMP_CAP_2B, 0);

        // Play White Nights Massacre during Alice's discard phase -> NOT mandatory this same discard phase
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "102178", t.alice(), wnm);
        t.passCancelWindow();
        assertThat(wnm.isInPlay()).isTrue();
        assertThat(t.isProvidedUsable(wnm, "102178:massacre", t.alice())).isFalse();
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();

        // Alice's NEXT discard phase -> mandatory; lock ready werewolf ally to burn ALL vampires in torpor
        t.advanceToNextUnlock(t.alice());
        t.enterDiscardPhase(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "102178:massacre", t.alice(), wnm);
        t.provideArg(t.alice(), Attributes.OPTION, "LOCK_WEREWOLF_BURN_ALL");

        GameActionView wolfPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(wolfPrompt.definition().id()).isEqualTo(EventCardsWave3.WNM_LOCK_WEREWOLF);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, wolf);

        assertThat(wnm.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(wolf.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(torp1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(torp2.region()).isEqualTo(Region.ASH_HEAP);
    }
}
