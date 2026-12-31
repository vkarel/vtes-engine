package net.vekn.vtes.cards;

import net.vekn.vtes.cards.library.imbued.ImbuedPowersWave2;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 2 Imbued Power cards (final 7 Powers) plus global verification that
 * all 14 Imbued Power cards in {@link StandardCards} are implemented:
 * {@code 100007} (Abjure), {@code 100322} (Champion), {@code 100575} (Donate),
 * {@code 100764} (Foresee), {@code 100919} (Hide), {@code 101752} (Shame),
 * and {@code 101908} (Surge).
 */
class ImbuedPowersWave2Test {

    private static final String IMB_LEAF = "200825";      // Leaf (cap 4, inn red viz)
    private static final String IMB_JACK = "200656";      // Jack (cap 4, def jud)
    private static final String IMB_MAMAN = "200907";     // Maman Boumba (cap 4, inn mar)
    private static final String IMB_JENNIE = "200689";    // Jennie (cap 5, inn jud viz)
    private static final String IMB_LUPE = "200886";      // Lupe (cap 4, def ven)
    private static final String IMB_INEZ = "200632";      // Inez (cap 3, inn)
    private static final String VAMP_CAP_4 = "201047";    // Nepata (cap 4, str 1)
    private static final String VAMP_CAP_8 = "200848";    // Lodin (cap 8)
    private static final String CARD_CONV_REACT = "101557";   // React with Conviction
    private static final String CARD_BLOOD_DOLL = "100199";   // Master filler
    private static final String CARD_HUMANITAS = "100942";    // Humanitas

    @Test
    void allFourteenImbuedPowerCardsAreImplemented() {
        Cards cards = CardTestHarness.sharedCards();
        List<Card> allPowers = cards.all().stream()
                .filter(c -> CardTypes.POWER.equalsIgnoreCase(c.get(Card.TYPE)))
                .toList();
        assertThat(allPowers).hasSize(14);
        for (Card power : allPowers) {
            assertThat(power.isImplemented())
                    .as("Power %s (%s) should be implemented", power.id(), power.name())
                    .isTrue();
        }
    }

