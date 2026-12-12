package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * Integration tests for V5 Brujah preconstructed deck cards:
 * 101532 Quickness, 101239 Monkey Wrench, 102218 Bait and Switch,
 * 101772 Show of Force, 100052 The Anarch Free Press, 100297 Carfax Abbey,
 * 100794 Frontal Assault, 100913 Heroic Might, 100303 Carver's Meat Packing and
 * Storage.
 */
class V5BrujahTest {

        @Test
        void quicknessGrantsLimitedAndUnlimitedAdditionalStrikeOncePerRound() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView brujah = t.spawnVampire(t.alice(), "201800", 5);
                brujah.set(Disciplines.CELERITY, "SUPERIOR");
                CardView opp = t.spawnVampire(t.bob(), "201803", 5);
                CardView q1 = t.spawnHandCard(t.alice(), "101532");
                CardView q2 = t.spawnHandCard(t.alice(), "101532");

                CombatView combat = t.bleedAndBlock(t.alice(), brujah, t.bob(), opp);

                // Not usable before GAIN_ADDITIONAL_STRIKE
                assertThatThrownBy(() -> t.chooseAction(t.alice(), "101532_2", brujah, q1))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("not usable");

                // Superior [CEL]: +1 unlimited additional strike in GAIN_ADDITIONAL_STRIKE
                combat.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
                combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
                t.game().view().setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);
                t.playAction(t.alice(), "101532_2", brujah, q1);
                assertThat(combat.additionalStrikes(brujah.id())).isEqualTo(1);
                assertThat(combat.limitedAdditionalStrikeUsed(brujah.id())).isFalse();

                // Bob passes impulse back to Alice; cannot play a second Quickness in the same
                // round
                t.passCombatImpulse(t.bob());
                assertThatThrownBy(() -> t.chooseAction(t.alice(), "101532", brujah, q2))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("not usable");
        }

        @Test
        void monkeyWrenchPaysVariableBloodForLimitedBleedBonus() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView anarch = t.spawnVampire(t.alice(), "201800", 5);
                anarch.set(Attributes.SECT, Sect.ANARCH.name());
                CardView wrench = t.spawnHandCard(t.alice(), "101239");

                int bobPoolBefore = t.bob().pool();
                ActionView action = t.declareBleed(t.alice(), anarch);
                t.playAction(t.alice(), "101239", anarch, wrench, Arg.of(Attributes.AMOUNT, "3"));

                assertThat(anarch.blood()).isEqualTo(2);
                assertThat(action.bleedAmount()).isEqualTo(4);

                t.passAllActionImpulse();
                assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 4);
        }

        @Test
        void baitAndSwitchLocksBaronAndRedirectsBleedAfterBlocksDeclined() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView bleeder = t.spawnVampire(t.alice(), "201800", 5);
                CardView baron = t.spawnVampire(t.bob(), "201803", 5);
                baron.set(Attributes.TITLE, Title.BARON.name());
                CardView bait = t.spawnHandCard(t.bob(), "102218");

                int carolPoolBefore = t.carol().pool();
                ActionView action = t.declareBleed(t.alice(), bleeder);
                t.advanceActionTo(ActionState.BLOCKS_DECLINED);

                // Alice passes impulse in BLOCKS_DECLINED -> Bob plays Bait and Switch
                // targeting Carol
                t.passActionImpulse(t.alice())
                                .playAction(t.bob(), "102218", baron, bait,
                                                Arg.of(Attributes.TARGET_PLAYER, t.carol()));

                assertThat(baron.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                assertThat(action.targetPlayerId()).contains(t.carol().id());
                assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);

                t.passAllActionImpulse();
                assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 1);
        }

        @Test
        void showOfForceBleedsAndGrantsStrengthWhenBlockedInRoundOne() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView brujah = t.spawnVampire(t.alice(), "201800", 5);
                brujah.set(Disciplines.POTENCE, "SUPERIOR");
                brujah.set(Disciplines.PRESENCE, "SUPERIOR");
                CardView opp = t.spawnVampire(t.bob(), "201803", 5);
                CardView show = t.spawnHandCard(t.alice(), "101772");

                t.playAction(t.alice(), "101772_2", brujah, show);
                assertThat(t.currentAction().bleedAmount()).isEqualTo(3);

                t.passActionImpulse(t.alice())
                                .declareBlock(t.bob(), opp)
                                .passActionImpulse(t.bob())
                                .passAllActionImpulse();

                CombatView combat = t.currentCombat();
                assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
                int baseStrength = combat.effectiveStrength(brujah.id());

                t.playAction(t.alice(), StandardGameActions.SHOW_OF_FORCE_STRENGTH_SUP, brujah, null);
                assertThat(combat.effectiveStrength(brujah.id())).isEqualTo(baseStrength + 2);
        }

        @Test
        void anarchFreePressGrantsInterceptAndAddsBloodAfterAnarchHunt() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView anarch = t.spawnVampire(t.alice(), "201800", 3);
                anarch.set(Attributes.SECT, Sect.ANARCH.name());
                CardView press = t.spawnHandCard(t.alice(), "100052");

                int poolBefore = t.alice().pool();
                t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), press);
                assertThat(press.isInPlay()).isTrue();
                assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

                // Anarch hunts successfully -> follow-up prompt locks Press to add +1 blood
                // (total +2)
                t.enterMinionPhase(t.alice())
                                .playAction(t.alice(), StandardGameActions.HUNT, anarch, null)
                                .passAllActionImpulse();

                assertThat(t.game().view().currentGameAction())
                                .isPresent()
                                .get()
                                .satisfies(ga -> assertThat(ga.definition().id())
                                                .isEqualTo(StandardGameActions.ANARCH_FREE_PRESS_HUNT));
                t.provideArg(t.alice(), Attributes.ANARCH_FREE_PRESS_CHOICE, "YES").passAllActionImpulse();

                assertThat(press.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                assertThat(anarch.blood()).isEqualTo(5);

                // Unlock press and anarch and test +1 intercept reaction (Carol is Alice's
                // predator)
                press.set(Attributes.LOCKED, false);
                anarch.set(Attributes.LOCKED, false);
                CardView carolMinion = t.spawnVampire(t.carol(), "201803", 5);
                carolMinion.set(Attributes.STEALTH, 1);

                t.enterMinionPhase(t.carol());
                ActionView act = t.declareBleed(t.carol(), carolMinion);
                t.passActionImpulse(t.carol()).declareBlock(t.alice(), anarch);

                int interceptBefore = act.intercept();
                t.playAction(t.alice(), "100052:intercept", anarch, press);

                assertThat(press.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                assertThat(act.intercept()).isEqualTo(interceptBefore + 1);
        }

        @Test
        void carfaxAbbeyFeedsOneAnarchOrTwoWithReadyBaron() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView anarch1 = t.spawnVampire(t.alice(), "201800", 2);
                anarch1.set(Attributes.SECT, Sect.ANARCH.name());
                CardView anarch2 = t.spawnVampire(t.alice(), "201803", 2);
                anarch2.set(Attributes.SECT, Sect.ANARCH.name());
                CardView carfax = t.spawnHandCard(t.alice(), "100297");

                t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), carfax);
                assertThat(carfax.isInPlay()).isTrue();

                // Without a ready Baron, Carfax exposes maxSelections=1 and feeds 1 Anarch
                // (once per turn)
                t.enterUnlockPhase(t.alice());
                t.chooseAction(t.alice(), "100297_2", t.alice(), carfax);
                var specNoBaron = (net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec) t.game().view()
                                .currentGameAction().orElseThrow().argumentPromptSpec().orElseThrow();
                assertThat(specNoBaron.minSelections()).isEqualTo(1);
                assertThat(specNoBaron.maxSelections()).isEqualTo(1);
                t.provideArg(t.alice(), Attributes.TARGET_MINION, anarch1);
                assertThat(anarch1.blood()).isEqualTo(3);

                // Cannot be invoked a second time in the same unlock phase (no interleaving)
                assertThatThrownBy(() -> t.chooseAction(t.alice(), "100297_2", t.alice(), carfax))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("not usable");

                // Leaving unlock phase resets HG flags; on the next unlock phase with a ready
                // Baron,
                // Carfax feeds BOTH Anarchs in one single action
                anarch1.set(Attributes.TITLE, Title.BARON.name());
                t.enterMasterPhase(t.alice(), 1);
                t.enterUnlockPhase(t.alice());
                t.chooseAction(t.alice(), "100297_2", t.alice(), carfax);
                var specWithBaron = (net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec) t.game().view()
                                .currentGameAction().orElseThrow().argumentPromptSpec().orElseThrow();
                assertThat(specWithBaron.minSelections()).isEqualTo(1);
                assertThat(specWithBaron.maxSelections()).isEqualTo(2);
                t.provideArg(t.alice(), Attributes.TARGET_MINION, anarch1.id() + "," + anarch2.id());
                assertThat(anarch1.blood()).isEqualTo(4);
                assertThat(anarch2.blood()).isEqualTo(3);

                // Cannot be invoked again even if Baron fed only 1 or both Anarchs
                assertThatThrownBy(() -> t.chooseAction(t.alice(), "100297_2", t.alice(), carfax))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("not usable");
        }

        @Test
        void frontalAssaultEntersCombatGainsPoolOnPreyTorporAndBurnsInInfluencePhase() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView brujah = t.spawnVampire(t.alice(), "201800", 5);
                CardView preyMinion1 = t.spawnVampire(t.bob(), "201803", 5);
                t.spawnVampire(t.bob(), "201804", 5);
                CardView frontal = t.spawnHandCard(t.alice(), "100794");

                t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), frontal);
                assertThat(frontal.isInPlay()).isTrue();

                // Minion enters combat with prey's minion via Frontal Assault
                t.enterMinionPhase(t.alice())
                                .playAction(t.alice(), "100794:enter_combat", brujah, frontal,
                                                Arg.of(Attributes.TARGET_MINION, preyMinion1))
                                .passAllActionImpulse();
                assertThat(t.game().view().currentCombat()).isPresent();
                t.currentCombat().enterEndOfCombat();
                t.finishCombat();

                // When ready prey minion goes to torpor, Alice gains 1 pool
                int alicePoolBefore = t.alice().pool();
                t.pushAndHandle(Events.changeMinionRegion(preyMinion1.id(), Region.TORPOR,
                                RegionChangeCause.CARD_EFFECT));
                assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);

                // Entering INFLUENCE phase burns Frontal Assault and burns 1 pool per remaining
                // ready prey minion (1)
                t.enterPhase(t.alice(), Phase.INFLUENCE);
                assertThat(frontal.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
        }

        @Test
        void heroicMightGrantsStrengthStrikesAndBurnsInTorpor() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView brujah = t.spawnVampire(t.alice(), "201800", 6);
                brujah.set(Disciplines.POTENCE, "SUPERIOR");
                CardView opp = t.spawnVampire(t.bob(), "201803", 5);
                CardView eq = t.attachInPlayCard(t.bob(), opp, "100001");
                CardView heroic = t.spawnHandCard(t.alice(), "100913");

                t.playAction(t.alice(), "100913_2", brujah, heroic).passAllActionImpulse();
                assertThat(heroic.isInPlay()).isTrue();
                assertThat(brujah.attachedViews()).contains(heroic);
                assertThat(brujah.blood()).isEqualTo(3);

                // Combat: +2 strength at superior and can strike: burn equipment
                brujah.set(Attributes.LOCKED, false);
                CombatView combat = t.bleedAndBlock(t.alice(), brujah, t.bob(), opp);
                assertThat(combat.effectiveStrength(brujah.id())).isEqualTo(3);

                t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                                .playAction(t.alice(), "100913:burn_equipment", brujah, heroic)
                                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                                .finishCombat();
                assertThat(eq.region()).isEqualTo(Region.ASH_HEAP);

                // Entering torpor burns Heroic Might
                t.pushAndHandle(Events.changeMinionRegion(brujah.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                assertThat(heroic.region()).isEqualTo(Region.ASH_HEAP);
        }

        @Test
        void carversMeatPackingPlacesHostageBlocksRescueAddsBloodAndBurnsCounters() {
                CardTestHarness t = CardTestHarness.threePlayer();
                CardView rescuer = t.spawnVampire(t.alice(), "201800", 5);
                CardView smallVamp = t.spawnVampire(t.bob(), "201803", 3);
                smallVamp.set(Attributes.CAPACITY, 3);
                CardView carvers = t.spawnHandCard(t.alice(), "100303");

                t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), carvers);
                assertThat(carvers.isInPlay()).isTrue();

                // Small vampire goes to torpor -> gets 1 hostage counter
                t.pushAndHandle(Events.changeMinionRegion(smallVamp.id(), Region.TORPOR,
                                RegionChangeCause.CARD_EFFECT));
                assertThat(smallVamp.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0)).isEqualTo(1);

                // Cannot rescue or diablerize while hostage counters are present
                t.enterMinionPhase(t.alice());
                assertThatThrownBy(() -> t.chooseAction(t.alice(), StandardGameActions.RESCUE, rescuer))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("not usable");

                // Lock Carver's during Master phase to add X=1 blood to rescuer
                rescuer.set(Attributes.CAPACITY, 7);
                t.enterMasterPhase(t.alice(), 1)
                                .playAction(t.alice(), "100303:add_blood", t.alice(), carvers,
                                                Arg.of(Attributes.TARGET_MINION, rescuer));
                assertThat(carvers.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                assertThat(rescuer.blood()).isEqualTo(6);

                // During Unlock phase, ready vampire burns 2 blood to burn hostage counters
                t.enterUnlockPhase(t.alice())
                                .playAction(t.alice(), "100303:burn_hostage", rescuer, carvers,
                                                Arg.of(Attributes.TARGET_MINION, smallVamp));
                assertThat(rescuer.blood()).isEqualTo(4);
                assertThat(smallVamp.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0)).isEqualTo(0);
        }
}
