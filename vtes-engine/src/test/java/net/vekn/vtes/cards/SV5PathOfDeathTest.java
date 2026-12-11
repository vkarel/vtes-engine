package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Fifth Edition (Sabbat) — Path of Death (SV5:PDeath) finish cards:
 * Fiorella, Empty One (102322), Freakish Conglomeration (102324), Gravebound Drone (102326),
 * Gifts From Hereafter (102325), and Target Vitals (101942).
 */
class SV5PathOfDeathTest {

    // Abderrahim, Death's Hand (Sabbat, Path of Death and the Soul, tha AUS DOM OBL POT)
    private static final String ABDERRAHIM = "201734";
    // Anson (Camarilla Toreador, Cap 8)
    private static final String ANSON = "200105";
    // Aggressive Corpse (Zombie Ally)
    private static final String AGGRESSIVE_CORPSE = "102286";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allPathOfDeathCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("102322", "102324", "102326", "102325", "101942", "102314", "102142")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void fiorellaLocksToGiveAnotherWraithOrZombieStealthOrIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView fiorella = t.spawnAlly(t.alice(), "102322", 1);
        CardView zombie = t.spawnAlly(t.alice(), AGGRESSIVE_CORPSE, 3);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);

        // 1. Lock Fiorella for +1 stealth on zombie's action (only when stealth is needed; cannot target self)
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, zombie);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.stealth()).isZero();
        assertThat(isUsable(t, "102322:stealth", zombie, fiorella)).isFalse();
        t.passActionImpulse(t.alice());
        bleed.declareBlock(t.bob().id(), anson.id());
        t.passActionImpulseTo(t.alice());
        assertThat(isUsable(t, "102322:stealth", zombie, fiorella)).isTrue();
        assertThat(isUsable(t, "102322:stealth", fiorella, fiorella)).isFalse();
        t.playAction(t.alice(), "102322:stealth", zombie, fiorella);
        assertThat(fiorella.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 2. Unlock Fiorella; lock for +1 intercept when zombie blocks Bob's Anson (+1 stealth)
        fiorella.set(Attributes.LOCKED, false);
        zombie.set(Attributes.LOCKED, false);
        anson.set(Attributes.LOCKED, false);
        anson.set(Attributes.STEALTH, 1);
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), StandardGameActions.BLEED, anson);
        ActionView bobBleed = t.game().view().currentAction().orElseThrow();
        t.passActionImpulse(t.bob());
        bobBleed.declareBlock(t.alice().id(), zombie.id());
        t.passActionImpulseTo(t.alice());
        assertThat(isUsable(t, "102322:intercept", zombie, fiorella)).isTrue();
        t.playAction(t.alice(), "102322:intercept", zombie, fiorella);
        assertThat(fiorella.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobBleed.intercept()).isEqualTo(1);
    }

    @Test
    void freakishConglomerationBurns1LifeMandatorilyDuringUnlockPhase() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView freak = t.spawnAlly(t.alice(), "102324", 2);

        t.enterUnlockPhase(t.alice());
        assertThat(isUsable(t, "102324:unlock_burn_life", t.alice(), freak)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("102324:unlock_burn_life")
                .isMandatory(t.game(), freak, t.alice())).isTrue();
        t.playAction(t.alice(), "102324:unlock_burn_life", t.alice(), freak);
        assertThat(freak.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Next unlock phase: 1 -> 0 burns Freakish Conglomeration
        t.advanceToNextUnlock(t.alice());
        t.playAction(t.alice(), "102324:unlock_burn_life", t.alice(), freak);
        assertThat(freak.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void graveboundDronePreventsDamageAndAtSuperiorBoostsBleedUsingAnotherCopy() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView drone1 = t.spawnAlly(t.alice(), "102326", 2);
        drone1.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        CardView drone2 = t.spawnAlly(t.alice(), "102326", 2);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);

        // 1. Superior bleed boost: drone1 burns 1 life from drone2 for +1 bleed
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, drone1);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.bleedAmount()).isEqualTo(1);
        assertThat(isUsable(t, "102326:bleed", drone1, drone2)).isTrue();
        assertThat(isUsable(t, "102326:bleed", drone1, drone1)).isFalse();
        t.playAction(t.alice(), "102326:bleed", drone1, drone2);
        assertThat(drone2.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 2. Combat: drone2 burns its last life (1 -> 0, burns) to prevent 1 damage to drone1
        CombatView combat = CombatView.createStandalone(t.game(), drone1.id(), anson.id());
        assertThat(combat.isEquipmentForbidden(drone1.id())).isTrue();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        assertThat(isUsable(t, "102326:prevent", drone1, drone2)).isTrue();
        t.playAction(t.alice(), "102326:prevent", drone1, drone2);
        assertThat(drone2.region()).isEqualTo(Region.ASH_HEAP);
        var preventEffect = combat.attachedEffects().stream()
                .filter(e -> "102326:prevent_eff".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.passCombatImpulse(t.bob());
        combat.preventDamage(t.alice().id(), preventEffect.id(), "prevent",
                t.damagePacketFor(drone1).packetId(), 1);
        t.finishCombat();
        assertThat(drone1.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }

    @Test
    void giftsFromHereafterBoostsActingZombieBleedAndUnlocksAllyAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abderrahim = t.spawnVampire(t.alice(), ABDERRAHIM, 9);
        CardView zombie = t.spawnAlly(t.alice(), AGGRESSIVE_CORPSE, 3);
        CardView gifts = t.spawnHandCard(t.alice(), "102325");

        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, zombie);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        int bleedBefore = bleed.bleedAmount();
        assertThat(isUsable(t, "102325_2", abderrahim, gifts)).isTrue();
        t.playAction(t.alice(), "102325_2", abderrahim, gifts);
        assertThat(bleed.bleedAmount()).isEqualTo(bleedBefore + 1);

        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.GIFTS_FROM_HEREAFTER_UNLOCK);
        t.provideArg(t.alice(), Attributes.OPTION, "UNLOCK");
        assertThat(abderrahim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);
        assertThat(zombie.optionalBoolean(Attributes.LOCKED, true)).isFalse();
    }

    @Test
    void targetVitalsAdds2DamageAndBlocksPressesOrCanBeCancelledByDiscarding2CombatCards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abderrahim = t.spawnVampire(t.alice(), ABDERRAHIM, 9);
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8);
        CardView tv1 = t.spawnHandCard(t.alice(), "101942");
        CardView tv2 = t.spawnHandCard(t.alice(), "101942");
        CardView bobBlade = t.attachInPlayCard(t.bob(), anson, "102359"); // has CONTINUE press

        // 1. Target Vitals resolves -> Abderrahim (str 2) inflicts 2 + 2 = 4 damage (Anson 8 -> 4),
        //    and Anson cannot press this round!
        CombatView combat = CombatView.createStandalone(t.game(), abderrahim.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playAction(t.alice(), "101942", abderrahim, tv1);
        // Aim limit: only 1 aim per strike
        assertThat(isUsable(t, "101942", abderrahim, tv2)).isFalse();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(anson.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(combat.isCannotPressThisRound(anson.id())).isTrue();
        t.passCombatImpulse(t.alice());
        assertThatThrownBy(() -> combat.declarePress(
                t.bob().id(), bobBlade.id(), "102359:press", PressDirection.CONTINUE))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.finishCombat();

        // 2. Target Vitals cancelled by Bob discarding 2 combat cards from hand!
        CardView bobCombat1 = t.spawnHandCard(t.bob(), "101942");
        CardView bobCombat2 = t.spawnHandCard(t.bob(), "101942");
        CombatView combat2 = CombatView.createStandalone(t.game(), abderrahim.id(), anson.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseAction(t.alice(), "101942", abderrahim, tv2);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(isUsable(t, StandardGameActions.TARGET_VITALS_CANCEL, t.bob(), null)).isTrue();
        t.chooseAction(t.bob(), StandardGameActions.TARGET_VITALS_CANCEL, t.bob());
        t.provideArg(t.bob(), Attributes.TARGET_CARD, bobCombat1.id() + "," + bobCombat2.id());
        t.passCancelWindow();

        assertThat(bobCombat1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobCombat2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tv2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat2.attachedEffects())
                .noneMatch(e -> "101942:aim".equals(e.definition().id()));
    }
}
