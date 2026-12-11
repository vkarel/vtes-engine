package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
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
 * Integration tests for New Blood III — Hecata (NB3:PH) finish cards:
 * Rotting Behemoth (102304), Paths in Two Worlds (102300), Psychophagia (102302),
 * Split the Veil (102297), Cappadocian Crypt (102298), and Giant's Blood (100824).
 */
class NewBlood3HecataTest {

    // Monica Giovanni (Hecata, Cap 6, AUS FOR OBL)
    private static final String MONICA = "201723";
    // Anson (Camarilla Toreador, Cap 8)
    private static final String ANSON = "200105";
    // Aggressive Corpse (Zombie Ally, 3 life)
    private static final String AGGRESSIVE_CORPSE = "102286";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allNb3HecataCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("102304", "102300", "102302", "102297", "102298", "100824")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void rottingBehemothRemovesAshHeapMinionCannotGainLifeAndPressesAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView monica = t.spawnVampire(t.alice(), MONICA, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView ashAlly = t.spawnAshHeapCard(t.alice(), AGGRESSIVE_CORPSE);
        CardView behemothHand = t.spawnHandCard(t.alice(), "102304");

        t.enterMinionPhase(t.alice());
        // 1. Recruit at [OBL] -> opens ROTTING_BEHEMOTH_REMOVE -> remove ash heap ally so Behemoth survives
        t.playAction(t.alice(), "102304_2", monica, behemothHand);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.ROTTING_BEHEMOTH_REMOVE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashAlly);

        assertThat(ashAlly.region()).isEqualTo(Region.REMOVED);
        assertThat(behemothHand.region()).isEqualTo(Region.UNCONTROLLED);

        // 2. Cannot gain life
        behemothHand.moveTo(Region.READY);
        behemothHand.set(Attributes.LIFE, 4);
        behemothHand.set(Attributes.LIFE, 6);
        assertThat(behemothHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // 3. Round 1 PRESS step at [OBL]: burn 1 life for 1 press
        CombatView combat = CombatView.createStandalone(t.game(), behemothHand.id(), bobVamp.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        int lifeBeforePress = behemothHand.optionalInteger(Attributes.LIFE, 0);
        assertThat(lifeBeforePress).isEqualTo(3); // took 1 hand damage from Anson (4 -> 3)
        assertThat(isUsable(t, "102304:press", behemothHand, behemothHand)).isTrue();
        t.playAction(t.alice(), "102304:press", behemothHand, behemothHand);
        assertThat(behemothHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(lifeBeforePress - 1);
        assertThat(combat.attachedEffects())
                .anyMatch(e -> "102304:press_eff".equals(e.definition().id()));
    }

    @Test
    void pathsInTwoWorldsGrantsStealthAndSuperiorOptionalUnlockOnZombieRecruit() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView monica = t.spawnVampire(t.alice(), MONICA, 6);
        t.spawnVampire(t.bob(), ANSON, 8);
        CardView zombie = t.spawnHandCard(t.alice(), AGGRESSIVE_CORPSE);
        CardView paths = t.spawnHandCard(t.alice(), "102300");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), AGGRESSIVE_CORPSE, monica, zombie);
        ActionView action = t.game().view().currentAction().orElseThrow();
        int stealthBefore = action.stealth();
        assertThat(isUsable(t, "102300_2", monica, paths)).isTrue();

        t.playAction(t.alice(), "102300_2", monica, paths);
        assertThat(action.stealth()).isEqualTo(stealthBefore + 1);

        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.PATHS_IN_TWO_WORLDS_UNLOCK);

        int bloodBeforeUnlock = monica.optionalInteger(Attributes.BLOOD, 0);
        t.provideArg(t.alice(), Attributes.OPTION, "UNLOCK");
        assertThat(monica.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeUnlock - 1);
        assertThat(monica.optionalBoolean(Attributes.LOCKED, true)).isFalse();
    }

    @Test
    void psychophagiaRemovesAshHeapAllyToGain2BloodAndUnlockAndTriggersCappadocianCrypt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView monica = t.spawnVampire(t.alice(), MONICA, 2); // Cap 6, blood 2
        t.spawnVampire(t.bob(), ANSON, 8);
        CardView crypt = t.spawnInPlayCard(t.alice(), "102298"); // Cappadocian Crypt
        CardView bobAshAlly = t.spawnAshHeapCard(t.bob(), AGGRESSIVE_CORPSE);
        CardView psychophagia = t.spawnHandCard(t.alice(), "102302");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102302", monica, psychophagia,
                Arg.of(Attributes.TARGET_CARD, bobAshAlly),
                Arg.of(Attributes.OPTION, "GAIN_2_UNLOCK"));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Ally removed, Monica gained 2 blood (2 -> 4) and unlocked
        assertThat(bobAshAlly.region()).isEqualTo(Region.REMOVED);
        assertThat(monica.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(monica.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // Cappadocian Crypt post-action follow-up opened (Psychophagia requires Hecata)
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CAPPADOCIAN_CRYPT_BLOOD);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, monica);
        assertThat(crypt.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(monica.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void splitTheVeilBurnsCountersOverTwoUnlockPhasesAndResurrectsZombieToReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView monica = t.spawnVampire(t.alice(), MONICA, 6);
        t.spawnVampire(t.bob(), ANSON, 8);
        CardView ashZombie = t.spawnAshHeapCard(t.alice(), AGGRESSIVE_CORPSE);
        CardView split = t.spawnHandCard(t.alice(), "102297");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102297", monica, split);
        t.resolveCurrentActionUnblocked();
        assertThat(split.region()).isEqualTo(Region.IN_PLAY);
        assertThat(split.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Unlock phase 1: burn 1 counter (2 -> 1)
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "102297:burn_counter", t.alice(), split);
        assertThat(split.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(isUsable(t, "102297:burn_counter", t.alice(), split)).isFalse();

        // Unlock phase 2: burn final counter (1 -> 0) -> burns Split the Veil & opens resurrect prompt
        t.game().view().set(Attributes.ROUND, 2);
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "102297:burn_counter", t.alice(), split);
        assertThat(split.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.SPLIT_THE_VEIL_RESURRECT);

        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashZombie);
        assertThat(ashZombie.region()).isEqualTo(Region.READY);
        assertThat(ashZombie.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }

    @Test
    void giantsBloodFillsCapacityAndCanOnlyBePlayedOncePerGame() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView monica = t.spawnVampire(t.alice(), MONICA, 1); // Cap 6, blood 1
        CardView gb1 = t.spawnHandCard(t.alice(), "100824");
        CardView gb2 = t.spawnHandCard(t.alice(), "100824");

        t.enterMasterPhase(t.alice(), 2);
        t.playAction(t.alice(), "100824", t.alice(), gb1, Arg.of(Attributes.TARGET_MINION, monica));
        assertThat(monica.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(isUsable(t, "100824", t.alice(), gb2)).isFalse();
    }
}
