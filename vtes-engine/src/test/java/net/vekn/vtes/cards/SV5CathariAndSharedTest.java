package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Fifth Edition (Sabbat) Batch 1:
 * Path of Cathari (SV5:PCathari) — Under Siege (102063), Kiss of Cathari (102330),
 * Terrifying Visage (102343), plus Dance of the Dead (102314) and
 * Wall Street Night, Financial Newspaper (102142).
 */
class SV5CathariAndSharedTest {

    // Aelswith, The Irresistible (Sabbat Cardinal, Path of Cathari, OBF)
    private static final String AELSWITH = "201735";
    // Abderrahim, Death's Hand (Sabbat, Path of Death and the Soul, DOM OBL)
    private static final String ABDERRAHIM = "201734";
    // Anson (Camarilla Toreador, Cap 8)
    private static final String ANSON = "200105";
    // Aggressive Corpse (Zombie Ally)
    private static final String AGGRESSIVE_CORPSE = "102286";
    // Protracted Investment (Investment master)
    private static final String PROTRACTED_INVESTMENT = "101502";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allBatch1CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("102063", "102330", "102343", "102314", "102142")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void underSiegeEntersWith3CountersUnlocksAndBlocksWithInterceptAndBurnsAtZero() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aelswith = t.spawnVampire(t.alice(), AELSWITH, 9);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView underSiege = t.spawnHandCard(t.alice(), "102063");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102063", aelswith, underSiege);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(underSiege.region()).isEqualTo(Region.IN_PLAY);
        assertThat(underSiege.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Lock Aelswith; Bob bleeds -> Alice burns 1 counter from Under Siege to unlock & block with +1 intercept
        aelswith.set(Attributes.LOCKED, true);
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), StandardGameActions.BLEED, anson);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        t.passActionImpulse(t.bob()); // -> SELECT_BLOCKERS (impulse -> Alice)
        assertThat(isUsable(t, "102063:block", aelswith, underSiege)).isTrue();
        t.playAction(t.alice(), "102063:block", aelswith, underSiege);
        assertThat(underSiege.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(aelswith.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bleed.intercept()).isEqualTo(1);
        // Once per action limit
        assertThat(isUsable(t, "102063:block", aelswith, underSiege)).isFalse();

        // Set counters to 1 and burn last counter on a new action -> burns Under Siege
        t.passActionImpulse(t.alice());
        bleed.declareBlocked(t.bob().id());
        t.passActionImpulse(t.alice());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        underSiege.set(Attributes.COUNTERS, 1);
        anson.set(Attributes.LOCKED, false);
        aelswith.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), StandardGameActions.BLEED, anson);
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "102063:block", aelswith, underSiege);
        assertThat(underSiege.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void kissOfCathariEndsCombatAndAtSuperiorStunsOpponentAtCloseRange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aelswith = t.spawnVampire(t.alice(), AELSWITH, 9);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView kiss = t.spawnHandCard(t.alice(), "102330");

        CombatView combat = CombatView.createStandalone(t.game(), aelswith.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "102330_2", aelswith, kiss);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);

        // Combat ends at close range -> Anson is stunned (locked + 1 stun counter)
        t.finishCombat();
        assertThat(anson.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(anson.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(1);
    }

    @Test
    void terrifyingVisageBurns1PoolFromBlockingPlayerBeforeBlockResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aelswith = t.spawnVampire(t.alice(), AELSWITH, 9);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView visage1 = t.spawnHandCard(t.alice(), "102343");
        CardView visage2 = t.spawnHandCard(t.alice(), "102343");

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), visage1, Arg.of(Attributes.TARGET_MINION, aelswith));
        assertThat(visage1.region()).isEqualTo(Region.IN_PLAY);
        // Only one Terrifying Visage per vampire
        assertThat(isUsable(t, "102343", t.alice(), visage2)).isFalse();

        // Aelswith bleeds, Anson blocks, Aelswith declares blocked -> Bob burns 1 pool
        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, aelswith);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        t.passActionImpulse(t.alice());
        bleed.declareBlock(t.bob().id(), anson.id());
        t.passActionImpulse(t.bob());
        bleed.declareBlocked(t.alice().id());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void danceOfTheDeadGrantsManeuverOrPressOncePerCombatAndBurnsAtZeroCounters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abderrahim = t.spawnVampire(t.alice(), ABDERRAHIM, 9);
        CardView zombie = t.spawnAlly(t.alice(), AGGRESSIVE_CORPSE, 3);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView dance = t.spawnHandCard(t.alice(), "102314");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102314", abderrahim, dance);
        t.resolveCurrentActionUnblocked();
        assertThat(dance.region()).isEqualTo(Region.IN_PLAY);
        assertThat(dance.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);

        // Burn 1 counter during DETERMINE_RANGE for 1 maneuver on zombie ally
        CombatView combat = CombatView.createStandalone(t.game(), zombie.id(), anson.id());
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(isUsable(t, "102314:maneuver", zombie, dance)).isTrue();
        t.playAction(t.alice(), "102314:maneuver", zombie, dance);
        assertThat(dance.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(combat.attachedEffects())
                .anyMatch(e -> "102314:maneuver_eff".equals(e.definition().id()));
        // Once each combat -> press cannot also be used in this same combat
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(isUsable(t, "102314:press", zombie, dance)).isFalse();
        t.finishCombat();

        // New combat with 1 counter left -> burning it for press burns Dance of the Dead
        dance.set(Attributes.COUNTERS, 1);
        CombatView combat2 = CombatView.createStandalone(t.game(), zombie.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(isUsable(t, "102314:press", zombie, dance)).isTrue();
        t.playAction(t.alice(), "102314:press", zombie, dance);
        assertThat(dance.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat2.attachedEffects())
                .anyMatch(e -> "102314:press_eff".equals(e.definition().id()));
    }

    @Test
    void wallStreetNightGivesInterceptOnUndirectedAndStealsInvestmentCounterAsDirectedAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aelswith = t.spawnVampire(t.alice(), AELSWITH, 9);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView wsn = t.spawnHandCard(t.alice(), "102142");
        CardView bobInv = t.spawnInPlayCard(t.bob(), PROTRACTED_INVESTMENT);
        bobInv.set(Attributes.COUNTERS, 3);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), wsn);
        assertThat(wsn.region()).isEqualTo(Region.IN_PLAY);

        // 1. Undirected action (hunt by Bob's Anson) -> lock Wall Street Night for +1 intercept
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), StandardGameActions.HUNT, anson);
        ActionView hunt = t.game().view().currentAction().orElseThrow();
        t.passActionImpulse(t.bob()); // -> SELECT_BLOCKERS (impulse -> Alice)
        hunt.declareBlock(t.alice().id(), aelswith.id());
        assertThat(isUsable(t, "102142:intercept", aelswith, wsn)).isTrue();
        t.playAction(t.alice(), "102142:intercept", aelswith, wsn);
        assertThat(wsn.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hunt.intercept()).isEqualTo(1);
        t.passActionImpulse(t.alice());
        hunt.declareBlocked(t.bob().id());
        t.passActionImpulse(t.alice());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // 2. Unlock Wall Street Night; Alice locks it for +1 stealth directed action stealing 1 counter from Bob's investment
        wsn.set(Attributes.LOCKED, false);
        aelswith.set(Attributes.LOCKED, false);
        int alicePoolBefore = t.alice().pool();
        t.enterMinionPhase(t.alice());
        assertThat(isUsable(t, "102142:steal_investment", aelswith, wsn)).isTrue();
        t.playAction(t.alice(), "102142:steal_investment", aelswith, wsn,
                Arg.of(Attributes.TARGET_CARD, bobInv));
        assertThat(wsn.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        assertThat(t.game().view().currentAction().orElseThrow().effectiveTargetPlayerId())
                .contains(t.bob().id());
        t.resolveCurrentActionUnblocked();
        assertThat(bobInv.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);
    }
}
