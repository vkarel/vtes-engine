package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.imbued.ImbuedPowerHelpers;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 1 Imbued Power cards and shared Imbued Power/Conviction rules:
 * {@code 100551} (Discern), {@code 100953} (Illuminate), {@code 100991} (Inspire),
 * {@code 101492} (Project), {@code 101592} (Rejuvenate), {@code 101611} (Respire),
 * and {@code 102120} (Vigilance).
 */
class ImbuedPowersWave1Test {

    private static final String IMB_INEZ = "200632";      // Inez (cap 3, inn — 1 virtue)
    private static final String IMB_JENNIE = "200689";    // Jennie (cap 5, inn jud viz — 3 virtues)
    private static final String IMB_JACK = "200656";      // Jack (cap 4, def jud — 2 virtues)
    private static final String IMB_MAMAN = "200907";     // Maman Boumba (cap 4, inn mar — 2 virtues)
    private static final String IMB_LEAF = "200825";      // Leaf (cap 4, inn red viz — 3 virtues)
    private static final String VAMP_CAP_4 = "201047";    // Nepata (cap 4, vanilla)
    private static final String VAMP_CAP_8 = "200848";    // Lodin (cap 8)
    private static final String CARD_CONV_REACT = "101557";   // React with Conviction
    private static final String CARD_CONV_SECOND = "101705";  // Second Sight
    private static final String CARD_UNMASKING = "102079";    // The Unmasking
    private static final String CARD_GAROU = "101598";        // Renegade Garou (Werewolf ally, 5 pool)
    private static final String CARD_GHOUL = "102293";        // Bone Shambler (Monster ally, 2 pool)

