package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for V5H Hecata allies:
 * Aggressive Corpse (102286), Screamer (102292), and Spectral Servitor (102296).
 */
class V5HHecataAlliesTest {

    // Alek Konig (G6 Hecata, Cap 3, OBL)
    private static final String ALEK = "201717";
    // Gideon Fontaine (Ventrue, Cap 3, PRE)
    private static final String GIDEON = "200516";
    // Anson (Toreador, Cap 8, AUS CEL PRE)
    private static final String ANSON = "200105";
    // Vagabond Mystic (generic ally for Screamer target)
    private static final String VAGABOND_MYSTIC = "102087";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void aggressiveCorpseIsUntargetableByPreUndodgeableAndCannotGainLife() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView corpse = t.spawnAlly(t.bob(), "102286", 3);
        CardView gideon = t.spawnVampire(t.alice(), GIDEON, 3);
        CardView entrancement = t.spawnHandCard(t.alice(), "100652");
        CardView dodge = t.spawnHandCard(t.alice(), "100567");
        t.game().reconcile();

        // 1. Cannot gain life once in play (taking damage works, healing is ignored)
        corpse.set(Attributes.LIFE, 2);
        assertThat(corpse.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        corpse.set(Attributes.LIFE, 3);
        assertThat(corpse.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // 2. Cannot be targeted by directed [PRE] action (Entrancement [PRE] 100652_2)
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), "100652_2", gideon, entrancement);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        assertThat(pending.handleArgument(Attributes.TARGET_MINION, corpse.id().toString())).isFalse();
        t.game().view().set(Attributes.GAME_ACTION, (String) null);

        // 3. Strikes made by Aggressive Corpse cannot be dodged (opponent may dodge, dodge has no effect)
        t.enterMinionPhase(t.bob());
        CombatView combat = t.startCombatAtStep(corpse, gideon, CombatStep.CHOOSE_STRIKES, t.bob());
        assertThat(combat).isNotNull();
        int gideonBloodBefore = gideon.optionalInteger(Attributes.BLOOD, 0);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.playAction(t.alice(), "100567", gideon, dodge);
        t.finishCombat();

        // Aggressive Corpse has 2 strength -> Gideon takes 2 damage despite dodging
        assertThat(gideon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(gideonBloodBefore - 2);
    }

    @Test
    void screamerBurnsForMinusOneStealthOrToFailDirectedActionAgainstYourAlly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gideon = t.spawnVampire(t.alice(), GIDEON, 3);
        CardView screamer1 = t.spawnAlly(t.bob(), "102292", 1);
        CardView screamer2 = t.spawnAlly(t.bob(), "102292", 1);
        CardView bobAlly = t.spawnAlly(t.bob(), VAGABOND_MYSTIC, 2);
        CardView entrancement = t.spawnHandCard(t.alice(), "100652");
        CardView huntCard = t.spawnHandCard(t.alice(), "100652");
        t.game().reconcile();

        // 1. Alice (Bob's predator & prey in 2P) plays Entrancement [PRE] (+1 stealth) targeting bobAlly
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100652_2", gideon, entrancement, Arg.of(Attributes.TARGET_MINION, bobAlly));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulse(t.alice());

