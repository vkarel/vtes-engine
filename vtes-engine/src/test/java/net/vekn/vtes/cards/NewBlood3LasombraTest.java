package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for New Blood III — Lasombra (NB3:PL) finish cards:
 * Graverobbing (100852), Disarm (100549), Dead Pool (102299),
 * Mob Connections (101229), and Raising the Portcullis (102303).
 */
class NewBlood3LasombraTest {

    // Lisette Vizquel (Lasombra, Cap 6, pro DOM POT)
    private static final String LISETTE = "200842";
    // Anson (Camarilla Toreador, Cap 8, Prince)
    private static final String ANSON = "200105";
    // Monica Giovanni (Hecata, Cap 6)
    private static final String MONICA = "201723";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allNb3LasombraCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("100852", "100549", "102299", "101229", "102303")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void graverobbingStealsOpposingTorporVampireAndSuperiorMovesToReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lisette = t.spawnVampire(t.alice(), LISETTE, 6);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), MONICA, 2);
        CardView graverobbing = t.spawnHandCard(t.alice(), "100852");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100852_2", lisette, graverobbing,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(t.game().view().currentAction().orElseThrow().effectiveTargetPlayerId())
                .contains(t.bob().id());

        t.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.controllerId()).isEqualTo(t.alice().id());
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.GRAVEROBBING_READY);

        t.provideArg(t.alice(), Attributes.OPTION, "MOVE_TO_READY");
        assertThat(lisette.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bobTorpor.region()).isEqualTo(Region.READY);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void graverobbingFizzlesIfTargetLeavesTorporBeforeResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lisette = t.spawnVampire(t.alice(), LISETTE, 6);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), MONICA, 2);
        CardView graverobbing = t.spawnHandCard(t.alice(), "100852");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100852", lisette, graverobbing,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));

        // Target leaves torpor before action resolves -> fizzles (remains Bob's)
        bobTorpor.moveTo(Region.READY);
        t.resolveCurrentActionUnblocked();
        assertThat(bobTorpor.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void disarmAtSuperiorTorporizesReducesStrengthBy2AndBurnsFor3Blood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lisette = t.spawnVampire(t.alice(), LISETTE, 6);
        lisette.set(Attributes.STRENGTH, 3);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        anson.set(Attributes.STRENGTH, 3);
        CardView disarm1 = t.spawnHandCard(t.alice(), "100549");
        CardView disarm2 = t.spawnHandCard(t.alice(), "100549");

        CombatView.createStandalone(t.game(), lisette.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Lisette deals 3, Anson deals 1 (wait: both have strength 3 -> set Anson strength 1 for round 1)
        anson.set(Attributes.STRENGTH, 1);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);

        assertThat(isUsable(t, "100549_2", lisette, disarm1)).isTrue();
        t.playAction(t.alice(), "100549_2", lisette, disarm1);
        // Only one Disarm per vampire
        assertThat(isUsable(t, "100549_2", lisette, disarm2)).isFalse();
        assertThat(disarm1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(anson.attachedViews()).anyMatch(v -> v.id().equals(disarm1.id()));

        // End combat -> Anson goes to torpor via Disarm
        t.finishCombat();
        assertThat(anson.region()).isEqualTo(Region.TORPOR);

        // Move Anson back to ready with base strength 3 and 4 blood -> effective strength is 1 (-2 from [POT] Disarm)
        anson.set(Attributes.STRENGTH, 3);
        anson.set(Attributes.BLOOD, 4);
        anson.moveTo(Region.READY);
        t.game().reconcile();
        assertThat(anson.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // Burn 3 blood to burn Disarm
        assertThat(isUsable(t, "100549:burn", anson, disarm1)).isTrue();
        t.playAction(t.bob(), "100549:burn", anson, disarm1);
        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(disarm1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(anson.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(3);
    }

    @Test
    void deadPoolGainsCounterOnCombatTorporAndSpendsForBleedAndVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lisette = t.spawnVampire(t.alice(), LISETTE, 6);
        lisette.set(Attributes.STRENGTH, 3);
        CardView bobVamp = t.spawnVampire(t.bob(), MONICA, 1);
        CardView deadPool = t.spawnHandCard(t.alice(), "102299");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), deadPool);
        assertThat(deadPool.region()).isEqualTo(Region.IN_PLAY);
        assertThat(deadPool.optionalInteger(Attributes.COUNTERS, 0)).isZero();

        // Combat where Bob's vampire takes lethal damage and leaves ready region -> +1 counter
        CombatView.createStandalone(t.game(), lisette.id(), bobVamp.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);
        t.finishCombat();
        assertThat(bobVamp.region()).isEqualTo(Region.TORPOR);
        // Dead Pool's counter addition is optional ("you can add 1 counter") -> accept ADD
        t.provideArg(t.alice(), Attributes.OPTION, "ADD");
        assertThat(deadPool.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Add a second counter to test both bleed and referendum vote spending
        deadPool.set(Attributes.COUNTERS, 2);

        // 1. Spend 1 counter during bleed action for +2 bleed
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, lisette);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.bleedAmount()).isEqualTo(1);
        assertThat(isUsable(t, "102299:bleed", lisette, deadPool)).isTrue();
        t.playAction(t.alice(), "102299:bleed", lisette, deadPool);
        assertThat(deadPool.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(bleed.bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // 2. Spend 1 counter during referendum POLLING for +2 votes
        lisette.set(Attributes.LOCKED, false);
        CardView portcullis = t.spawnHandCard(t.alice(), "102303");
        t.playAction(t.alice(), "102303", lisette, portcullis);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);
        assertThat(isUsable(t, "102299:votes", lisette, deadPool)).isTrue();
        int votesBefore = ref.totalVotesForMinion(lisette);
        t.playAction(t.alice(), "102299:votes", lisette, deadPool);
        assertThat(deadPool.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(ref.totalVotesForMinion(lisette)).isEqualTo(votesBefore + 2);
        ref.castVotes(t.alice().id(), lisette.id(), VoteSide.FOR, votesBefore + 2, false);
        assertThat(ref.castVotesFor()).isEqualTo(votesBefore + 2);
    }

    @Test
    void mobConnectionsLocksForContinuePressAndBurnsAsDirectedAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lisette = t.spawnVampire(t.alice(), LISETTE, 6);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView mob = t.spawnHandCard(t.alice(), "101229");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), mob);
        assertThat(mob.region()).isEqualTo(Region.IN_PLAY);

        // Lock Mob Connections during PRESS step for 1 press to continue
        CombatView combat = CombatView.createStandalone(t.game(), lisette.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(isUsable(t, "101229:press", lisette, mob)).isTrue();
        t.playAction(t.alice(), "101229:press", lisette, mob);
        assertThat(mob.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.pressContinues()).isTrue();
        assertThat(combat.attachedEffects())
                .anyMatch(e -> "101229:press_eff".equals(e.definition().id()));
        // End combat cleanly
        combat.enterEndOfCombat();
        t.finishCombat();

        // Bob's minion burns Mob Connections as a directed action targeting Alice
        t.enterMinionPhase(t.bob());
        anson.set(Attributes.LOCKED, false);
        assertThat(isUsable(t, "101229:burn", anson, mob)).isTrue();
        t.playAction(t.bob(), "101229:burn", anson, mob);
        assertThat(t.game().view().currentAction().orElseThrow().effectiveTargetPlayerId())
                .contains(t.alice().id());
        t.resolveCurrentActionUnblocked();
        assertThat(mob.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void raisingThePortcullisGrantsBleedWhenPreyHasTorporVampireAndBurnsViaStealthReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lisette = t.spawnVampire(t.alice(), LISETTE, 6);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView portcullis1 = t.spawnHandCard(t.alice(), "102303");
        CardView portcullis2 = t.spawnHandCard(t.alice(), "102303");
        CardView deadPool = t.spawnInPlayCard(t.alice(), "102299");
        deadPool.set(Attributes.COUNTERS, 1);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102303", lisette, portcullis1);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        // Grant +2 minion votes via Dead Pool, then cast Lisette's FOR votes so referendum passes
        t.playAction(t.alice(), "102299:votes", lisette, deadPool);
        ReferendumView portcullisRef = t.game().view().currentReferendum().orElseThrow();
        t.resolveReferendum(t.alice(), lisette, VoteSide.FOR, portcullisRef.totalVotesForMinion(lisette));
        assertThat(portcullis1.region()).isEqualTo(Region.IN_PLAY);

        // Max 1 Raising the Portcullis per Methuselah
        lisette.set(Attributes.LOCKED, false);
        assertThat(isUsable(t, "102303", lisette, portcullis2)).isFalse();

        // No torpor vampire for prey (Bob) -> bleed is 1
        t.chooseAction(t.alice(), StandardGameActions.BLEED, lisette);
        assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Prey (Bob) controls a vampire in torpor -> Lisette gets +1 bleed (1 -> 2)
        t.spawnTorporVampire(t.bob(), MONICA, 2);
        lisette.set(Attributes.LOCKED, false);
        t.chooseAction(t.alice(), StandardGameActions.BLEED, lisette);
        assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Bob's Anson (Prince, 2 votes) calls +1 stealth referendum to burn Raising the Portcullis
        t.enterMinionPhase(t.bob());
        anson.set(Attributes.LOCKED, false);
        assertThat(isUsable(t, "102303:burn", anson, portcullis1)).isTrue();
        t.playAction(t.bob(), "102303:burn", anson, portcullis1);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.bob(), anson);
        assertThat(portcullis1.region()).isEqualTo(Region.ASH_HEAP);
    }
}
