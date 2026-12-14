package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Fifth Edition (Sabbat) — Path of Power and the Inner Voice (SV5:PPower) cards:
 * Private Audience (101490), Catatonic Fear (100307), Black Forest Base (100165),
 * Día de los Muertos (100541), Powerbase: Madrid (101437), Privileged Position (102334),
 * Regent (101587), and War of Ages (102348).
 */
class SV5PathOfPowerTest {

    // Aaradhya, The Callous Tyrant (G6): Cap 10, Sabbat Cardinal, ANI DOM FOR POT PRE, Path of Power
    private static final String AARADHYA = "201733";
    // Concordia (G6): Cap 6, Sabbat Bishop, for pot DOM PRE, Path of Power
    private static final String CONCORDIA = "201744";
    // Algirdas, The Solar Prophet (G6): Cap 7, Sabbat Bishop, pot ANI CEL THA, Path of Caine
    private static final String ALGIRDAS = "201738";
    // Alexa Draper (G6): Cap 8, Camarilla Prince (2 votes)
    private static final String ALEXA_PRINCE = "201529";
    // Kine Resources Contested (Political Action)
    private static final String KINE_RESOURCES = "101053";
    // Aggressive Corpse (Zombie Ally)
    private static final String AGGRESSIVE_CORPSE = "102286";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allPathOfPowerCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("101490", "100307", "100165", "100541", "101437", "102334", "101587", "102348")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void privateAudienceRestrictsVotesToSabbatVampiresBeforeAnyVotesAreCast() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView concordia = t.spawnVampire(t.alice(), CONCORDIA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA_PRINCE, 8);
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);
        CardView pa1 = t.spawnHandCard(t.alice(), "101490");
        CardView pa2 = t.spawnHandCard(t.alice(), "101490");

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), krc, 0, aaradhya);
        t.resolveCurrentActionUnblocked();

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.availableVotesForMinion(alexa)).isEqualTo(2);
        assertThat(isUsable(t, "101490", aaradhya, pa1)).isTrue();

        t.playAction(t.alice(), "101490", aaradhya, pa1);
        // Non-Sabbat Alexa can no longer cast votes; Sabbat Concordia still can
        assertThat(ref.availableVotesForMinion(alexa)).isZero();
        assertThat(ref.availableVotesForMinion(concordia)).isEqualTo(1);

        // Once votes have been cast, a second Private Audience is no longer usable
        t.castVotes(t.alice(), concordia, VoteSide.FOR, 1);
        assertThat(isUsable(t, "101490", aaradhya, pa2)).isFalse();
    }

    @Test
    void catatonicFearEndsCombatAndSuperiorInflictsCloseRangeDamageAfterCombatUnlessDodgedOrContinued() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView anson = t.spawnVampire(t.bob(), ALEXA_PRINCE, 8);
        CardView cf1 = t.spawnHandCard(t.alice(), "100307");
        CardView cf2 = t.spawnHandCard(t.alice(), "100307");
        CardView cf3 = t.spawnHandCard(t.alice(), "100307");

        // 1. Superior [PRE] at close range vs hand strike -> ends combat and inflicts 1 damage after combat
        t.enterMinionPhase(t.alice());
        int ansonBloodBefore = anson.optionalInteger(Attributes.BLOOD, 0);
        t.startStandaloneCombat(aaradhya, anson);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "100307_2", aaradhya, cf1);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(ansonBloodBefore - 1);

        // 2. Superior [PRE] dodged -> no after-combat damage
        int ansonBloodBeforeDodge = anson.optionalInteger(Attributes.BLOOD, 0);
        t.startStandaloneCombat(aaradhya, anson);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "100307_2", aaradhya, cf2);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(ansonBloodBeforeDodge);

        // 3. Inferior [pre] -> ends combat with no damage
        int ansonBloodBeforeInf = anson.optionalInteger(Attributes.BLOOD, 0);
        t.startStandaloneCombat(aaradhya, anson);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "100307", aaradhya, cf3);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(ansonBloodBeforeInf);
    }

    @Test
    void blackForestBaseProvidesOncePerTurnSabbatPoolReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView concordia = t.spawnVampire(t.alice(), CONCORDIA, 6);
        CardView zombie = t.spawnAlly(t.bob(), AGGRESSIVE_CORPSE, 3);
        CardView bfb = t.spawnHandCard(t.alice(), "100165");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), bfb);
        assertThat(bfb.region()).isEqualTo(Region.IN_PLAY);

        // Sabbat vampire calls +1 stealth referendum for controller to gain 2 pool
        t.enterMinionPhase(t.alice());
        int poolBefore = t.alice().optionalInteger(Attributes.POOL, 0);
        t.playAction(t.alice(), "100165:pol", aaradhya, bfb);
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), aaradhya);
        assertThat(t.alice().optionalInteger(Attributes.POOL, 0)).isEqualTo(poolBefore + 2);

        // Cannot be attempted a second time in the same turn
        assertThat(isUsable(t, "100165:pol", concordia, bfb)).isFalse();

        // Non-Changeling ally cannot burn Black Forest Base
        t.enterMinionPhase(t.bob());
        assertThat(isUsable(t, "100165:burn", zombie, bfb)).isFalse();
    }

    @Test
    void diaDeLosMuertosIsOncePerGameAndAutoPassesFirstSabbatReferendumThisTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView concordia = t.spawnVampire(t.alice(), CONCORDIA, 6);
        CardView dia1 = t.spawnHandCard(t.alice(), "100541");
        CardView dia2 = t.spawnHandCard(t.bob(), "100541");
        CardView bfb = t.spawnInPlayCard(t.alice(), "100165");
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        // Alice plays Día de los Muertos in Master phase
        t.enterMasterPhase(t.alice(), 1);
        int poolBefore = t.alice().optionalInteger(Attributes.POOL, 0);
        t.playMaster(t.alice(), dia1);
        assertThat(t.alice().optionalInteger(Attributes.POOL, 0)).isEqualTo(poolBefore - 1);
        assertThat(dia1.region()).isEqualTo(Region.ASH_HEAP);

        // First referendum called by Alice's Sabbat vampire this turn auto-passes, skipping polling
        t.enterMinionPhase(t.alice());
        int poolBeforePol = t.alice().optionalInteger(Attributes.POOL, 0);
        t.playAction(t.alice(), "100165:pol", aaradhya, bfb);
        t.resolveCurrentActionUnblocked();

        // Auto-passed immediately: no referendum left open and +2 pool already granted
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(t.alice().optionalInteger(Attributes.POOL, 0)).isEqualTo(poolBeforePol + 2);

        // Second referendum on the same turn does NOT auto-pass (opens PRE_POLLING normally)
        t.playCardAction(t.alice(), krc, 0, concordia);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentReferendum()).isPresent();
        assertThat(t.currentReferendum().state()).isEqualTo(ReferendumState.PRE_POLLING);

        // Only one Día de los Muertos can be played in a game
        t.resolveReferendumFor(t.alice(), aaradhya);
        t.enterMasterPhase(t.bob(), 1);
        assertThat(isUsable(t, "100541", t.bob(), dia2)).isFalse();
    }

    @Test
    void powerbaseMadridAddsCountersGrantsBonusVotesAndCanBeBurnedByOpponent() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView concordia = t.spawnVampire(t.alice(), CONCORDIA, 6);
        CardView anson = t.spawnVampire(t.bob(), ALEXA_PRINCE, 8);
        CardView madrid = t.spawnHandCard(t.alice(), "101437");
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), madrid);
        assertThat(madrid.region()).isEqualTo(Region.IN_PLAY);

        // Add counters during Alice's unlock phases up to 4 (allowed when <= 3)
        for (int expected = 1; expected <= 4; expected++) {
            t.advanceToNextUnlock(t.alice());
            assertThat(isUsable(t, "101437:add_counter", t.alice(), madrid)).isTrue();
            t.playAction(t.alice(), "101437:add_counter", t.alice(), madrid);
            assertThat(madrid.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(expected);
        }
        t.advanceToNextUnlock(t.alice());
        assertThat(isUsable(t, "101437:add_counter", t.alice(), madrid)).isFalse();

        // Lock during POLLING to give titled Sabbat Concordia +4 votes (1 Bishop + 4 = 5)
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), krc, 0, aaradhya);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.availableVotesForMinion(concordia)).isEqualTo(1);

        t.playAction(t.alice(), "101437:votes", t.alice(), madrid,
                Arg.of(Attributes.TARGET_MINION, concordia.id()));
        assertThat(madrid.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.availableVotesForMinion(concordia)).isEqualTo(5);
        t.resolveReferendumFor(t.alice(), aaradhya);
        if (t.game().view().currentWindow() == net.vekn.vtes.enums.GameWindow.POST_ACTION) {
            t.passActionImpulse(t.alice());
        }

        // Bob's vampire burns all counters from Powerbase: Madrid as a directed action
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101437:burn_counters", anson, madrid);
        t.resolveCurrentActionUnblocked();
        assertThat(madrid.optionalInteger(Attributes.COUNTERS, 0)).isZero();
    }

    @Test
    void privilegedPositionLocksAfterPassedReferendumToBurnOnePoolFromPrey() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView concordia = t.spawnVampire(t.alice(), CONCORDIA, 6);
        CardView privPos = t.spawnHandCard(t.alice(), "102334");
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        assertThat(concordia.region()).isEqualTo(Region.READY);
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), privPos);
        assertThat(privPos.region()).isEqualTo(Region.IN_PLAY);

        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.playCardAction(t.alice(), krc, 0, aaradhya);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), aaradhya, VoteSide.FOR, 3);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.PRIVILEGED_POSITION_BURN);
        t.provideArg(t.alice(), Attributes.OPTION, "BURN");

        assertThat(privPos.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void regentGrantsTitleAllowsSabbatEnterCombatAndMovesToSabbatDiablerist() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView bobSabbat = t.spawnVampire(t.bob(), ALGIRDAS, 7);
        CardView regent = t.spawnHandCard(t.alice(), "101587");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), regent, Arg.of(Attributes.TARGET_MINION, aaradhya.id()));

        assertThat(regent.region()).isEqualTo(Region.IN_PLAY);
        assertThat(regent.optionalId(Attributes.ATTACHED_TO)).contains(aaradhya.id());
        assertThat(aaradhya.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.REGENT);

        // Bob's Sabbat vampire can enter combat with the Regent as a directed action
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101587:enter_combat", bobSabbat, regent);
        t.resolveCurrentActionUnblocked();
        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(bobSabbat.id());
        assertThat(combat.defendingMinionId()).isEqualTo(aaradhya.id());
        t.resolveHandStrikeCombat();

        // If a Sabbat vampire diablerizes the Regent, Regent moves to the diablerist before Blood Hunt
        bobSabbat.set(Attributes.LOCKED, false);
        aaradhya.moveTo(Region.TORPOR);
        aaradhya.set(Attributes.BLOOD, 0);
        t.playAction(t.bob(), StandardGameActions.DIABLERIE, bobSabbat, null,
                Arg.of(Attributes.TARGET_MINION, aaradhya.id()));
        t.resolveCurrentActionUnblocked();

        assertThat(aaradhya.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(regent.region()).isEqualTo(Region.IN_PLAY);
        assertThat(regent.optionalId(Attributes.ATTACHED_TO)).contains(bobSabbat.id());
        assertThat(regent.controllerId()).isEqualTo(t.bob().id());
        assertThat(bobSabbat.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.REGENT);
    }

    @Test
    void warOfAgesBurnsPreyPoolInUnlockGrantsExtraPoolOnOustAndCanBeBurnedByReferendum() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aaradhya = t.spawnVampire(t.alice(), AARADHYA, 10);
        CardView anson = t.spawnVampire(t.bob(), ALEXA_PRINCE, 8);
        CardView war = t.spawnHandCard(t.alice(), "102348");

        // 1. Titled Sabbat calls War of Ages; passed referendum puts it in play
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), war, 0, aaradhya);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), aaradhya);

        assertThat(war.region()).isEqualTo(Region.IN_PLAY);
        assertThat(war.controllerId()).isEqualTo(t.alice().id());

        // 2. During prey's (Bob's) unlock phase, Bob must burn 1 pool
        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.bob());
        assertThat(isUsable(t, "102348:prey_burn_pool", t.bob(), war)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("102348:prey_burn_pool")
                .isMandatory(t.game(), war, t.bob())).isTrue();
        t.playAction(t.bob(), "102348:prey_burn_pool", t.bob(), war);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // 3. When prey (Bob) is ousted, War of Ages burns and Alice gains +3 additional pool (6 + 3 = 9)
        int alicePoolBeforeOust = t.alice().pool();
        t.game().view().oustPlayer(t.bob());
        assertThat(war.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeOust + 9);

        // 4. Separate harness: any vampire can call a +1 stealth referendum costing 1 pool to burn War of Ages
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), AARADHYA, 10);
        CardView b2 = t2.spawnVampire(t2.bob(), ALEXA_PRINCE, 8);
        CardView war2 = t2.spawnInPlayCard(t2.alice(), "102348");

        t2.enterMinionPhase(t2.bob());
        int bob2PoolBefore = t2.bob().pool();
        t2.playAction(t2.bob(), "102348:burn", b2, war2);
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.bob().pool()).isEqualTo(bob2PoolBefore - 1);
        t2.resolveReferendumFor(t2.bob(), b2);
        assertThat(war2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(a2.region()).isEqualTo(Region.READY);
        assertThat(t.bob().isOusted()).isTrue();
        assertThat(anson).isNotNull();
    }
}