        // Per [ANK 20190425], Bob first gets impulse in AS_THE_ACTION_IS_ANNOUNCED for Screamer's fail_action
        assertThat(t.currentAction().state()).isEqualTo(net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(isUsable(t, "102292:fail_action", t.bob(), screamer2)).isTrue();
        assertThat(isUsable(t, "102292:minus_stealth", t.bob(), screamer1)).isFalse();

        // Burn screamer2 as the action is announced to fail the directed action against bobAlly
        t.playAction(t.bob(), "102292:fail_action", t.bob(), screamer2);
        assertThat(screamer2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();
        // Action failed -> bobAlly stays controlled by Bob
        assertThat(bobAlly.controllerId()).isEqualTo(t.bob().id());

        // 2. Alice declares a Hunt (+1 stealth); Bob burns screamer1 for -1 stealth on Alice's acting minion
        gideon.set(Attributes.LOCKED, false);
        gideon.set(Attributes.BLOOD, 2);
        t.playAction(t.alice(), StandardGameActions.HUNT, gideon, null);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        assertThat(isUsable(t, "102292:minus_stealth", t.bob(), screamer1)).isTrue();
        assertThat(isUsable(t, "102292:fail_action", t.bob(), screamer1)).isFalse();
        t.playAction(t.bob(), "102292:minus_stealth", t.bob(), screamer1);
        assertThat(screamer1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().stealth()).isEqualTo(0);
        assertThat(huntCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void spectralServitorUnlocksFirstRecruitPlaysBasicOblNonActionsAndHandlesUnlockBurnOrKeep() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alek = t.spawnVampire(t.alice(), ALEK, 3);
        t.spawnVampire(t.bob(), ANSON, 8);
        CardView servitorInf = t.spawnHandCard(t.alice(), "102296");
        CardView servitorSup = t.spawnHandCard(t.alice(), "102296");
        CardView shadowCast = t.spawnHandCard(t.alice(), "102280"); // Action Modifier [obl]
        CardView anotherServitor = t.spawnHandCard(t.alice(), "102296"); // Action [obl]

        t.enterMinionPhase(t.alice());
        // First recruit ally this turn ([obl] inferior) -> enters READY and unlocks Alek
        t.playAction(t.alice(), "102296", alek, servitorInf);
        t.resolveCurrentActionUnblocked();
        assertThat(servitorInf.region()).isEqualTo(Region.READY);
        assertThat(alek.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Second recruit ally this turn ([OBL] superior) -> enters READY, does NOT unlock Alek
        t.playAction(t.alice(), "102296_2", alek, servitorSup);
        t.resolveCurrentActionUnblocked();
        assertThat(servitorSup.region()).isEqualTo(Region.READY);
        assertThat(alek.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Spectral Servitor can act the turn recruited and play basic [obl] Action Modifier (Shadow Cast)
        // but CANNOT play [obl] Action cards (another Spectral Servitor) or [OBL] superior modes
        assertThat(t.game().gameActionDefinitions().byId("102296").isAssignable(t.game(), servitorInf)).isFalse();
        assertThat(anotherServitor.region()).isEqualTo(Region.HAND);
        CardView bobBlocker = t.spawnVampire(t.bob(), "200001", 4);
        t.game().reconcile();
        t.declareBleed(t.alice(), servitorInf);
        assertThat(t.game().gameActionDefinitions().byId("102280").isAssignable(t.game(), servitorInf)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("102280_2").isAssignable(t.game(), servitorInf)).isFalse();
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "102280", servitorInf, shadowCast);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // During Alice's next unlock phase: both servitors have mandatory unlock actions (blocking END_PHASE)
        // - servitorInf ([obl]) can only burn
        // - servitorSup ([OBL]) can either burn 1 pool to keep OR burn; Alice chooses order freely
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        assertThat(isUsable(t, "102296:keep", t.alice(), servitorInf)).isFalse();
        assertThat(isUsable(t, "102296:unlock_burn", t.alice(), servitorInf)).isTrue();
        assertThat(isUsable(t, "102296:keep", t.alice(), servitorSup)).isTrue();
        assertThat(isUsable(t, "102296:unlock_burn", t.alice(), servitorSup)).isTrue();

        // Alice resolves servitorSup keep first, then servitorInf burn
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "102296:keep", t.alice(), servitorSup);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();

        t.playAction(t.alice(), "102296:unlock_burn", t.alice(), servitorInf);
        assertThat(servitorInf.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(servitorSup.region()).isEqualTo(Region.READY);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());

        // Next unlock phase: Alice chooses to burn servitorSup instead of paying 1 pool
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.alice(), "102296:unlock_burn", t.alice(), servitorSup);
        assertThat(servitorSup.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());
    }

    @Test
    void allHecataAlliesAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("102286", "102292", "102296")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }
}
