package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;

/**
 * Integration tests for standard Action cards (bleeds, uncontrolled-blood actions,
 * Deflection interaction, JSON serialization, and in-play action attachments).
 */
class StandardCardsActionsTest {

    private static ActionView startPreyBleedCard(
            CardTestHarness t, CardView actor, String actionId, CardView card) {
        t.playAction(t.alice(), actionId, actor, card);
        ActionView action = t.currentAction();
        assertThat(action.targetPlayerId()).contains(t.bob().id());
        return action;
    }

    private static void enterBlocksDeclinedBobImpulse(CardTestHarness t) {
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());
    }

    private static void blockWithBobAndFinishNoDamage(CardTestHarness t, CardView blocker) {
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), blocker)
                .passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passActionImpulse(t.bob())
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.DODGE)
                .chooseStrike(t.bob(), StrikeKind.DODGE)
                .finishCombat();
    }

    @Test
    void shouldResolveBleedCardsWithLiveBonusesAndConditionalRewards() {
        CardTestHarness t = CardTestHarness.threePlayer();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView madison = t.spawnVampire(t.alice(), "201557", 6); // cap 6, DOM FOR PRE
        CardView alan = t.spawnVampire(t.alice(), "200040", 6); // cap 6, pre dom AUS
        CardView accorri = t.spawnVampire(t.alice(), "200010", 6); // cap 6, DOM nec
        CardView aaron = t.spawnVampire(t.alice(), "200003", 2); // cap 2

        CardView compHacking = t.spawnHandCard(t.alice(), "100390");
        CardView intimidationInf = t.spawnHandCard(t.alice(), "100999");
        CardView intimidationSup = t.spawnHandCard(t.alice(), "100999");
        CardView socialInf = t.spawnHandCard(t.alice(), "101819");
        CardView socialSup = t.spawnHandCard(t.alice(), "101819");
        CardView legalInf = t.spawnHandCard(t.alice(), "101089");
        CardView legalSup = t.spawnHandCard(t.alice(), "101089");
        CardView forgeryCard = t.spawnHandCard(t.alice(), "100768");
        CardView governInf = t.spawnHandCard(t.alice(), "100845");
        CardView enchantInf = t.spawnHandCard(t.alice(), "100640");
        CardView scoutingInf = t.spawnHandCard(t.alice(), "101698");
        CardView publicInf = t.spawnHandCard(t.alice(), "101513");
        CardView mediaInf = t.spawnHandCard(t.alice(), "101193");
        t.alice().set(Attributes.HAND_SIZE, 20);

        assertThat(defs.byId("100768").isAssignable(t.game(), aaron)).isFalse();
        assertThat(defs.byId("100768").isAssignable(t.game(), accorri)).isTrue();

        // 1. Computer Hacking (+1 bleed -> 2)
        ActionView a1 = startPreyBleedCard(t, aaron, "100390", compHacking);
        assertThat(a1.actionKind()).isEqualTo(ActionKind.BLEED);
        assertThat(a1.isDirected()).isTrue();
        assertThat(a1.bleedAmount()).isEqualTo(2);
        assertThat(aaron.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(18);
        assertThat(compHacking.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Intimidation [pre] (+1 -> 2) and [PRE] (+2 -> 3)
        assertThat(startPreyBleedCard(t, alan, "100999", intimidationInf).bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(16);

        assertThat(startPreyBleedCard(t, madison, "100999_2", intimidationSup).bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(13);

        // 3. Social Charm [pre] and [PRE] (+1 pool to Alice)
        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "101819", socialInf).bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(11);
        assertThat(t.alice().pool()).isEqualTo(20);

        madison.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, madison, "101819_2", socialSup).bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(9);
        assertThat(t.alice().pool()).isEqualTo(21);

        // 4. Legal Manipulations [pre] (1 blood on success, +2 -> 3) & [PRE] (+2 -> 3, +1 pool)
        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "101089", legalInf).bleedAmount()).isEqualTo(3);
        assertThat(alan.blood()).isEqualTo(6);
        t.resolveCurrentActionUnblocked();
        assertThat(alan.blood()).isEqualTo(5);
        assertThat(t.bob().pool()).isEqualTo(6);
        assertThat(t.alice().pool()).isEqualTo(21);

        madison.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, madison, "101089_2", legalSup).bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(madison.blood()).isEqualTo(5);
        assertThat(t.bob().pool()).isEqualTo(3);
        assertThat(t.alice().pool()).isEqualTo(22);

        // 5. Forgery (bleed 1, actor gains 1 blood on success)
        accorri.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, accorri, "100768", forgeryCard).bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(2);
        assertThat(accorri.blood()).isEqualTo(7);

        // Reset Bob pool for Govern, Enchant Kindred, Scouting Mission, Public Trust, Media Influence
        t.bob().set(Attributes.POOL, 20);
        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "100845", governInf).bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(17);
        assertThat(alan.blood()).isEqualTo(4);

        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "100640", enchantInf).bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(15);

        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "101698", scoutingInf).bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(13);

        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "101513", publicInf).bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(10);
        assertThat(alan.blood()).isEqualTo(3);

        alan.set(Attributes.LOCKED, false);
        assertThat(startPreyBleedCard(t, alan, "101193", mediaInf).bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(7);
        assertThat(alan.blood()).isEqualTo(2);
    }

    @Test
    void shouldSuppressZeroBleedRewardsAndSkipBloodCostWhenBlocked() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView madison = t.spawnVampire(t.alice(), "201557", 6);
        CardView apache = t.spawnVampire(t.alice(), "200122", 5);
        CardView abaddon = t.spawnVampire(t.bob(), "201663", 8);
        CardView aliceUnc = t.spawnUncontrolled(t.alice(), "200003", 0);

        CardView socialSup = t.spawnHandCard(t.alice(), "101819");
        CardView kindredInf = t.spawnHandCard(t.alice(), "101055");
        CardView forgeryCard = t.spawnHandCard(t.alice(), "100768");
        CardView publicSup = t.spawnHandCard(t.alice(), "101513");
        CardView legalSup = t.spawnHandCard(t.alice(), "101089");
        CardView governInf = t.spawnHandCard(t.alice(), "100845");
        CardView mediaInf = t.spawnHandCard(t.alice(), "101193");

        CardView counter1 = t.spawnHandCard(t.bob(), "101948");
        CardView counter2 = t.spawnHandCard(t.bob(), "101948");
        CardView counter3 = t.spawnHandCard(t.bob(), "101948");
        CardView counter4 = t.spawnHandCard(t.bob(), "101948");
        CardView bannerCard = t.spawnHandCard(t.bob(), "100132");

        // 1. Social Charm [PRE] reduced to 0 -> no 1 pool gained
        ActionView a1 = startPreyBleedCard(t, madison, "101819_2", socialSup);
        enterBlocksDeclinedBobImpulse(t);
        t.playAction(t.bob(), "101948_2", abaddon, counter1);
        assertThat(a1.bleedAmount()).isZero();
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(20);
        assertThat(t.alice().pool()).isEqualTo(20);

        // 2. Kindred Spirits [dem] reduced to 0 -> no 1 pool gained
        t.playAction(t.alice(), "101055", apache, kindredInf, Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        ActionView a2 = t.currentAction();
        enterBlocksDeclinedBobImpulse(t);
        t.playAction(t.bob(), "101948_2", abaddon, counter2);
        assertThat(a2.bleedAmount()).isZero();
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(20);
        assertThat(t.alice().pool()).isEqualTo(20);

        // 3. Forgery reduced to 0 -> no 1 blood gained
        madison.set(Attributes.LOCKED, false);
        ActionView a3 = startPreyBleedCard(t, madison, "100768", forgeryCard);
        enterBlocksDeclinedBobImpulse(t);
        t.playAction(t.bob(), "101948_2", abaddon, counter3);
        assertThat(a3.bleedAmount()).isZero();
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(20);
        assertThat(madison.blood()).isEqualTo(6);

        // 4. Public Trust [PRE] reduced to 0 -> 1 blood cost paid, 0 uncontrolled blood added
        madison.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101513_2", madison, publicSup, Arg.of(Attributes.TARGET_CARD, aliceUnc));
        enterBlocksDeclinedBobImpulse(t);
        t.playAction(t.bob(), "101948_2", abaddon, counter4)
                .playAction(t.bob(), "100132", abaddon, bannerCard);
        assertThat(t.currentAction().bleedAmount()).isZero();
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(20);
        assertThat(madison.blood()).isEqualTo(5);
        assertThat(aliceUnc.blood()).isZero();

        // 5. Blocked blood-cost actions pay ZERO blood and still go to ASH_HEAP
        for (var pair : List.of(
                new Object[] { "101089_2", legalSup },
                new Object[] { "100845", governInf },
                new Object[] { "101193", mediaInf })) {
            madison.set(Attributes.LOCKED, false);
            abaddon.set(Attributes.LOCKED, false);
            CardView card = (CardView) pair[1];
            startPreyBleedCard(t, madison, (String) pair[0], card);
            blockWithBobAndFinishNoDamage(t, abaddon);
            assertThat(madison.blood()).isEqualTo(5);
            assertThat(card.region()).isEqualTo(Region.ASH_HEAP);
        }
    }

    @Test
    void shouldAllowKindredSpiritsCrossTableBleedWhileStandardBleedTargetsPreyOnly() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView apache = t.spawnVampire(t.alice(), "200122", 5);
        CardView kindredInf = t.spawnHandCard(t.alice(), "101055");
        CardView kindredSup = t.spawnHandCard(t.alice(), "101055");
        CardView hackingCard = t.spawnHandCard(t.alice(), "100390");

        // Computer Hacking skips GATHERING_ARGUMENTS, enters CANCEL_WINDOW directly, and targets prey (Bob)
        t.chooseAction(t.alice(), "100390", apache, hackingCard);
        GameActionView hackingGa = t.game().view().currentGameAction().orElseThrow();
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(hackingGa.argumentPromptSpec()).isEmpty();
        t.passCancelWindow();
        ActionView hackingAct = t.currentAction();
        assertThat(hackingAct.targetPlayerId()).contains(t.bob().id());
        assertThat(hackingAct.blockingOrder()).containsExactly(t.bob().id());
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(18);
        apache.set(Attributes.LOCKED, false);

        // Kindred Spirits [dem] exposes EntityChoiceSpec for all opponents, rejects self, accepts Carol
        t.chooseAction(t.alice(), "101055", apache, kindredInf);
        GameActionView kindredGa = t.game().view().currentGameAction().orElseThrow();
        var spec = (ArgumentPromptSpec.EntityChoiceSpec) kindredGa.argumentPromptSpec().orElseThrow();
        assertThat(spec.entityTypes()).containsExactly(EntityType.PLAYER);
        assertThat(spec.candidateIds()).containsExactlyInAnyOrder(t.bob().id(), t.carol().id());

        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_PLAYER, t.alice()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(t.game().view().currentAction()).isEmpty();

        t.provideArg(t.alice(), Attributes.TARGET_PLAYER, t.carol()).passCancelWindow();
        ActionView a1 = t.currentAction();
        assertThat(a1.targetPlayerId()).contains(t.carol().id());
        assertThat(a1.blockingOrder()).containsExactly(t.carol().id());
        assertThat(a1.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.carol().pool()).isEqualTo(19);
        assertThat(t.alice().pool()).isEqualTo(21);

        // Kindred Spirits [DEM] (+1 bleed -> 2) bleeding Carol + gaining 1 pool
        apache.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101055_2", apache, kindredSup, Arg.of(Attributes.TARGET_PLAYER, t.carol()));
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.carol().pool()).isEqualTo(17);
        assertThat(t.alice().pool()).isEqualTo(22);
    }

    @Test
    void shouldResolveUncontrolledBloodActionsWithCapacityClanAndBlockingRules() {
        CardTestHarness t = CardTestHarness.threePlayer();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView madison = t.spawnVampire(t.alice(), "201557", 6); // cap 6 DOM PRE
        CardView alan = t.spawnVampire(t.alice(), "200040", 6); // cap 6 DOM pre
        CardView badger = t.spawnVampire(t.alice(), "200159", 6); // cap 6 Gangrel
        CardView bobBlocker = t.spawnVampire(t.bob(), "201663", 8);

        CardView olderUnc = t.spawnUncontrolled(t.alice(), "201629", 0); // cap 7
        CardView equalUnc = t.spawnUncontrolled(t.alice(), "200010", 0); // cap 6
        CardView bobYoungerUnc = t.spawnUncontrolled(t.bob(), "200018", 0); // cap 1 owned by Bob

        assertThat(defs.byId("100845_2").isUsable(t.game(), madison)).isFalse();
        assertThat(defs.byId("100640_2").isUsable(t.game(), madison)).isFalse();
        assertThat(defs.byId("101698_2").isUsable(t.game(), alan)).isFalse();
        assertThat(defs.byId("101972").isUsable(t.game(), badger)).isFalse();

        CardView youngNonGangrel = t.spawnUncontrolled(t.alice(), "200003", 0); // cap 2
        assertThat(defs.byId("100845_2").isUsable(t.game(), madison)).isTrue();
        assertThat(defs.byId("100640_2").isUsable(t.game(), madison)).isTrue();
        assertThat(defs.byId("101698_2").isUsable(t.game(), alan)).isTrue();
        assertThat(defs.byId("101972").isUsable(t.game(), badger)).isFalse();

        CardView youngGangrel = t.spawnUncontrolled(t.alice(), "200077", 0); // Anastasia Grey, cap 3
        assertThat(defs.byId("101972").isUsable(t.game(), badger)).isTrue();

        CardView governSup = t.spawnHandCard(t.alice(), "100845");
        CardView governBlocked = t.spawnHandCard(t.alice(), "100845");
        CardView enchantSup = t.spawnHandCard(t.alice(), "100640");
        CardView scoutingSup = t.spawnHandCard(t.alice(), "101698");
        CardView thingCard = t.spawnHandCard(t.alice(), "101972");

        // Govern [DOM] validator rejects equalUnc, olderUnc, ready alan, bobYoungerUnc; accepts youngNonGangrel
        t.chooseAction(t.alice(), "100845_2", madison, governSup);
        for (UUID invalidTarget : List.of(equalUnc.id(), olderUnc.id(), alan.id(), bobYoungerUnc.id())) {
            assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_CARD, invalidTarget))
                    .isInstanceOf(EngineInvalidArgumentException.class);
            assertThat(t.game().view().currentAction()).isEmpty();
        }
        t.provideArg(t.alice(), Attributes.TARGET_CARD, youngNonGangrel).passCancelWindow();

        ActionView govAct = t.currentAction();
        assertThat(govAct.isDirected()).isFalse();
        assertThat(govAct.stealth()).isEqualTo(1);
        assertThat(govAct.blockingOrder()).containsExactly(t.bob().id(), t.carol().id());
        t.resolveCurrentActionUnblocked();

        assertThat(madison.blood()).isEqualTo(5);
        assertThat(youngNonGangrel.blood()).isEqualTo(3);

        // Govern [DOM] blocked via Enhanced Senses: 0 blood paid, 0 blood added
        CardView enhancedSenses = t.spawnHandCard(t.bob(), "100644");
        madison.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100845_2", madison, governBlocked, Arg.of(Attributes.TARGET_CARD, youngNonGangrel))
                .passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .playAction(t.bob(), "100644", bobBlocker, enhancedSenses)
                .passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passActionImpulse(t.bob())
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.DODGE)
                .chooseStrike(t.bob(), StrikeKind.DODGE)
                .finishCombat();
        assertThat(madison.blood()).isEqualTo(5);
        assertThat(youngNonGangrel.blood()).isEqualTo(3);
        assertThat(governBlocked.region()).isEqualTo(Region.ASH_HEAP);

        // Enchant Kindred [PRE] (+2 blood) & Scouting Mission [DOM] (+2 blood)
        madison.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100640_2", madison, enchantSup, Arg.of(Attributes.TARGET_CARD, youngNonGangrel));
        assertThat(t.currentAction().isDirected()).isFalse();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(youngNonGangrel.blood()).isEqualTo(5);

        t.playAction(t.alice(), "101698_2", alan, scoutingSup, Arg.of(Attributes.TARGET_CARD, youngNonGangrel));
        assertThat(t.currentAction().isDirected()).isFalse();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(youngNonGangrel.blood()).isEqualTo(7);

        // Thing (101972): rejects non-Gangrel uncontrolled, accepts youngGangrel (+2 blood)
        t.chooseAction(t.alice(), "101972", badger, thingCard);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_CARD, youngNonGangrel))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(t.game().view().currentAction()).isEmpty();

        t.provideArg(t.alice(), Attributes.TARGET_CARD, youngGangrel).passCancelWindow();
        assertThat(t.currentAction().isDirected()).isFalse();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(youngGangrel.blood()).isEqualTo(2);
    }

    @Test
    void shouldGatherPublicTrustTargetCardWithDeflectionAndResolveMediaInfluenceSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        GameActionDefinitions defs = t.env().gameActionDefinitions();
        CardView madison = t.spawnVampire(t.alice(), "201557", 6);
        CardView allyUnlocked = t.spawnVampire(t.alice(), "200010", 4);
        CardView allyLocked = t.spawnVampire(t.alice(), "200003", 2);
        allyLocked.set(Attributes.LOCKED, true);
        CardView allyTorpor = t.spawnTorporVampire(t.alice(), "200009", 1);
        CardView bobUnlocked = t.spawnVampire(t.bob(), "201663", 8);
        CardView olderUnc = t.spawnUncontrolled(t.alice(), "201629", 0); // cap 7 > madison cap 6

        CardView publicSup = t.spawnHandCard(t.alice(), "101513");
        CardView mediaSup = t.spawnHandCard(t.alice(), "101193");
        CardView deflectSup = t.spawnHandCard(t.bob(), "100518");

        // Public Trust [PRE]: allows older uncontrolled vampire, redirects via Deflection preserving TARGET_CARD
        assertThat(defs.byId("101513_2").isUsable(t.game(), madison)).isTrue();
        t.playAction(t.alice(), "101513_2", madison, publicSup, Arg.of(Attributes.TARGET_CARD, olderUnc));
        enterBlocksDeclinedBobImpulse(t);
        t.playAction(t.bob(), "100518_2", bobUnlocked, deflectSup, Arg.of(Attributes.TARGET_PLAYER, t.carol()));

        ActionView redirected = t.currentAction();
        assertThat(redirected.targetPlayerId()).contains(t.carol().id());
        assertThat(redirected.targetCardId()).contains(olderUnc.id());
        t.resolveCurrentActionUnblocked();
        assertThat(t.carol().pool()).isEqualTo(17);
        assertThat(madison.blood()).isEqualTo(5);
        assertThat(olderUnc.blood()).isEqualTo(1);

        // Media Influence [PRE]: undirected, stealth 0, pays 1 blood, +1 blood to other unlocked ready friendly vamps
        madison.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101193_2", madison, mediaSup);
        assertThat(t.currentAction().isDirected()).isFalse();
        assertThat(t.currentAction().stealth()).isZero();
        t.resolveCurrentActionUnblocked();

        assertThat(madison.blood()).isEqualTo(4);
        assertThat(allyUnlocked.blood()).isEqualTo(5);
        assertThat(allyLocked.blood()).isEqualTo(2);
        assertThat(allyTorpor.blood()).isEqualTo(1);
        assertThat(olderUnc.blood()).isEqualTo(1);
        assertThat(bobUnlocked.blood()).isEqualTo(7);
    }

    @Test
    void shouldPreserveBaseBleedAcrossJsonSerializationAndReconcile() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alan = t.spawnVampire(t.alice(), "200040", 6);
        CardView governInf = t.spawnHandCard(t.alice(), "100845");

        assertThat(startPreyBleedCard(t, alan, "100845", governInf).bleedAmount()).isEqualTo(3);

        Game restored = new Game.Builder().environment(t.env()).fromJson(t.game().toJson()).build();
        restored.reconcile();
        assertThat(restored.view().currentAction().orElseThrow().bleedAmount()).isEqualTo(3);

        restored.input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(restored.id()).playerId(t.alice().id()).build());
        restored.handleAllEvents();
        restored.input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(restored.id()).playerId(t.bob().id()).build());
        restored.handleAllEvents();
        while (restored.view().currentAction().isPresent()) {
            UUID imp = restored.view().currentAction().flatMap(ActionView::impulsePlayerId).orElseThrow();
            restored.input().receive(t.extFor(imp), PassActionImpulse.builder()
                    .gameId(restored.id()).playerId(imp).build());
            restored.handleAllEvents();
        }

        assertThat(restored.getView(t.bob().id(), PlayerView.class).pool()).isEqualTo(17);
        assertThat(restored.getView(alan.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void shouldResolveHeartOfTheCityInferiorAndSuperiorInPlayWithBleedBonusAndSingleCopyLimit() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView delilahInf = t.spawnVampire(t.alice(), "200330", 3); // pre (cap 2)
        CardView madisonSup = t.spawnVampire(t.alice(), "201557", 6); // PRE (cap 6)
        CardView hotc1 = t.spawnHandCard(t.alice(), "100904");
        CardView hotc2 = t.spawnHandCard(t.alice(), "100904");
        CardView hotc3 = t.spawnHandCard(t.alice(), "100904");

        assertThat(delilahInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        assertThat(madisonSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 1. Inferior [pre]: +1 base stealth, undirected, costs 2 blood, attaches in play -> +1 bleed
        t.playAction(t.alice(), "100904", delilahInf, hotc1);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        t.passAllActionImpulse();

        assertThat(hotc1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hotc1.attachedToId()).contains(delilahInf.id());
        assertThat(hotc1.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(delilahInf.blood()).isEqualTo(1);
        assertThat(delilahInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // Same vampire cannot play a second Heart of the City
        delilahInf.set(Attributes.LOCKED, false);
        delilahInf.set(Attributes.BLOOD, 3);
        t.alice().reconcile();
        assertThat(delilahInf.usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("100904", "100904_2");

        // 2. Superior [PRE]: costs 2 blood, attaches in play -> +2 bleed
        t.playAction(t.alice(), "100904_2", madisonSup, hotc2).passAllActionImpulse();
        assertThat(hotc2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hotc2.attachedToId()).contains(madisonSup.id());
        assertThat(hotc2.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(madisonSup.blood()).isEqualTo(4);
        assertThat(madisonSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
        assertThat(hotc3.region()).isEqualTo(Region.HAND);
    }

    @Test
    void shouldResolvePulseOfTheCanailleSuperiorInPlayWithPlusTwoBleedAndSingleCopyLimit() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView astridInf = t.spawnVampire(t.alice(), "200148", 5); // aus (cap 7)
        CardView alephSup = t.spawnVampire(t.alice(), "200045", 4); // AUS (cap 4)
        CardView pulseInf = t.spawnHandCard(t.alice(), "101517");
        CardView pulseSup = t.spawnHandCard(t.alice(), "101517");

        assertThat(astridInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        assertThat(alephSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 1. Inferior [aus]: +1 base stealth, undirected, costs 3 blood, does NOT attach in play
        t.playAction(t.alice(), "101517", astridInf, pulseInf);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        t.passAllActionImpulse();

        assertThat(pulseInf.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(astridInf.blood()).isEqualTo(2);
        assertThat(astridInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 2. Superior [AUS]: +1 base stealth, undirected, costs 3 blood, attaches in play -> +2 bleed
        t.playAction(t.alice(), "101517_2", alephSup, pulseSup);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        t.passAllActionImpulse();

        assertThat(pulseSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(pulseSup.attachedToId()).contains(alephSup.id());
        assertThat(pulseSup.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(alephSup.blood()).isEqualTo(1);
        assertThat(alephSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        // Same vampire cannot play a second Pulse of the Canaille
        alephSup.set(Attributes.LOCKED, false);
        alephSup.set(Attributes.BLOOD, 4);
        t.alice().reconcile();
        assertThat(alephSup.usableGameActions().stream().map(def -> def.id()))
                .doesNotContain("101517_2");
    }
}
