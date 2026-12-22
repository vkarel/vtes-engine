package net.vekn.vtes.cards;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for core VTES keyword rules:
 * {@code Infernal}, {@code Scarce}, {@code Sterile}, {@code Out-of-turn} master-action deduction
 * (including out-of-turn {@code Trifle}), and {@code Burn Option}.
 */
class CoreKeywordRulesTest {

    private static final String GIOTTO_INFERNAL = "200520"; // Baali, cap 7, Infernal
    private static final String BARRY_STERILE = "200170"; // Blood Brother, cap 5, Sterile
    private static final String AMBROSIO = "200070"; // Lasombra, cap 10
    private static final String ANASTASIA = "200077"; // Gangrel, cap 3
    private static final String COUNCIL_OF_SERAPHIM_BURN_OPT = "100433"; // Burn Option, requires Seraph
    private static final String DUSK_WORK_BURN_OPT = "100595"; // Burn Option, requires OBT
    private static final String THE_EMBRACE = "100633"; // Action, requires non-sterile vampire
    private static final String CHILDE_OF_REVOLUTION = "102246"; // Action, putsVampireInPlay

    @Test
    void infernalMinionDoesNotAutoUnlockAndCanBurnOnePoolToUnlockDuringUnlockPhase() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView infernal = t.spawnVampire(t.alice(), GIOTTO_INFERNAL, 7);
        CardView normal = t.spawnVampire(t.alice(), AMBROSIO, 10);
        infernal.set(Attributes.LOCKED, true);
        normal.set(Attributes.LOCKED, true);
        int poolBefore = t.alice().pool();

        // Advance to Alice's Unlock phase: normal vampire unlocks automatically, Infernal stays locked
        t.enterUnlockPhase(t.alice());
        assertThat(normal.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(infernal.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Alice burns 1 pool via standard_infernal_unlock to unlock the Infernal vampire
        t.playAction(t.alice(), StandardGameActions.INFERNAL_UNLOCK, infernal, infernal);
        assertThat(infernal.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
    }

    @Test
    void scarceVampireCostsThreePoolPerOtherSameClanVampireInPlayOnInfluenceOut() {
        CardTestHarness t = CardTestHarness.threePlayer();
        // Verify real catalog Scarce vampires (e.g. Salubri: Blanche Hill 200206, Matthew 200961)
        assertThat(t.env().cards().byId("200206").isScarce()).isTrue();
        assertThat(t.env().cards().byId("200961").isScarce()).isTrue();
        assertThat(t.env().cards().byId(AMBROSIO).isScarce()).isFalse();

        t.spawnVampire(t.alice(), "200206", 6); // Blanche Hill (Salubri, Scarce) already in play
        CardView secondUncontrolled = t.spawnUncontrolled(t.alice(), "200961", 7); // Matthew (Salubri, Scarce)
        int poolBefore = t.alice().pool();

        t.enterPhase(t.alice(), Phase.INFLUENCE);
        // 1 other Salubri in play -> Scarce cost is 3 pool
        assertThat(StandardGameActions.scarceInfluenceOutPoolCost(t.game(), secondUncontrolled)).isEqualTo(3);

        // If Alice only has 2 pool, she cannot influence out the second Scarce vampire
        t.alice().set(Attributes.POOL, 2);
        GameActionDefinition influenceOutDef = t.game().gameActionDefinitions()
                .byId(StandardGameActions.INFLUENCE_OUT);
        assertThat(influenceOutDef.isUsable(t.game(), secondUncontrolled, secondUncontrolled)).isFalse();

        // Restore pool -> influence out succeeds and burns 3 pool
        t.alice().set(Attributes.POOL, poolBefore);
        t.playAction(t.alice(), StandardGameActions.INFLUENCE_OUT, secondUncontrolled, secondUncontrolled);
        assertThat(secondUncontrolled.region()).isEqualTo(Region.READY);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
    }

    @Test
    void sterileVampireCannotPlayVampireCreatingActions() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView sterile = t.spawnVampire(t.alice(), BARRY_STERILE, 5);
        CardView normal = t.spawnVampire(t.alice(), ANASTASIA, 3);
        CardView embrace = t.spawnHandCard(t.alice(), THE_EMBRACE);
        CardView childe = t.spawnHandCard(t.alice(), CHILDE_OF_REVOLUTION);
        sterile.set(Attributes.TITLE, Title.BARON);

        t.enterMinionPhase(t.alice());
        assertThat(CardRequirements.isSterile().test(t.game(), sterile)).isTrue();
        assertThat(t.usableActions(embrace, sterile)).isEmpty();
        assertThat(t.usableActions(childe, sterile)).isEmpty();
        assertThat(t.usableActions(embrace, normal)).isNotEmpty();
    }

    @Test
    void outOfTurnMasterEnforcesOnePerCycleAndOutOfTurnTrifleGrantsNextTurnMasterAction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        // Alice plays two regular Masters in her Master phase; Bob has Sudden Reversal + Wash
        CardView aliceMaster1 = t.spawnHandCard(t.alice(), StandardGameActions.CARD_THE_COVEN);
        CardView aliceMaster2 = t.spawnHandCard(t.alice(), StandardGameActions.CARD_THE_COVEN);
        CardView bobWash = t.spawnHandCard(t.bob(), StandardGameActions.CARD_WASH);
        CardView bobSudden = t.spawnHandCard(t.bob(), "101896"); // Sudden Reversal

        // Give Bob 2 master actions ahead of time to prove the 1-per-cycle out-of-turn cap still blocks a 2nd play
        t.bob().set(Attributes.MASTER_ACTIONS, 2);
        t.enterMasterPhase(t.alice(), 2);

        // Alice plays first Master -> cancel window opens -> Bob plays Wash (out-of-turn Trifle)
        t.chooseAction(t.alice(), StandardGameActions.CARD_THE_COVEN, aliceMaster1);
        if (!t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t.alice());
        }
        t.chooseAction(t.bob(), StandardGameActions.CARD_WASH, bobWash);
        t.passCancelWindow();

