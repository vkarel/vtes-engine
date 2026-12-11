package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for the final New Blood (NB) library cards:
 * Secure Haven (101711), Flaming Candle (100743), Sniper Rifle (101816),
 * and Slaughtering the Herd (101801).
 */
class NewBloodFinishTest {

    // Gilbert Duane (Camarilla Malkavian, Cap 7, AUS DOM OBF, Prince)
    private static final String GILBERT = "200517";
    // Anson (Camarilla Toreador, Cap 8, AUS CEL PRE, Prince)
    private static final String ANSON = "200105";
    // Gideon Fontaine (Camarilla Ventrue, Cap 3, PRE)
    private static final String GIDEON = "200516";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allNewBloodFinishCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("101711", "100743", "101816", "101801")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void secureHavenProtectsFromOpponentActionsSurchargesMastersAndBurnsOnTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), GILBERT, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView secureHaven = t.spawnHandCard(t.alice(), "101711");
        CardView bloodDoll = t.spawnHandCard(t.alice(), "100199"); // 0 pool Master targeting vampire

        t.alice().set(Attributes.POOL, 20);
        t.enterMasterPhase(t.alice(), 2);

        // 1. Alice plays Secure Haven (1 pool) on Gilbert
        t.playAction(t.alice(), "101711", t.alice(), secureHaven, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(secureHaven.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceVamp.attachedViews()).contains(secureHaven);

        // 2. Master card targeting Gilbert costs +1 additional pool (Blood Doll 0 -> 1 pool)
        t.playAction(t.alice(), "100199", t.alice(), bloodDoll, Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(t.alice().pool()).isEqualTo(18);

        // 3. Bob cannot target Gilbert with an action (e.g., Bum's Rush 100266)
        CardView rush = t.spawnHandCard(t.bob(), "100266");
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), "100266", bobVamp, rush);
        assertThatThrownBy(() -> t.provideArg(t.bob(), Attributes.TARGET_MINION, aliceVamp))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.game().view().currentGameAction().orElseThrow().cancelDuringArguments();
        t.game().handleAllEvents();

        // 4. When Gilbert goes to torpor, uncontested Secure Haven burns
        t.game().queue().push(Events.changeMinionRegion(aliceVamp.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();
        assertThat(secureHaven.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void flamingCandleEnforcesOnePerGameAndBurnsForUnblockableByVampires() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), GILBERT, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView bobAlly = t.spawnAlly(t.bob(), "102144", 5); // War Ghoul (Ally)
        CardView candle1 = t.spawnHandCard(t.alice(), "100743");
        CardView candle2 = t.spawnHandCard(t.alice(), "100743");

        t.enterMinionPhase(t.alice());
        // 1. Equip first Flaming Candle
        t.playAction(t.alice(), "100743", actor, candle1);
        t.resolveCurrentActionUnblocked();
        assertThat(candle1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(actor.attachedViews()).contains(candle1);

        // 2. Second Flaming Candle cannot be equipped in the same game
        actor.set(Attributes.LOCKED, false);
        assertThat(isUsable(t, "100743", actor, candle2)).isFalse();

        // 3. Declare Bleed -> burn 1 blood + Flaming Candle as action is announced -> vampires cannot block, allies can
        t.playAction(t.alice(), StandardGameActions.BLEED, actor, null);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(isUsable(t, "100743:unblockable", actor, candle1)).isTrue();

        t.playAction(t.alice(), "100743:unblockable", actor, candle1);
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(candle1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleed.isBlockingForbidden(bobVamp)).isTrue();
        assertThat(bleed.isBlockingForbidden(bobAlly)).isFalse();
    }

    @Test
    void sniperRifleSetsLongRangeOnBlockSkipsDetermineRangeAndStrikesFor2R() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView attacker = t.spawnVampire(t.alice(), GILBERT, 7);
        CardView blocker = t.spawnVampire(t.bob(), ANSON, 8);
        CardView rifle = t.attachInPlayCard(t.bob(), blocker, "101816"); // Sniper Rifle already equipped

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.BLEED, attacker, null);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);

        // Alice passes BEFORE_RANGE -> Bob gets impulse and uses Sniper Rifle to set range to LONG
        t.passCombatImpulse(t.alice());
        assertThat(isUsable(t, "101816:set_long_range", blocker, rifle)).isTrue();
        t.playAction(t.bob(), "101816:set_long_range", blocker, rifle);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(isUsable(t, "101816:set_long_range", blocker, rifle)).isFalse(); // cannot reset once set

        // Both pass BEFORE_RANGE -> skips DETERMINE_RANGE directly to BEFORE_STRIKES
        while (combat.step() == CombatStep.BEFORE_RANGE) {
            var imp = combat.impulsePlayerId().orElseThrow();
            t.passCombatImpulse(imp.equals(t.alice().id()) ? t.alice() : t.bob());
        }
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);

        // Both pass BEFORE_STRIKES -> CHOOSE_STRIKES: Alice hand strikes (ineffective at LONG), Bob strikes with Sniper Rifle (2R)
        t.passCombatImpulse(t.alice());
        t.passCombatImpulse(t.bob());
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseWeaponStrike(t.bob(), rifle);

        // Damage resolution -> Alice takes 2 damage from Sniper Rifle (7 -> 5 blood)
        while (t.game().view().currentCombat().isPresent()) {
            CombatView c = t.game().view().currentCombat().orElseThrow();
            var imp = c.impulsePlayerId().orElse(t.alice().id());
            t.passCombatImpulse(imp.equals(t.alice().id()) ? t.alice() : t.bob());
        }
        assertThat(attacker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void slaughteringTheHerdInferiorBlocksAlliesAndSuperiorDrainsBloodOnActions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), GILBERT, 6); // DOM, cap 7
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 6);
        CardView bobAlly = t.spawnAlly(t.bob(), "102144", 5);
        CardView sthInf = t.spawnHandCard(t.alice(), "101801");
        CardView sthSup = t.spawnHandCard(t.alice(), "101801");

        t.enterMinionPhase(t.alice());
        // 1. [dom]: +2 bleed, allies cannot block
        t.playAction(t.alice(), "101801", actor, sthInf);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.bleedAmount()).isEqualTo(3);
        assertThat(bleed.isBlockingForbidden(bobAlly)).isTrue();
        assertThat(bleed.isBlockingForbidden(bobVamp)).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(17); // 20 - 3
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // paid 2 blood

        // 2. [DOM]: attach to predator's vampire (Bob in 2-player is both prey & predator)
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101801_2", actor, sthSup, Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(sthSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobVamp.attachedViews()).contains(sthSup);
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // paid 2 blood

        // 3. When Bob's attached vampire announces an action, 1 blood moves from Bob's vampire to Alice's vampire
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.HUNT, bobVamp, null);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 6 -> 5
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 2 -> 3
        assertThat(t.game().views().filter(ActionLogView.class::isInstance).map(ActionLogView.class::cast))
                .anyMatch(l -> "101801:blood_drain".equals(l.gameActionId()));
        t.resolveCurrentActionUnblocked(); // hunt gains 1 blood -> 6

        // 4. Bob's vampire can burn 4 blood during minion phase to burn Slaughtering the Herd
        assertThat(isUsable(t, "101801:burn_self", bobVamp, sthSup)).isTrue();
        t.playAction(t.bob(), "101801:burn_self", bobVamp, sthSup);
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 6 - 4
        assertThat(sthSup.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void slaughteringTheHerdSuperiorBurnsWhenActingVampireLeavesReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), GILBERT, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 6);
        CardView sthSup = t.spawnHandCard(t.alice(), "101801");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101801_2", actor, sthSup, Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(sthSup.region()).isEqualTo(Region.IN_PLAY);

        t.game().queue().push(Events.changeMinionRegion(actor.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();
        assertThat(sthSup.region()).isEqualTo(Region.ASH_HEAP);
    }
}