    @Test
    void abjureLocksEvenWhileIncapacitatedToEndMonsterVsMortalCombatAndGainConvictionForOtherMortal() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView leaf = t.spawnAlly(t.alice(), IMB_LEAF, 4);
        CardView abjure = t.attachInPlayCard(t.alice(), leaf, "100007");
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 3);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        CardView convInAsh = t.spawnAshHeapCard(t.alice(), CARD_CONV_REACT);

        // [LSJ 20081016]: Incapacitated Leaf can still lock to end combat between bobVamp and Inez
        leaf.moveTo(Region.INCAPACITATED);
        leaf.set(Attributes.LOCKED, false);
        t.game().reconcile();

        CombatView combat = t.startStandaloneCombat(bobVamp, inez);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(t.usableActionIds(leaf)).contains("100007:abjure");
        t.playAction(t.alice(), "100007:abjure", leaf, abjure);

        assertThat(leaf.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        // Since mortal combatant (Inez) != Leaf, optional conviction gain prompt opens
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().definition().id())
                .isEqualTo(ImbuedPowersWave2.ABJURE_GAIN_CONVICTION);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, convInAsh.id().toString());
        assertThat(convInAsh.region()).isEqualTo(Region.IN_PLAY);
        assertThat(convInAsh.attachedToId()).contains(leaf.id());
    }

    @Test
    void championFailsOpponentMonsterDirectedActionAndEntersCombatInstead() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jack = t.spawnAlly(t.alice(), IMB_JACK, 4);
        CardView champion = t.attachInPlayCard(t.alice(), jack, "100322");
        StandardGameActions.addConviction(jack, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);

        t.enterMinionPhase(t.bob());
        int alicePoolBefore = t.alice().pool();
        ActionView bleed = t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        assertThat(t.usableActionIds(jack)).contains("100322:champion");
        t.playAction(t.alice(), "100322:champion", jack, champion);

        assertThat(StandardGameActions.convictionCount(jack)).isZero();
        assertThat(bleed.outcome()).contains(ActionOutcome.FAILED);
        assertThat(t.game().view().currentCombat()).isPresent();
        CombatView combat = t.currentCombat();
        assertThat(combat.isCombatant(bobVamp.id())).isTrue();
        assertThat(combat.isCombatant(jack.id())).isTrue();
        t.resolveHandStrikeCombat();
        t.passAllActionImpulse();
        // Action failed -> Alice took no bleed damage
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
    }

    @Test
    void donateBurnsForPlusOneBleedInterceptOrActionScopedStrengthToOtherControlledMortal() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView maman = t.spawnAlly(t.alice(), IMB_MAMAN, 4);
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 3);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        StandardGameActions.addConviction(maman, 3);

        // 1. [ACTION MODIFIER]: burn Donate to give acting mortal Inez +1 bleed (limited)
        CardView donate1 = t.attachInPlayCard(t.alice(), maman, "100575");
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        ActionView bleed = t.declareBleed(t.alice(), inez);
        t.playAction(t.alice(), "100575:bleed", maman, donate1);
        assertThat(donate1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // 2. [REACTION]: burn Donate to give blocking mortal Inez +1 intercept
        CardView donate2 = t.attachInPlayCard(t.alice(), maman, "100575");
        inez.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        ActionView bobBleed = t.declareBleed(t.bob(), bobVamp);
        bobBleed.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), inez);
        t.playAction(t.alice(), "100575:intercept", maman, donate2);
        assertThat(donate2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobBleed.intercept()).isEqualTo(1);
        t.passActionImpulse(t.alice());
        t.declareBlocked(t.bob());
        t.passAllActionImpulse();

        // 3. [COMBAT]: burn Donate to give mortal combatant Inez +1 strength for remainder of action
        CardView donate3 = t.attachInPlayCard(t.alice(), maman, "100575");
        CombatView combat = t.currentCombat();
        int strBefore = combat.effectiveStrength(inez.id());
        t.playAction(t.alice(), "100575:strength", maman, donate3);
        assertThat(donate3.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.effectiveStrength(inez.id())).isEqualTo(strBefore + 1);
        t.resolveHandStrikeCombat();
        t.passAllActionImpulse();
        // Strength bonus clears at end of action
        assertThat(inez.optionalInteger(Attributes.DONATE_STRENGTH_BONUS, 0)).isZero();
    }

    @Test
    void foreseeRevealsOpponentHandCancelsBlockCombatAndContinuesActionAsIfUnblocked() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 5);
        CardView foresee = t.attachInPlayCard(t.alice(), jennie, "100764");
        StandardGameActions.addConviction(jennie, 1);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);

        t.enterMinionPhase(t.bob());
        int alicePoolBefore = t.alice().pool();
        t.bleedAndBlock(t.bob(), bobVamp, t.alice(), jennie);
        CombatView combat = t.currentCombat();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t.passCombatImpulseTo(t.alice());
        t.playAction(t.alice(), "100764:foresee", jennie, foresee,
                CardTestHarness.Arg.of(Attributes.OPTION, "CANCEL"));

        // Combat was canceled and Bob's bleed continues as if unblocked (Jennie cannot re-block)
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isPresent();
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
    }

    @Test
    void hideReducesMonsterInterceptFailsMonsterDirectedActionAndIsBlockedByIlluminate() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 3);
        CardView hide = t.attachInPlayCard(t.alice(), inez, "100919");
        StandardGameActions.addConviction(inez, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);

        // 1. With Illuminate attached, Hide is not usable
        CardView illum = t.attachInPlayCard(t.alice(), inez, "100953");
        t.enterMinionPhase(t.alice());
        ActionView bleed1 = t.declareBleed(t.alice(), inez);
        assertThat(t.usableActionIds(inez)).doesNotContain("100919:modifier");
        illum.moveTo(Region.ASH_HEAP);
        t.game().reconcile();

        // 2. Without Illuminate, [ACTION MODIFIER] usable as action is announced -> -1 monster intercept
        assertThat(t.usableActionIds(inez)).contains("100919:modifier");
        t.playAction(t.alice(), "100919:modifier", inez, hide);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        assertThat(bleed1.intercept()).isEqualTo(-1);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // 3. [REACTION]: monster's action directed at Inez fails
        inez.set(Attributes.LOCKED, false);
        CardView rush = t.spawnHandCard(t.bob(), "100266"); // Bum's Rush
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "100266", bobVamp, rush,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, inez));
        t.passActionImpulse(t.bob());
        assertThat(t.usableActionIds(inez)).contains("100919:fail");
        t.playAction(t.alice(), "100919:fail", inez, hide);
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void shameBurnsToDealOpposingMonsterStrengthEnvironmentalDamageAndRejectsIneligibleTargets() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView leaf = t.spawnAlly(t.alice(), IMB_LEAF, 4);
        CardView shame = t.attachInPlayCard(t.alice(), leaf, "101752");
        StandardGameActions.addConviction(leaf, 2);
        CardView bobBig = t.spawnVampire(t.bob(), VAMP_CAP_8, 8);       // cap 8 > 7 -> ineligible
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);     // cap 4 <= 7 -> eligible (str 2 below)
        bobSmall.set(Attributes.STRENGTH, 2);

        // 1. Not usable vs vampire with capacity > 7
        CombatView bigCombat = t.startStandaloneCombat(leaf, bobBig);
        assertThat(t.usableActionIds(leaf)).doesNotContain("101752:shame");
        bigCombat.enterEndOfCombat();
        t.finishCombat();

        // 2. Not usable vs vampire with Humanitas
        CardView humanitas = t.attachInPlayCard(t.bob(), bobSmall, CARD_HUMANITAS);
        CombatView humCombat = t.startStandaloneCombat(leaf, bobSmall);
        assertThat(t.usableActionIds(leaf)).doesNotContain("101752:shame");
        humCombat.enterEndOfCombat();
        t.finishCombat();
        humanitas.moveTo(Region.ASH_HEAP);
        t.game().reconcile();

        // 3. Usable vs eligible monster: burns Shame, deals strength (2) environmental damage, ends combat
        CombatView combat = t.startStandaloneCombat(leaf, bobSmall);
        assertThat(t.usableActionIds(leaf)).contains("101752:shame");
        t.playAction(t.alice(), "101752:shame", leaf, shame);
        assertThat(shame.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(StandardGameActions.convictionCount(leaf)).isZero();
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.finishCombat();
        assertThat(bobSmall.blood()).isEqualTo(2);
    }

    @Test
    void surgeAddsThreeCountersPreventsNormalDamageNotAggravatedAndBurnsAtEndOfAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lupe = t.spawnAlly(t.alice(), IMB_LUPE, 4);
        CardView surge = t.attachInPlayCard(t.alice(), lupe, "101908");
        StandardGameActions.addConviction(lupe, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);

        // 1. [REACTION] adds 3 surge counters, prevents non-aggravated non-combat damage, and clears at end of action
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "101908:reaction", lupe, surge);
        assertThat(lupe.optionalInteger(Attributes.SURGE_COUNTERS, 0)).isEqualTo(3);
        MinionActionResolvers.inflictNonCombatDamage(t.game(), bobVamp, lupe, 2, false);
        assertThat(lupe.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(lupe.optionalInteger(Attributes.SURGE_COUNTERS, 0)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        // Remaining surge counter burned at end of action
        assertThat(lupe.optionalInteger(Attributes.SURGE_COUNTERS, 0)).isZero();

        // 2. [COMBAT] adds 3 surge counters; prevents normal combat damage, does NOT prevent aggravated damage
        CombatView combat = t.startStandaloneCombat(lupe, bobVamp);
        t.playAction(t.alice(), "101908:combat", lupe, surge);
        assertThat(lupe.optionalInteger(Attributes.SURGE_COUNTERS, 0)).isEqualTo(3);
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(lupe.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVamp.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        combat.set(Attributes.COMBAT_STEP, CombatStep.DAMAGE_RESOLUTION);
        // Only aggravated damage pending -> Surge prevention not usable
        assertThat(t.usableActionIds(lupe)).doesNotContain("101908:prevent");

        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(lupe.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVamp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        assertThat(t.usableActionIds(lupe)).contains("101908:prevent");
        t.playAction(t.alice(), "101908:prevent", lupe, surge,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"));
        assertThat(lupe.optionalInteger(Attributes.SURGE_COUNTERS, 0)).isEqualTo(1);
        assertThat(combat.pendingDamagePackets().stream()
                .filter(p -> p.damageType() == DamageType.NORMAL)
                .mapToInt(DamagePacket::remaining).sum()).isZero();
        assertThat(combat.pendingDamagePackets().stream()
                .filter(p -> p.damageType() == DamageType.AGGRAVATED)
                .mapToInt(DamagePacket::remaining).sum()).isEqualTo(1);
    }
}
