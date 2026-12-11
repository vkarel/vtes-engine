package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Anarchs Gangs ({@code Anarchs:PAG}) Batch 3 combat cards:
 * Amaranth ({@code 100043}), Boxed In ({@code 100244}),
 * Dead-End Alley ({@code 100504}), Fast Hands ({@code 100704}),
 * Improvised Tactics ({@code 100965}), Trap ({@code 102012}),
 * and Undead Persistence ({@code 102060}).
 */
class AnarchsGangsBatch3Test {

    private static final String APPOLONIUS = "200126"; // dom CEL FOR POT PRE (cap 10)
    private static final String ANATOLE = "200079"; // dom for AUS DEM OBF (cap 8)
    private static final String BRUNHILDE = "200224"; // ANI FOR PRO (cap 8)
    private static final String KARL = "200755"; // pre san FOR POT (cap 6)
    private static final String MAGNUM = "100001"; // .44 Magnum (ranged weapon)
    private static final String WAR_GHOUL = "102144"; // Ally

    @Test
    void allBatch3CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of("100043", "100244", "100504", "100704", "100965", "102012", "102060")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void amaranthDiablerizesOpposingVampireGoingToTorporStartsBloodHuntAndRespectsRestrictions() {
        // 1. Positive case: opposing vampire goes to torpor via aggravated damage with 2 blood + .44 Magnum
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), BRUNHILDE, 5);
        CardView bob = t.spawnVampire(t.bob(), KARL, 2);
        CardView magnum = t.attachInPlayCard(t.bob(), bob, MAGNUM);
        CardView claws = t.spawnHandCard(t.alice(), "100357"); // Claws of the Dead (1 agg hand)
        CardView amaranth = t.spawnHandCard(t.alice(), "100043");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_STRIKES, t.alice());
        // Not usable before anyone is going to torpor
        assertThat(t.usableActions(amaranth, alice)).isEmpty();

        // Inflict 1 aggravated damage on Bob -> marks Bob for TORPOR while retaining 2 blood
        combat.addPendingDamagePacket(net.vekn.vtes.effects.combat.DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(bob.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(alice.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        combat.set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulse(t.alice());
        t.passCombatImpulse(t.bob());

        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(combat.isGoingToTorpor(bob.id())).isTrue();
        assertThat(t.usableActions(amaranth, alice)).hasSize(1);

        t.playAction(t.alice(), "100043", alice, amaranth);
        assertThat(bob.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(7); // 5 + 2 stolen from Bob
        assertThat(alice.attachedViews()).anyMatch(v -> magnum.id().equals(v.id()));
        assertThat(magnum.controllerId()).isEqualTo(t.alice().id());

        // Finish combat -> Blood Hunt referendum starts on Alice
        t.finishCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentReferendum())
                .isPresent()
                .get()
                .satisfies(ref -> {
                    assertThat(ref.isBloodHunt()).isTrue();
                    assertThat(ref.callingMinionId()).contains(alice.id());
                });
        assertThat(claws.region()).isEqualTo(Region.HAND);

        // 2. Negative check: vampire also going to torpor cannot play Amaranth; ally cannot be Amaranth'd
        CardTestHarness tNeg = CardTestHarness.threePlayer();
        CardView aliceNeg = tNeg.spawnVampire(tNeg.alice(), KARL, 0);
        CardView bobNeg = tNeg.spawnVampire(tNeg.bob(), BRUNHILDE, 0);
        CardView amaranthNeg = tNeg.spawnHandCard(tNeg.alice(), "100043");
        CombatView cNeg = tNeg.startCombatAtStep(aliceNeg, bobNeg, CombatStep.CHOOSE_STRIKES, tNeg.alice());
        tNeg.chooseStrike(tNeg.alice(), StrikeKind.HAND_STRIKE);
        tNeg.chooseStrike(tNeg.bob(), StrikeKind.HAND_STRIKE);
        tNeg.advanceCombatTo(CombatStep.END_OF_ROUND);
        assertThat(cNeg.isGoingToTorpor(aliceNeg.id())).isTrue();
        assertThat(cNeg.isGoingToTorpor(bobNeg.id())).isTrue();
        assertThat(tNeg.usableActions(amaranthNeg, aliceNeg)).isEmpty();
        tNeg.finishCombat();

        CardTestHarness tAlly = CardTestHarness.threePlayer();
        CardView aliceAlly = tAlly.spawnVampire(tAlly.alice(), KARL, 5);
        CardView bobAlly = tAlly.spawnAlly(tAlly.bob(), WAR_GHOUL, 1);
        CardView amaranthAlly = tAlly.spawnHandCard(tAlly.alice(), "100043");
        tAlly.startCombatAtStep(aliceAlly, bobAlly, CombatStep.CHOOSE_STRIKES, tAlly.alice());
        tAlly.chooseStrike(tAlly.alice(), StrikeKind.HAND_STRIKE);
        tAlly.chooseStrike(tAlly.bob(), StrikeKind.HAND_STRIKE);
        tAlly.advanceCombatTo(CombatStep.END_OF_ROUND);
        assertThat(tAlly.usableActions(amaranthAlly, aliceAlly)).isEmpty();
        tAlly.finishCombat();
    }

    @Test
    void boxedInGrantsPressAndDelaysReplacementUntilAfterCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 5);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 5);
        CardView boxedIn = t.spawnHandCard(t.alice(), "100244");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), "100504");
        }
        t.spawnLibraryCard(t.alice(), "100504");
        assertThat(t.alice().hand()).hasSize(7);

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.PRESS, t.alice());
        t.playAction(t.alice(), "100244", alice, boxedIn);
        assertThat(t.alice().delayedReplacementCount()).isEqualTo(1);
        assertThat(t.alice().hand()).hasSize(6);

        t.pressFromEffect(t.alice(), "100244:press", "press", PressDirection.CONTINUE);
        assertThat(combat.pressContinues()).isTrue();
        assertThat(t.alice().hand()).hasSize(6);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(t.alice().delayedReplacementCount()).isZero();
        assertThat(t.alice().hand()).hasSize(7);
    }

    @Test
    void deadEndAlleyGrantsContinueOnlyPress() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 5);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 5);
        CardView alley = t.spawnHandCard(t.alice(), "100504");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.PRESS, t.alice());
        t.playAction(t.alice(), "100504", alice, alley);
        assertThat(combat.availablePressGrants(alice.id()))
                .anyMatch(p -> "press".equals(p.grant().grantId())
                        && p.direction() == PressDirection.CONTINUE);

        t.pressFromEffect(t.alice(), "100504:press", "press", PressDirection.CONTINUE);
        assertThat(combat.pressContinues()).isTrue();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
    }

    @Test
    void fastHandsStealsWeaponAndSuperiorFirstStrikeFizzlesOpposingWeaponStrike() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 6); // CEL
        CardView bob = t.spawnVampire(t.bob(), KARL, 6);
        CardView fastHands = t.spawnHandCard(t.alice(), "100704");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Ruling [RTR 19980928]: not usable if opponent has no weapon
        assertThat(t.usableActions(fastHands, alice)).isEmpty();

        // Equip Bob with .44 Magnum -> usable at close range
        CardView magnum = t.attachInPlayCard(t.bob(), bob, MAGNUM);
        assertThat(t.usableActions(fastHands, alice)).hasSize(2);

        // Play [CEL] Fast Hands (first strike steal weapon) -> auto-declares Alice's strike against Bob's .44 Magnum strike
        t.playAction(t.alice(), "100704_2", alice, fastHands,
                Arg.of(Attributes.TARGET_CARD, magnum.id()));
        t.chooseWeaponStrike(t.bob(), magnum);
        t.advanceCombatTo(CombatStep.PRESS);

        // First Strike stole Magnum before Bob's normal strike -> Alice took 0 damage (5 blood left after 1 blood cost)
        assertThat(alice.attachedViews()).anyMatch(v -> magnum.id().equals(v.id()));
        assertThat(bob.attachedViews()).noneMatch(v -> magnum.id().equals(v.id()));
        assertThat(magnum.controllerId()).isEqualTo(t.alice().id());
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        t.finishCombat();
    }

    @Test
    void improvisedTacticsRequiresAnarchRound1LimitOneAndImplementsAusPotPro() {
        // 1. [aus]: draws 1 card during press step and prompts discard down to hand size
        CardTestHarness tAus = CardTestHarness.threePlayer();
        CardView aliceAus = tAus.spawnVampire(tAus.alice(), ANATOLE, 6);
        CardView bobAus = tAus.spawnVampire(tAus.bob(), KARL, 6);
        CardView itAus = tAus.spawnHandCard(tAus.alice(), "100965");
        CardView itSecond = tAus.spawnHandCard(tAus.alice(), "100965");
        for (int i = 0; i < 6; i++) {
            tAus.spawnHandCard(tAus.alice(), "100504");
        }
        tAus.spawnLibraryCard(tAus.alice(), "100504");
        tAus.spawnLibraryCard(tAus.alice(), "100504");

        CombatView cAus = tAus.startCombatAtStep(aliceAus, bobAus, CombatStep.BEFORE_RANGE, tAus.alice());
        // Non-anarch cannot play Improvised Tactics
        assertThat(tAus.usableActions(itAus, aliceAus)).isEmpty();

        aliceAus.set(Attributes.SECT, Sect.ANARCH.name());
        assertThat(tAus.usableActions(itAus, aliceAus)).hasSize(1); // Anatole has AUS (no pot/pro)

        tAus.playAction(tAus.alice(), "100965", aliceAus, itAus);
        // Limit 1 Improvised Tactics per minion per combat
        assertThat(tAus.usableActions(itSecond, aliceAus)).isEmpty();

        tAus.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        tAus.chooseStrike(tAus.alice(), StrikeKind.HAND_STRIKE);
        tAus.chooseStrike(tAus.bob(), StrikeKind.HAND_STRIKE);
        tAus.advanceCombatTo(CombatStep.PRESS);

        // Press step drew 1 card (7 -> 8) and opened mandatory discard prompt down to 7
        assertThat(tAus.alice().hand()).hasSize(8);
        assertThat(tAus.game().view().currentGameAction())
                .isPresent()
                .get()
                .satisfies(ga -> assertThat(ga.definition().id()).isEqualTo(StandardGameActions.FRAGMENT_DISCARD));
        CardView toDiscard = tAus.alice().hand().getFirst();
        tAus.game().input().receive(tAus.extFor(tAus.alice()),
                net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                        .gameId(tAus.game().id())
                        .playerId(tAus.alice().id())
                        .argumentName(Attributes.TARGET_CARD)
                        .value(toDiscard.id().toString())
                        .build());
        tAus.game().handleAllEvents();
        tAus.passCancelWindow();
        assertThat(tAus.alice().hand()).hasSize(7);
        assertThat(toDiscard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(cAus.step()).isEqualTo(CombatStep.PRESS);
        tAus.finishCombat();

        // 2. [pot]: 2R damage at long range
        CardTestHarness tPot = CardTestHarness.threePlayer();
        CardView alicePot = tPot.spawnVampire(tPot.alice(), KARL, 6);
        alicePot.set(Attributes.SECT, Sect.ANARCH.name());
        CardView bobPot = tPot.spawnVampire(tPot.bob(), BRUNHILDE, 6);
        CardView itPot = tPot.spawnHandCard(tPot.alice(), "100965");

        CombatView cPot = tPot.startCombatAtStep(alicePot, bobPot, CombatStep.BEFORE_RANGE, tPot.alice());
        tPot.playAction(tPot.alice(), "100965_2", alicePot, itPot);
        cPot.setRange(CombatRange.LONG);
        tPot.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        tPot.chooseStrikeDefinition(tPot.alice(), StrikeKind.SPECIAL, "100965:pot");
        tPot.chooseStrike(tPot.bob(), StrikeKind.NONE);
        tPot.advanceCombatTo(CombatStep.PRESS);

        assertThat(bobPot.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4); // 6 - 2R
        tPot.finishCombat();

        // 3. [pro]: once per round burn 1 blood for 1 maneuver (unavailable at 0 blood)
        CardTestHarness tPro = CardTestHarness.threePlayer();
        CardView alicePro = tPro.spawnVampire(tPro.alice(), BRUNHILDE, 1);
        alicePro.set(Attributes.SECT, Sect.ANARCH.name());
        CardView bobPro = tPro.spawnVampire(tPro.bob(), KARL, 6);
        CardView itPro = tPro.spawnHandCard(tPro.alice(), "100965");

        CombatView cPro = tPro.startCombatAtStep(alicePro, bobPro, CombatStep.BEFORE_RANGE, tPro.alice());
        tPro.playAction(tPro.alice(), "100965_3", alicePro, itPro);
        tPro.advanceCombatTo(CombatStep.DETERMINE_RANGE);

        tPro.maneuver(tPro.alice(), tPro.findCombatEffect("100965:pro").id(), "maneuver", CombatRange.LONG);
        assertThat(cPro.range()).isEqualTo(CombatRange.LONG);
        assertThat(alicePro.integerValue(Attributes.BLOOD, 0).value()).isZero();
        // No blood left and already used this round -> no available maneuver
        assertThat(cPro.availableManeuverGrants(alicePro.id())).isEmpty();
        tPro.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        tPro.chooseStrike(tPro.alice(), StrikeKind.NONE);
        tPro.chooseStrike(tPro.bob(), StrikeKind.NONE);
        tPro.finishCombat();
    }

    @Test
    void trapEntersPlayWith3CountersResetsOnCardPlayProvidesNeutralContinuePressAndBurnsAtEnd() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 8);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 8);
        CardView trap = t.spawnHandCard(t.alice(), "102012");
        CardView alley = t.spawnHandCard(t.alice(), "100504");
        CardView boxedIn = t.spawnHandCard(t.bob(), "100244");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "102012", alice, trap);
        assertThat(trap.region()).isEqualTo(Region.IN_PLAY);
        assertThat(trap.integerValue(Attributes.COUNTERS, 0).value()).isEqualTo(3);

        // Round 1: press step automatically burns 1 counter (3 -> 2) and sets pressContinues = true
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(trap.integerValue(Attributes.COUNTERS, 0).value()).isEqualTo(2);
        assertThat(combat.pressContinues()).isTrue();
        // Neutral press: LAST_PRESS_MINION is null so either player can press to end, and continue-only press cannot apply
        assertThat(combat.optionalId(Attributes.LAST_PRESS_MINION)).isEmpty();
        t.playAction(t.alice(), "100504", alice, alley);
        // Playing a card during combat resets Trap counters back to 3!
        assertThat(trap.integerValue(Attributes.COUNTERS, 0).value()).isEqualTo(3);
        // Dead-End Alley (CONTINUE only) cannot be used because Trap already made pressContinues = true [ANK 20200525-1]
        assertThat(combat.availablePressGrants(alice.id())).isEmpty();

        // Advance to Round 2 automatically (Trap's continue press holds)
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(trap.integerValue(Attributes.COUNTERS, 0).value()).isEqualTo(2);
        assertThat(combat.pressContinues()).isTrue();

        // Bob can press to END combat using Boxed In [LSJ 19981130]
        t.passCombatImpulse(t.alice());
        t.playAction(t.bob(), "100244", bob, boxedIn);
        t.pressFromEffect(t.bob(), "100244:press", "press", PressDirection.END);
        assertThat(combat.pressContinues()).isFalse();

        // Combat ends -> Trap is burned to Ash Heap
        t.finishCombat();
        assertThat(trap.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void undeadPersistencePreventsDamageDefersTorporBlocksAmaranthBurnsOnAggAndEndsOn3DryRounds() {
        // 1. Superior [FOR]: prevents 2 damage
        CardTestHarness tSup = CardTestHarness.threePlayer();
        CardView aliceSup = tSup.spawnVampire(tSup.alice(), KARL, 5);
        aliceSup.set(Attributes.STRENGTH, 3);
        CardView bobSup = tSup.spawnVampire(tSup.bob(), BRUNHILDE, 5); // FOR
        CardView upSup = tSup.spawnHandCard(tSup.bob(), "102060");

        tSup.startCombatAtStep(aliceSup, bobSup, CombatStep.CHOOSE_STRIKES, tSup.alice());
        tSup.chooseStrike(tSup.alice(), StrikeKind.HAND_STRIKE);
        tSup.chooseStrike(tSup.bob(), StrikeKind.HAND_STRIKE);
        tSup.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        tSup.passCombatImpulse(tSup.alice());
        tSup.playAction(tSup.bob(), "102060_2", bobSup, upSup);
        int pktId = tSup.damagePacketFor(bobSup).packetId();
        tSup.preventDamage(tSup.bob(), pktId, tSup.findCombatEffect("102060:sup").id(), "prevent", 2);
        tSup.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobSup.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4); // 5 - (3 - 2)
        tSup.finishCombat();

        // 2. Inferior [for]: defers torpor, blocks Amaranth & 2nd UP, grants round-only press, sends to torpor after combat
        CardTestHarness tInf = CardTestHarness.threePlayer();
        CardView aliceInf = tInf.spawnVampire(tInf.alice(), KARL, 5);
        CardView bobInf = tInf.spawnVampire(tInf.bob(), BRUNHILDE, 0);
        CardView up1 = tInf.spawnHandCard(tInf.bob(), "102060");
        CardView up2 = tInf.spawnHandCard(tInf.bob(), "102060");
        CardView amaranth = tInf.spawnHandCard(tInf.alice(), "100043");

        CombatView cInf = tInf.startCombatAtStep(aliceInf, bobInf, CombatStep.CHOOSE_STRIKES, tInf.alice());
        tInf.chooseStrike(tInf.alice(), StrikeKind.HAND_STRIKE);
        tInf.chooseStrike(tInf.bob(), StrikeKind.HAND_STRIKE);
        tInf.advanceCombatTo(CombatStep.END_OF_ROUND);
        assertThat(cInf.isGoingToTorpor(bobInf.id())).isTrue();

        // Alice passes impulse -> Bob plays Undead Persistence [for]
        tInf.passCombatImpulse(tInf.alice());
        tInf.playAction(tInf.bob(), "102060", bobInf, up1);

        // Immediately stops going to torpor -> Alice cannot play Amaranth [RTR 20010711], Bob cannot play 2nd UP [LSJ 20030214]
        assertThat(cInf.isGoingToTorpor(bobInf.id())).isFalse();
        assertThat(cInf.hasUndeadPersistence(bobInf.id())).isTrue();
        assertThat(tInf.usableActions(amaranth, aliceInf)).isEmpty();
        assertThat(tInf.usableActions(up2, bobInf)).isEmpty();

        // Resumes Round 1 -> PRESS step where Bob has the round-only optional press
        tInf.advanceCombatTo(CombatStep.PRESS);
        tInf.passCombatImpulse(tInf.alice());
        tInf.pressFromEffect(tInf.bob(), "102060:inf", "press", PressDirection.CONTINUE);

        // Round 2: Bob is still READY, press from Round 1 expired [TOM 19960521], extra normal damage does NOT send to torpor mid-combat
        tInf.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cInf.round()).isEqualTo(2);
        assertThat(bobInf.region()).isEqualTo(Region.READY);
        tInf.chooseStrike(tInf.alice(), StrikeKind.HAND_STRIKE);
        tInf.chooseStrike(tInf.bob(), StrikeKind.HAND_STRIKE);
        tInf.advanceCombatTo(CombatStep.PRESS);
        assertThat(cInf.availablePressGrants(bobInf.id())).isEmpty();
        assertThat(cInf.isGoingToTorpor(bobInf.id())).isFalse();

        // Combat ends -> Bob goes to torpor after combat
        tInf.finishCombat();
        assertThat(bobInf.region()).isEqualTo(Region.TORPOR);

        // 3. Still considered wounded: aggravated damage at 0 blood BURNS the vampire!
        CardTestHarness tBurn = CardTestHarness.threePlayer();
        CardView aliceBurn = tBurn.spawnVampire(tBurn.alice(), KARL, 5);
        CardView bobBurn = tBurn.spawnVampire(tBurn.bob(), BRUNHILDE, 0);
        CardView upBurn = tBurn.spawnHandCard(tBurn.bob(), "102060");

        CombatView cBurn = tBurn.startCombatAtStep(aliceBurn, bobBurn, CombatStep.CHOOSE_STRIKES, tBurn.alice());
        tBurn.chooseStrike(tBurn.alice(), StrikeKind.HAND_STRIKE);
        tBurn.chooseStrike(tBurn.bob(), StrikeKind.HAND_STRIKE);
        tBurn.advanceCombatTo(CombatStep.END_OF_ROUND);
        tBurn.passCombatImpulse(tBurn.alice());
        tBurn.playAction(tBurn.bob(), "102060", bobBurn, upBurn);
        tBurn.advanceCombatTo(CombatStep.PRESS);
        tBurn.passCombatImpulse(tBurn.alice());
        tBurn.pressFromEffect(tBurn.bob(), "102060:inf", "press", PressDirection.CONTINUE);
        tBurn.advanceCombatTo(CombatStep.BEFORE_STRIKES);

        // Inflict 1 aggravated damage at 0 blood while wounded under Undead Persistence -> BURNED!
        cBurn.addPendingDamagePacket(net.vekn.vtes.effects.combat.DamagePacket.builder()
                .packetId(cBurn.nextDamageSequence())
                .targetMinionId(bobBurn.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(aliceBurn.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        cBurn.set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        cBurn.setStep(CombatStep.DAMAGE_RESOLUTION);
        tBurn.finishCombat();
        assertThat(bobBurn.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Stalemate rule: 3 consecutive rounds with no cards played ends combat!
        CardTestHarness tStale = CardTestHarness.threePlayer();
        CardView aliceStale = tStale.spawnVampire(tStale.alice(), KARL, 8);
        CardView bobStale = tStale.spawnVampire(tStale.bob(), BRUNHILDE, 0);
        CardView trapStale = tStale.spawnHandCard(tStale.alice(), "102012");
        CardView upStale = tStale.spawnHandCard(tStale.bob(), "102060");

        CombatView cStale = tStale.startCombatAtStep(aliceStale, bobStale, CombatStep.BEFORE_RANGE, tStale.alice());
        tStale.playAction(tStale.alice(), "102012", aliceStale, trapStale);
        tStale.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        tStale.chooseStrike(tStale.alice(), StrikeKind.HAND_STRIKE);
        tStale.chooseStrike(tStale.bob(), StrikeKind.HAND_STRIKE);
        tStale.advanceCombatTo(CombatStep.END_OF_ROUND);
        tStale.passCombatImpulse(tStale.alice());
        tStale.playAction(tStale.bob(), "102060", bobStale, upStale);
        // Round 1 had cards played -> Trap continues to Round 2
        tStale.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cStale.round()).isEqualTo(2);

        // Rounds 2, 3, 4: no cards played; Trap burns 3 counters (3->2->1->0), stalemate ends combat after Round 4
        for (int r = 2; r <= 4; r++) {
            assertThat(cStale.round()).isEqualTo(r);
            tStale.chooseStrike(tStale.alice(), StrikeKind.HAND_STRIKE);
            tStale.chooseStrike(tStale.bob(), StrikeKind.HAND_STRIKE);
            if (r < 4) {
                tStale.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            } else {
                tStale.advanceCombatTo(CombatStep.END_OF_COMBAT);
            }
        }
        assertThat(cStale.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        tStale.finishCombat();
        assertThat(bobStale.region()).isEqualTo(Region.TORPOR);
    }
}