        // Bob spent 1 master action (2 -> 1), flagged OUT_OF_TURN_MASTER_USED, and earned +1 next-turn Trifle bonus
        assertThat(t.bob().masterActions()).isEqualTo(1);
        assertThat(t.bob().optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)).isTrue();
        assertThat(t.bob().optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0)).isEqualTo(1);

        // Alice plays second Master -> Bob STILL cannot play Sudden Reversal out-of-turn before his next Master phase
        t.chooseAction(t.alice(), StandardGameActions.CARD_THE_COVEN, aliceMaster2);
        if (!t.bob().id().equals(t.game().view().priorityPlayerId().orElse(null))) {
            t.chooseAction(t.alice(), StandardGameActions.PASS_CANCEL_PRIORITY, t.alice());
        }
        assertThat(t.usableActions(bobSudden, t.bob())).isEmpty();
        t.passCancelWindow();

        // [LSJ 20070309-2]: Trifle bonus (+1) is NOT applied during Unlock phase; it is credited at the start of Bob's next Master phase.
        t.enterUnlockPhase(t.bob());
        assertThat(t.bob().masterActions()).isEqualTo(1);
        t.enterPhase(t.bob(), Phase.MASTER);
        assertThat(t.bob().masterActions()).isEqualTo(2);
        assertThat(t.bob().optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0)).isEqualTo(0);

        // After Bob's Master phase ends, OUT_OF_TURN_MASTER_USED resets
        t.chooseAction(t.bob(), StandardGameActions.END_PHASE, t.bob());
        assertThat(t.bob().optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)).isFalse();
    }

    @Test
    void burnOptionAllowsAnyMethuselahOneDiscardAndReplacePerUnlockPhaseWhenNoMinionMeetsRequirements() {
        CardTestHarness t = CardTestHarness.threePlayer();
        // Bob has Anastasia (no OBT, no Seraph) + two Burn Option cards in hand + library cards to draw replacement
        t.spawnVampire(t.bob(), ANASTASIA, 3);
        CardView burnOpt1 = t.spawnHandCard(t.bob(), DUSK_WORK_BURN_OPT); // requires OBT
        CardView burnOpt2 = t.spawnHandCard(t.bob(), COUNCIL_OF_SERAPHIM_BURN_OPT); // requires Seraph
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.bob(), "100177"); // keep Bob at hand size 7 so discarding 1 draws exactly 1 replacement
        }
        CardView libCard = t.spawnLibraryCard(t.bob(), "100036");

        // During ALICE's Unlock phase (any Methuselah's unlock phase!), Bob can Burn Option discard Dusk Work
        t.enterUnlockPhase(t.alice());
        assertThat(t.usableActions(burnOpt1, burnOpt1).stream().map(GameActionDefinition::id))
                .contains(StandardGameActions.BURN_OPTION_DISCARD);
        int handBefore = t.bob().hand().size();
        t.playAction(t.bob(), StandardGameActions.BURN_OPTION_DISCARD, burnOpt1, burnOpt1);
        assertThat(burnOpt1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.HAND);
        assertThat(t.bob().hand().size()).isEqualTo(handBefore);

        // Limit: Bob cannot Burn Option discard a second card in the same unlock phase
        assertThat(t.usableActions(burnOpt2, burnOpt2).stream().map(GameActionDefinition::id))
                .doesNotContain(StandardGameActions.BURN_OPTION_DISCARD);

        // Once Alice's unlock phase ends and Bob's unlock phase starts, Bob can Burn Option discard again,
        // EXCEPT if Bob now controls a Laibon vampire, Dusk Work (requires Laibon) is no longer eligible
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());
        t.enterUnlockPhase(t.bob());
        assertThat(t.usableActions(burnOpt2, burnOpt2).stream().map(GameActionDefinition::id))
                .contains(StandardGameActions.BURN_OPTION_DISCARD);
        CardView dusk2 = t.spawnHandCard(t.bob(), DUSK_WORK_BURN_OPT);
        CardView laibon = t.spawnVampire(t.bob(), AMBROSIO, 6);
        laibon.set(Attributes.SECT, Sect.LAIBON);
        assertThat(t.usableActions(dusk2, dusk2).stream().map(GameActionDefinition::id))
                .doesNotContain(StandardGameActions.BURN_OPTION_DISCARD);
    }

    @Test
    void cryptTraitsAndMasterWatchtowerBurnOptionEnforceTraitRequirements() {
        CardTestHarness t = CardTestHarness.threePlayer();
        // Verify real crypt cards from StandardCards expose all 5 trait predicates
        CardView seraph = t.spawnVampire(t.alice(), "200165", 6); // Banjoko (Seraph + Black Hand)
        CardView blackHand = t.spawnVampire(t.alice(), "201345", 5); // Tariq, The Silent (ADV)
        CardView infernal = t.spawnVampire(t.bob(), "200395", 5); // Dylan (ADV)
        CardView redList = t.spawnVampire(t.bob(), "200069", 6); // Ambrogino Giovanni (ADV)
        CardView sterile = t.spawnVampire(t.bob(), "200170", 4); // Barry

        assertThat(CardRequirements.isSeraph().test(t.game(), seraph)).isTrue();
        assertThat(CardRequirements.isBlackHand().test(t.game(), blackHand)).isTrue();
        assertThat(CardRequirements.isInfernal().test(t.game(), infernal)).isTrue();
        assertThat(CardRequirements.isRedList().test(t.game(), redList)).isTrue();
        assertThat(CardRequirements.isNonSterile().test(t.game(), sterile)).isFalse();
        assertThat(CardRequirements.isNonSterile().test(t.game(), seraph)).isTrue();

        // Watchtower: Chosen are Called (102155) is a Master Burn Option requiring a ready Seraph
        CardView watchtowerBob = t.spawnHandCard(t.bob(), "102155");
        CardView watchtowerAlice = t.spawnHandCard(t.alice(), "102155");
        t.enterUnlockPhase(t.alice());

        // Bob has vampires, but no Seraph -> Bob CAN Burn Option discard Watchtower
        assertThat(t.usableActions(watchtowerBob, watchtowerBob).stream().map(GameActionDefinition::id))
                .contains(StandardGameActions.BURN_OPTION_DISCARD);

        // Alice has a ready Seraph -> Alice CANNOT Burn Option discard Watchtower
        assertThat(t.usableActions(watchtowerAlice, watchtowerAlice).stream().map(GameActionDefinition::id))
                .doesNotContain(StandardGameActions.BURN_OPTION_DISCARD);

        // If Alice's Seraph is in torpor, Alice controls no ready Seraph -> Alice CAN Burn Option discard
        seraph.moveTo(Region.TORPOR);
        assertThat(t.usableActions(watchtowerAlice, watchtowerAlice).stream().map(GameActionDefinition::id))
                .contains(StandardGameActions.BURN_OPTION_DISCARD);

        // All 51 Burn Option cards in StandardCards register BURN_OPTION_DISCARD
        long burnOptionCards = t.game().cards().all().stream()
                .filter(net.vekn.vtes.cards.Card::isBurnOption)
                .filter(c -> c.gameActionIds().contains(StandardGameActions.BURN_OPTION_DISCARD))
                .count();
        assertThat(burnOptionCards).isEqualTo(51);
    }

    @Test
    void consumeTheDeadAndRitualOfTheBitterRoseWorkWhenMinionIsBeingBurned() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.game().cards().byId("100417").isImplemented()).isTrue();
        assertThat(t.game().cards().byId("101642").isImplemented()).isTrue();

        // 1. Consume the Dead [REACTION]: locked Nagaraja removes burned ally from game & gains X+1 blood
        CardView nagaraja = t.spawnVampire(t.alice(), "200751", 2); // Kanimana Belghazi (Nagaraja)
        nagaraja.set(Attributes.LOCKED, true);
        CardView fighter = t.spawnVampire(t.alice(), ANASTASIA, 3);
        CardView wraithAlly = t.spawnAlly(t.bob(), "102322", 1); // Fiorella, Empty One (cost 1 pool)
        CardView consumeCard = t.spawnHandCard(t.alice(), "100417");

        net.vekn.vtes.views.CombatView combat = net.vekn.vtes.views.CombatView.createStandalone(
                t.game(), fighter.id(), wraithAlly.id());
        combat.setStep(net.vekn.vtes.enums.CombatStep.END_OF_ROUND);
        t.game().view().setWindow(net.vekn.vtes.enums.GameWindow.COMBAT_END_OF_ROUND);
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                wraithAlly.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.ZERO_LIFE));

        assertThat(t.usableActions(consumeCard, nagaraja).stream().map(GameActionDefinition::id))
                .contains("100417:reaction");

        t.playAction(t.alice(), "100417:reaction", nagaraja, consumeCard,
                new CardTestHarness.Arg(Attributes.TARGET_MINION, wraithAlly.id().toString()));
        // 1 (cost) + 1 = 2 blood gained by locked Nagaraja; pending region change switched to REMOVED
        assertThat(nagaraja.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(combat.pendingRegionChange(wraithAlly.id()))
                .isPresent()
                .get()
                .extracting(net.vekn.vtes.effects.combat.PendingRegionChange::targetRegion)
                .isEqualTo(Region.REMOVED);

        // 2. Ritual of the Bitter Rose [COMBAT]: ready vampires controlled by actor gain blood on burned opposing vampire
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView a1 = t2.spawnVampire(t2.alice(), ANASTASIA, 2);
        CardView a2 = t2.spawnVampire(t2.alice(), AMBROSIO, 3);
        CardView victim = t2.spawnVampire(t2.bob(), "200170", 4);
        CardView ritualCard = t2.spawnHandCard(t2.alice(), "101642");

        net.vekn.vtes.views.CombatView c2 = net.vekn.vtes.views.CombatView.createStandalone(
                t2.game(), a1.id(), victim.id());
        c2.setStep(net.vekn.vtes.enums.CombatStep.END_OF_ROUND);
        t2.game().view().setWindow(net.vekn.vtes.enums.GameWindow.COMBAT_END_OF_ROUND);
        c2.setImpulsePlayer(t2.alice().id());
        c2.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                victim.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.AGGRAVATED_DAMAGE));

        assertThat(t2.usableActions(ritualCard, a1).stream().map(GameActionDefinition::id))
                .contains("101642:combat");
        t2.playAction(t2.alice(), "101642:combat", a1, ritualCard);
        // Blood gain is capped at capacity (Anastasia cap 3 -> 3; Ambrosio cap 10 -> 3 + 4 = 7)
        assertThat(a1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(a2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
    }
}