    @Test
    void powerPlayRulesMinionPhaseUnlockAtEndNoDuplicatesVirtueCapAndMaxFiveConvictions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 3);      // 1 virtue (inn)
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 5);  // 3 virtues (inn jud viz)
        CardView inspire1 = t.spawnHandCard(t.alice(), "100991");
        CardView inspire2 = t.spawnHandCard(t.alice(), "100991");
        CardView illuminate = t.spawnHandCard(t.alice(), "100953");
        CardView discern = t.spawnHandCard(t.alice(), "100551");
        CardView convCard = t.spawnHandCard(t.alice(), CARD_CONV_REACT);

        // Rule 1: Power cards are NOT playable in Influence phase; playable in Minion phase
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        assertThat(t.usableActions(inspire1, inez)).isEmpty();

        // Rule 5: Max 5 convictions enforced on both addConviction and convictionAttachAction
        StandardGameActions.addConviction(inez, 7);
        assertThat(StandardGameActions.convictionCount(inez)).isEqualTo(5);
        assertThat(t.usableActions(convCard, inez)).isEmpty();
        StandardGameActions.payConviction(inez, 1);
        assertThat(StandardGameActions.convictionCount(inez)).isEqualTo(4);
        assertThat(t.usableActions(convCard, inez)).isNotEmpty();

        // Rule 1 & 2: Minion phase +1 stealth undirected action; imbued unlocks at end of successful action
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100991", inez, inspire1);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        assertThat(inez.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(inspire1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(inspire1.attachedToId()).contains(inez.id());
        assertThat(inez.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Rule 4: Inez has 1 virtue and 1 Power -> cannot attach a 2nd Power (even a different one)
        assertThat(t.usableActions(illuminate, inez)).isEmpty();

        // Rule 3: Jennie has 3 virtues -> can attach Inspire #2, then CANNOT attach a duplicate Inspire,
        // CAN attach a different Power (Discern)
        t.playAction(t.alice(), "100991", jennie, inspire2);
        t.resolveCurrentActionUnblocked();
        assertThat(jennie.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        CardView inspire3 = t.spawnHandCard(t.alice(), "100991");
        assertThat(t.usableActions(inspire3, jennie)).isEmpty();
        assertThat(t.usableActions(discern, jennie)).isNotEmpty();
    }

    @Test
    void discernGivesPlusOneInterceptVsMonsterAndDoesNotCountAsReactionCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 5);
        CardView discern = t.attachInPlayCard(t.alice(), jennie, "100551");
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        CardView bobImbued = t.spawnAlly(t.bob(), IMB_INEZ, 3);
        // Even if Jennie cannot play reaction CARDS, Discern [REACTION] power ability still works [LSJ 20070403]
        jennie.set(Attributes.CANNOT_PLAY_REACTION_CARDS, true);

        t.enterMinionPhase(t.bob());
        ActionView monsterBleed = t.declareBleed(t.bob(), bobVamp);
        monsterBleed.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), jennie);
        assertThat(t.usableActionIds(jennie)).contains("100551:intercept");
        t.playAction(t.alice(), "100551:intercept", jennie, discern);
        assertThat(monsterBleed.intercept()).isEqualTo(1);
        // Once per action
        monsterBleed.set(Attributes.STEALTH, 2);
        assertThat(t.usableActionIds(jennie)).doesNotContain("100551:intercept");
        t.ceaseBlock(t.alice());
        t.resolveCurrentActionUnblocked();

        // Not usable when an imbued (non-monster) is acting
        jennie.set(Attributes.LOCKED, false);
        ActionView mortalBleed = t.declareBleed(t.bob(), bobImbued);
        mortalBleed.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), jennie);
        assertThat(t.usableActionIds(jennie)).doesNotContain("100551:intercept");
    }

    @Test
    void illuminateGrantsNonCumulativeInterceptAllowsMonsterRushAndBurnsOnUnlockOrLeaveReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 3);
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 5);
        CardView illum1 = t.attachInPlayCard(t.alice(), inez, "100953");
        illum1.registerTriggers();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        t.game().reconcile();

        // All imbued get +1 intercept vs monsters
        t.enterMinionPhase(t.bob());
        ActionView vampBleed = t.declareBleed(t.bob(), bobVamp);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), vampBleed, bobVamp, jennie)).isEqualTo(1);
        // Non-cumulative with a second Illuminate in play
        CardView illum2 = t.attachInPlayCard(t.alice(), jennie, "100953");
        illum2.registerTriggers();
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), vampBleed, bobVamp, jennie)).isEqualTo(1);
        // Non-cumulative with The Unmasking
        CardView unmasking = t.spawnInPlayCard(t.bob(), CARD_UNMASKING);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), vampBleed, bobVamp, jennie)).isEqualTo(1);
        unmasking.moveTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Any ready monster can enter combat with illuminated imbued as a (D) action
        bobVamp.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "100953:enter_combat", bobVamp, illum1,
                Arg.of(Attributes.TARGET_MINION, inez));
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.resolveHandStrikeCombat();
        t.passAllActionImpulse();

        // Leaving ready region burns Illuminate immediately
        inez.moveTo(Region.INCAPACITATED);
        t.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(illum1.region()).isEqualTo(Region.ASH_HEAP);

        // Remaining Illuminate on Jennie burns during controller's next unlock phase
        assertThat(illum2.region()).isEqualTo(Region.IN_PLAY);
        t.enterDiscardPhase(t.alice());
        t.enterUnlockPhase(t.alice());
        assertThat(illum2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void inspireAddsCounterToUncontrolledImbuedOrMovesPaidConvictionCardToInPlayImbued() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 5);
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 3);
        CardView uncJack = t.spawnUncontrolled(t.alice(), IMB_JACK, 1);
        CardView inspire = t.attachInPlayCard(t.alice(), jennie, "100991");
        CardView conv1 = t.attachInPlayCard(t.alice(), jennie, CARD_CONV_REACT);
        StandardGameActions.addConviction(jennie, 1);

        // Mode 1: add 1 counter to uncontrolled imbued (+1 stealth undirected)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100991:uncontrolled", jennie, inspire,
                Arg.of(Attributes.TARGET_MINION, uncJack));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(uncJack.blood()).isEqualTo(2);
        assertThat(StandardGameActions.convictionCount(jennie)).isEqualTo(1);

        // Mode 2: move the paid Conviction card from ash heap to another imbued in play
        jennie.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100991:move_conviction", jennie, inspire,
                Arg.of(Attributes.TARGET_MINION, inez));
        t.resolveCurrentActionUnblocked();
        assertThat(conv1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(conv1.attachedToId()).contains(inez.id());
        assertThat(StandardGameActions.convictionCount(inez)).isEqualTo(1);
        assertThat(StandardGameActions.convictionCount(jennie)).isZero();
    }

    @Test
    void projectForbidsSmallVampiresAndSmallMonsterAlliesFromBlockingAsActionIsAnnounced() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView maman = t.spawnAlly(t.alice(), IMB_MAMAN, 4);
        CardView project = t.attachInPlayCard(t.alice(), maman, "101492");
        StandardGameActions.addConviction(maman, 1);
        CardView smallVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);     // cap 4 < 7 -> forbidden
        CardView bigVamp = t.spawnVampire(t.bob(), VAMP_CAP_8, 8);       // cap 8 >= 7 -> allowed
        CardView smallMonster = t.spawnAlly(t.bob(), CARD_GHOUL, 2);     // 2 pool < 4 -> forbidden
        CardView bigMonster = t.spawnAlly(t.bob(), CARD_GAROU, 4);       // 5 pool >= 4 -> allowed

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), maman);
        assertThat(bleed.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t.playAction(t.alice(), "101492:modifier", maman, project);
        assertThat(StandardGameActions.convictionCount(maman)).isZero();

        assertThat(ActionModifier.isBlockingForbidden(t.game(), bleed, maman, smallVamp)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), bleed, maman, smallMonster)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), bleed, maman, bigVamp)).isFalse();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), bleed, maman, bigMonster)).isFalse();
    }

    @Test
    void rejuvenateHealsOnUnlockAndHealsVampireOrOtherAllyViaAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jack = t.spawnAlly(t.alice(), IMB_JACK, 2); // starting life 4, currently 2
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 2); // starting life 3, currently 2
        CardView vamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 2);
        CardView rejuv = t.attachInPlayCard(t.alice(), jack, "101592");
        StandardGameActions.addConviction(jack, 2);

        // Unlock phase passive: Jack gains 1 life (2 -> 3)
        t.enterDiscardPhase(t.alice());
        t.enterUnlockPhase(t.alice());
        assertThat(jack.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Action mode: add 1 life to other ally/imbued (Inez 2 -> 3), then 1 blood to vampire (2 -> 3)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101592:heal", jack, rejuv, Arg.of(Attributes.TARGET_MINION, inez));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(inez.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        jack.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101592:heal", jack, rejuv, Arg.of(Attributes.TARGET_MINION, vamp));
        t.resolveCurrentActionUnblocked();
        assertThat(vamp.blood()).isEqualTo(3);
    }

    @Test
    void respireDamagesSmallVampireWithOptionalConvictionGainAndAlsoHeals() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView leaf = t.spawnAlly(t.alice(), IMB_LEAF, 4);
        CardView respire = t.attachInPlayCard(t.alice(), leaf, "101611");
        CardView ashConv = t.spawnAshHeapCard(t.alice(), CARD_CONV_SECOND);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        CardView bobBig = t.spawnVampire(t.bob(), VAMP_CAP_8, 8);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101611:damage", leaf, respire, Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSmall.blood()).isEqualTo(3);
        // Optional follow-up prompt opened to move 1 conviction from ash heap to Leaf
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id())
                .isEqualTo(ImbuedPowerHelpers.RESPIRE_GAIN_CONVICTION);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashConv.id().toString());
        assertThat(ashConv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ashConv.attachedToId()).contains(leaf.id());

        // Heal mode uses the newly gained conviction to add 1 blood to bobBig
        leaf.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101611:heal", leaf, respire, Arg.of(Attributes.TARGET_MINION, bobBig));
        t.resolveCurrentActionUnblocked();
        assertThat(bobBig.blood()).isEqualTo(9);
        assertThat(ashConv.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void vigilanceUnlocksPostActionOnSuccessAndUnlocksLockedImbuedAsReaction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jack = t.spawnAlly(t.alice(), IMB_JACK, 4);
        CardView vigilance = t.attachInPlayCard(t.alice(), jack, "102120");
        StandardGameActions.addConviction(jack, 1);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);

        // 1. Post-action modifier after a successful bleed unlocks Jack at 0 conviction cost
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), jack);
        t.passActionImpulse(t.alice());
        t.declineBlocks(t.bob());
        t.passActionImpulse(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(jack.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), "102120:post_action_unlock", jack, vigilance);
        assertThat(jack.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(StandardGameActions.convictionCount(jack)).isEqualTo(1);
        t.passAllActionImpulse();

        // 2. Reaction mode: locked Jack pays 1 conviction during Bob's action to unlock
        jack.set(Attributes.LOCKED, true);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "102120:wake_unlock", jack, vigilance);
        assertThat(jack.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(StandardGameActions.convictionCount(jack)).isZero();
    }
}
