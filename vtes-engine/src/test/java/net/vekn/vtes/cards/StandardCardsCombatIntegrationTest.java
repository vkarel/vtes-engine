package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * End-to-end integration tests exercising the Batch 7b standard combat, weapon,
 * carryover, and retainer card definitions loaded directly from
 * {@link StandardCards#create()}.
 */
class StandardCardsCombatIntegrationTest {

    private static CardTestHarness createStandardFixture() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.alice().set(Attributes.POOL, 20);
        t.bob().set(Attributes.POOL, 20);
        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.alice(), "100567");
            t.spawnLibraryCard(t.bob(), "100567");
        }
        return t.enterMinionPhase(t.alice());
    }

    private static MinionView addVampire(
            CardTestHarness t,
            PlayerView controller,
            int capacity,
            int blood,
            Map<String, DisciplineLevel> disciplines) {
        Entity.Builder builder = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.CAPACITY, capacity)
                .attribute(Attributes.BLOOD, blood);
        for (Map.Entry<String, DisciplineLevel> entry : disciplines.entrySet()) {
            builder.attribute(entry.getKey(), entry.getValue());
        }
        Entity entity = builder.build();
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), MinionView.class);
    }

    private static void passBothCombatImpulsesOn(CardTestHarness t, Game reloaded, CombatView combat) {
        for (int i = 0; i < 2; i++) {
            UUID holder = combat.impulsePlayerId().orElseThrow();
            reloaded.input().receive(t.extFor(holder), PassCombatImpulse.builder()
                    .gameId(reloaded.id())
                    .playerId(holder)
                    .build());
            reloaded.handleAllEvents();
        }
    }

    @Test
    void bumsRushWithTornSignpostImmortalGrappleSkinOfSteelAndTasteOfVitae() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(
                Disciplines.POTENCE, DisciplineLevel.SUPERIOR,
                Disciplines.CELERITY, DisciplineLevel.INFERIOR,
                Disciplines.PRESENCE, DisciplineLevel.INFERIOR));
        MinionView aliceAlly = addVampire(t, t.alice(), 5, 4, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 6, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR,
                Disciplines.AUSPEX, DisciplineLevel.INFERIOR));

        CardView bumsRush = t.spawnHandCard(t.alice(), "100266");
        CardView boxedIn = t.spawnHandCard(t.alice(), "100244");
        CardView tornSignpost = t.spawnHandCard(t.alice(), "101993");
        CardView immortalGrapple = t.spawnHandCard(t.alice(), "100959");
        CardView tasteOfVitae = t.spawnHandCard(t.alice(), "101945");

        CardView skinOfSteel = t.spawnHandCard(t.bob(), "101792");
        CardView bobDodge = t.spawnHandCard(t.bob(), "100567");

        // Choose Bum's Rush -> argument validator rejects targeting own ready minion, accepts Bob's defender
        t.chooseAction(t.alice(), "100266", aliceActor, bumsRush);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceAlly))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(t.game().view().currentGameAction()).isPresent().get()
                .satisfies(ga -> {
                    assertThat(ga.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                    assertThat(ga.optionalId(Attributes.TARGET_MINION)).isEmpty();
                });

        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobDefender).passCancelWindow();

        ActionView rushAction = t.currentAction();
        assertThat(rushAction.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);

        // Bob declines blocks -> unblocked resolution triggers resolveEnterCombatAction -> opens combat
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        assertThat(rushAction.state()).isEqualTo(ActionState.IN_COMBAT);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        CombatEffectView bumsManeuver = t.findCombatEffect("100266:maneuver");
        assertThat(bumsManeuver).isNotNull();

        // Advance BEFORE_RANGE -> DETERMINE_RANGE -> BEFORE_STRIKES
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);

        // Alice plays Torn Signpost [POT] (+2 strength, COMBAT duration)
        t.playAction(t.alice(), "101993_2", aliceActor, tornSignpost);
        assertThat(combat.effectiveStrength(aliceActor.id())).isEqualTo(3);

        // Bob passes impulse back to Alice, Alice plays Immortal Grapple [POT] (ROUND duration)
        t.passCombatImpulseTo(t.alice())
                .playAction(t.alice(), "100959_2", aliceActor, immortalGrapple)
                .passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        // Verify Immortal Grapple restricts legal strike candidates strictly to HAND_STRIKE at CLOSE range
        List<StrikeCandidate> bobLegal = combat.legalStrikeCandidates(bobDefender.id());
        assertThat(bobLegal).extracting(StrikeCandidate::kind).containsExactly(StrikeKind.HAND_STRIKE);

        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);

        // Dodge strike is forbidden under Immortal Grapple
        assertThatThrownBy(() -> t.chooseStrike(t.bob(), StrikeKind.DODGE))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(bobDodge.region()).isEqualTo(Region.HAND);

        // Bob hand-strikes back (1N vs Alice's 3N) -> opens DAMAGE_RESOLUTION
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        // Alice passes impulse to Bob; Bob plays Skin of Steel [FOR] (pays 1 blood -> 5 left)
        t.passCombatImpulseTo(t.bob())
                .playAction(t.bob(), "101792_2", bobDefender, skinOfSteel);
        assertThat(bobDefender.blood()).isEqualTo(5);

        CombatEffectView skinEffect = t.findCombatEffect("101792_2");
        int bobPacketId = t.damagePacketFor(bobDefender).packetId();

        // Bob prevents 2 of 3 damage using Skin of Steel, then exits DAMAGE_RESOLUTION
        t.preventDamage(t.bob(), bobPacketId, skinEffect.id(), "prevent", 2)
                .passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(aliceActor.blood()).isEqualTo(4); // 5 - 1 mended damage
        assertThat(bobDefender.blood()).isEqualTo(4); // 6 - 1 Skin of Steel cost - 1 mended remaining 1N damage
        assertThat(combat.bloodLostToDamageThisRound(bobDefender.id())).isEqualTo(1);
        assertThat(combat.bloodLostToDamageThisRound(aliceActor.id())).isEqualTo(1);

        // Pass GAIN_ADDITIONAL_STRIKE -> PRESS
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.PRESS);

        // Alice plays Boxed In and uses its press to CONTINUE
        t.playAction(t.alice(), "100244", aliceActor, boxedIn);
        CombatEffectView boxedInPress = t.findCombatEffect("100244:press");
        t.press(t.alice(), boxedInPress.id(), "press", PressDirection.CONTINUE);
        assertThat(combat.pressContinues()).isTrue();

        // Finish PRESS -> END_OF_ROUND
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);

        // Alice plays Taste of Vitae in END_OF_ROUND -> gains strictly Bob's blood lost to damage (1, not 2!)
        assertThat(t.game().gameActionDefinitions().byId("101945").isUsable(t.game(), aliceActor)).isTrue();
        t.playAction(t.alice(), "101945", aliceActor, tasteOfVitae);
        assertThat(aliceActor.blood()).isEqualTo(5); // 4 + 1 gained back

        // Finish END_OF_ROUND -> Round 2 starts!
        t.passCombatStep();

        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        // Torn Signpost (COMBAT) and unused Bum's Rush maneuver (UNTIL_USED) persist into Round 2; ROUND effects were cleaned up
        assertThat(combat.effectiveStrength(aliceActor.id())).isEqualTo(3);
        assertThat(combat.attachedEffects())
                .extracting(CombatEffectView::definitionId)
                .containsExactlyInAnyOrder("101993_2", "100266:maneuver");
    }

    @Test
    void spiritsTouchCarryoverAndMagnumVsDodgeAcrossRounds() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 6, 5, Map.of());
        MinionView bobBlocker = addVampire(t, t.bob(), 6, 5, Map.of(
                Disciplines.AUSPEX, DisciplineLevel.SUPERIOR));

        // Equip .44 Magnum cleanly as an in-play equipment on Bob's vampire
        CardView magnumInHand = t.spawnHandCard(t.bob(), "100001");
        t.enterMinionPhase(t.bob())
                .playAction(t.bob(), "100001", bobBlocker, magnumInHand)
                .resolveCurrentActionUnblocked();

        assertThat(magnumInHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.bob().pool()).isEqualTo(18);
        assertThat(bobBlocker.attachedViews()).extracting(View::id).contains(magnumInHand.id());

        // Flip active turn to Alice; Bob unlocks blocker and prepares Spirit's Touch [AUS]
        bobBlocker.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());

        CardView spiritsTouch = t.spawnHandCard(t.bob(), "101850");
        CardView aliceDodge = t.spawnHandCard(t.alice(), "100567");

        // Alice hunts (+1 stealth, undirected), Bob declares block and plays Spirit's Touch [AUS]
        t.playAction(t.alice(), StandardGameActions.HUNT, aliceActor, null)
                .passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .passActionImpulseTo(t.bob());

        ActionView huntAction = t.currentAction();
        assertThat(t.game().gameActionDefinitions().byId("101850_2").isUsable(t.game(), bobBlocker)).isTrue();
        t.playAction(t.bob(), "101850_2", bobBlocker, spiritsTouch);
        assertThat(huntAction.intercept()).isEqualTo(1);

        // Pass impulses -> Alice accepts DeclareBlocked -> GameEventHandler opens combat automatically
        t.passActionImpulseTo(t.alice())
                .declareBlocked(t.alice())
                .passActionImpulse(t.bob());
        assertThat(huntAction.state()).isEqualTo(ActionState.IN_COMBAT);
        assertThat(huntAction.outcome()).contains(ActionOutcome.BLOCKED);
        CombatView combat = t.currentCombat();

        CombatEffectView spiritsEffect = t.findCombatEffect("101850:maneuver");
        assertThat(spiritsEffect.subjectId()).contains(bobBlocker.id());

        // Round 1: BEFORE_RANGE -> DETERMINE_RANGE -> Bob uses .44 Magnum's ONCE_PER_COMBAT maneuver to LONG
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);

        t.maneuver(t.bob(), magnumInHand.id(), "100001:maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Pass DETERMINE_RANGE -> BEFORE_STRIKES -> CHOOSE_STRIKES
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        // Alice plays Dodge (100567) in CHOOSE_STRIKES, automatically declaring DODGE against Bob's .44 Magnum shot
        t.playAction(t.alice(), "100567", aliceActor, aliceDodge);
        assertThat(combat.actingDeclaredStrike()).isPresent();
        t.chooseWeaponStrike(t.bob(), magnumInHand);

        // Dodge neutralized .44 Magnum 2N damage -> skipped DAMAGE_RESOLUTION directly to GAIN_ADDITIONAL_STRIKE
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(aliceActor.blood()).isEqualTo(5);

        // Advance to Round 2 via press to verify Spirit's Touch persists across rounds
        combat.setPressContinues(true);
        t.passCombatStep() // GAIN_ADDITIONAL_STRIKE -> PRESS
                .passCombatStep() // PRESS -> END_OF_ROUND
                .passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE

        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(combat.attachedEffects())
                .extracting(CombatEffectView::id)
                .contains(spiritsEffect.id());

        t.passCombatStep() // BEFORE_RANGE -> DETERMINE_RANGE
                .passCombatImpulseTo(t.bob());

        // .44 Magnum's ONCE_PER_COMBAT maneuver is exhausted in Round 2
        assertThatThrownBy(() -> t.maneuver(t.bob(), magnumInHand.id(), "100001:maneuver", CombatRange.LONG))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Spirit's Touch carryover (UNTIL_USED) still succeeds in Round 2 and auto-cleans up on use
        t.maneuver(t.bob(), spiritsEffect.id(), "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(t.game().views().anyMatch(v -> spiritsEffect.id().equals(v.id()))).isFalse();
    }

    @Test
    void murderOfCrowsBypassesDodgeBlurAdditionalStrikesAndMajestySuperiorUnlock() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 6, Map.of(
                Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR,
                Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 6, 5, Map.of(
                Disciplines.PRESENCE, DisciplineLevel.SUPERIOR));

        // Employ real Murder of Crows [ANI] on Alice's vampire
        CardView crowsInHand = t.spawnHandCard(t.alice(), "101254");
        t.playAction(t.alice(), "101254_2", aliceActor, crowsInHand)
                .resolveCurrentActionUnblocked();

        assertThat(crowsInHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(crowsInHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(aliceActor.blood()).isEqualTo(5);

        // Unlock Alice's vampire and enter combat with Bob's defender -> Murder of Crows auto-attaches
        t.alice().set(Attributes.HAND_SIZE, 10);
        t.bob().set(Attributes.HAND_SIZE, 10);
        aliceActor.set(Attributes.LOCKED, false);
        CardView rushCard = t.spawnHandCard(t.alice(), "100266");
        CardView blurCard = t.spawnHandCard(t.alice(), "100227");
        CardView bobDodgeCard = t.spawnHandCard(t.bob(), "100567");
        CardView bobMajestyCard = t.spawnHandCard(t.bob(), "101144");

        t.playAction(t.alice(), "100266", aliceActor, rushCard, Arg.of(Attributes.TARGET_MINION, bobDefender))
                .resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        assertThat(combat.attachedEffects())
                .extracting(CombatEffectView::definitionId)
                .contains("101254:strike");

        // Advance to CHOOSE_STRIKES; Pass 0: Alice hand-strikes, Bob plays Dodge
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .playAction(t.bob(), "100567", bobDefender, bobDodgeCard);

        // Murder of Crows deals 1N RETAINER damage bypassing DODGE!
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.pendingDamagePackets())
                .singleElement()
                .satisfies(pkt -> {
                    assertThat(pkt.targetMinionId()).isEqualTo(bobDefender.id());
                    assertThat(pkt.sourceKind()).isEqualTo(DamageSourceKind.RETAINER);
                    assertThat(pkt.damageType()).isEqualTo(DamageType.NORMAL);
                    assertThat(pkt.initialAmount()).isEqualTo(1);
                });

        // Pass DAMAGE_RESOLUTION -> Bob loses 1 blood (5 -> 4), enters GAIN_ADDITIONAL_STRIKE
        t.passCombatStep();
        assertThat(bobDefender.blood()).isEqualTo(4);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Alice plays Blur [CEL] (pays 1 blood -> 4 left, adds +2 additional strikes)
        t.playAction(t.alice(), "100227_2", aliceActor, blurCard);
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(2);

        // Pass GAIN_ADDITIONAL_STRIKE -> Strike Pass 1 (Alice strikes, Bob skipped -> NONE)
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        assertThat(combat.declaredStrike(bobDefender.id())).isPresent()
                .get().extracting(d -> d.kind()).isEqualTo(StrikeKind.NONE);

        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep(); // Bob blood 4 -> 3
        assertThat(bobDefender.blood()).isEqualTo(3);

        // On Strike Pass 2, Bob (locked, granted an additional strike) plays Majesty [PRE] -> ends combat & unlocks
        combat.addAdditionalStrikes(bobDefender.id(), 1);
        bobDefender.set(Attributes.LOCKED, true);
        t.passCombatStep() // GAIN_ADDITIONAL_STRIKE -> Strike Pass 2
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .playAction(t.bob(), "101144_2", bobDefender, bobMajestyCard);
        assertThat(bobDefender.blood()).isEqualTo(2);

        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(combat.combatEndedByStrike()).isTrue();
        assertThat(bobDefender.isLocked()).isFalse();
        assertThat(aliceActor.blood()).isEqualTo(4); // Alice's hand strike was canceled by COMBAT_ENDS
        assertThat(bobDefender.blood()).isEqualTo(2);

        t.passCombatStep(); // END_OF_COMBAT finishes combat and cleans up suspended action
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }

    @Test
    void blockedActionCombatMidCombatJsonSerializationRoundtripAndAsyncTorpor() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(
                Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
        MinionView bobBlocker = addVampire(t, t.bob(), 6, 1, Map.of());
        CardView tornSignpost = t.spawnHandCard(t.alice(), "101993");

        // Alice declares bleed -> Bob blocks -> Alice declares blocked -> GameEventHandler opens combat
        ActionView bleedAction = t.declareBleed(t.alice(), aliceActor);
        t.passActionImpulse(t.alice())
                .declareBlock(t.bob(), bobBlocker)
                .passActionImpulse(t.bob())
                .declareBlocked(t.alice())
                .passActionImpulse(t.bob());

        assertThat(bleedAction.state()).isEqualTo(ActionState.IN_COMBAT);
        assertThat(bleedAction.outcome()).contains(ActionOutcome.BLOCKED);
        CombatView combat = t.currentCombat();
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_BEFORE_RANGE);

        // Advance to BEFORE_STRIKES, play Torn Signpost [POT] (+2 strength -> 3N), and trade hand strikes
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES)
                .playAction(t.alice(), "101993_2", aliceActor, tornSignpost)
                .passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Pass DAMAGE_RESOLUTION: Bob mends 1 blood (0 left, 2 unmended) -> TORPOR pending in END_OF_ROUND
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(bobBlocker.region()).isEqualTo(Region.READY);
        assertThat(bobBlocker.goingToTorpor()).isTrue();
        assertThat(combat.bloodLostToDamageThisRound(bobBlocker.id())).isEqualTo(1);

        // Serialize entire game mid-combat to JSON and reconstruct cleanly
        String json = t.game().toJson();
        Game reloaded = new Game.Builder()
                .environment(t.env())
                .id(t.game().id())
                .fromJson(json)
                .build();
        reloaded.reconcile();

        CombatView reloadedCombat = reloaded.view().currentCombat().orElseThrow();
        ActionView reloadedAction = reloaded.view().currentAction().orElseThrow();
        MinionView reloadedActor = reloaded.getView(aliceActor.id(), MinionView.class);
        MinionView reloadedBlocker = reloaded.getView(bobBlocker.id(), MinionView.class);

        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.COMBAT_END_OF_ROUND);
        assertThat(reloadedCombat.step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(reloadedCombat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(reloadedCombat.round()).isEqualTo(1);
        assertThat(reloadedAction.state()).isEqualTo(ActionState.IN_COMBAT);
        assertThat(reloadedAction.outcome()).contains(ActionOutcome.BLOCKED);
        assertThat(reloadedCombat.attachedEffects())
                .extracting(CombatEffectView::definitionId)
                .containsExactly("101993_2");
        assertThat(reloadedCombat.effectiveStrength(reloadedActor.id())).isEqualTo(3);
        assertThat(reloadedCombat.isGoingToTorpor(reloadedBlocker.id())).isTrue();
        assertThat(reloadedCombat.bloodLostToDamageThisRound(reloadedBlocker.id())).isEqualTo(1);
        assertThat(reloadedBlocker.region()).isEqualTo(Region.READY);

        // Finish combat on reloaded game: END_OF_ROUND -> END_OF_COMBAT -> async TORPOR & cleanup
        passBothCombatImpulsesOn(t, reloaded, reloadedCombat); // END_OF_ROUND -> END_OF_COMBAT
        assertThat(reloadedCombat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        passBothCombatImpulsesOn(t, reloaded, reloadedCombat); // END_OF_COMBAT -> ChangeMinionRegionEvent + cleanup

        assertThat(reloadedBlocker.region()).isEqualTo(Region.TORPOR);
        assertThat(reloadedBlocker.isLocked()).isTrue();
        assertThat(reloadedActor.blood()).isEqualTo(4);
        assertThat(reloaded.view().currentCombat()).isEmpty();
        assertThat(reloaded.view().currentAction()).isEmpty();
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }

    @Test
    void maneuverFromWeaponOrCombatCardCommitsInitialStrikeAndForcesNoneWhenForbidden() {
        CardTestHarness t = createStandardFixture();
        MinionView aliceActor = addVampire(t, t.alice(), 7, 5, Map.of(
                Disciplines.ANIMALISM, DisciplineLevel.INFERIOR,
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(t, t.bob(), 7, 5, Map.of());
        CardView magnum = t.attachInPlayCard(t.bob(), bobDefender, "100001");

        CardView aidFromBats = t.spawnHandCard(t.alice(), "100029");
        t.spawnHandCard(t.bob(), "100567");
        CardView immortalGrapple = t.spawnHandCard(t.alice(), "100959");

        CombatView combat = t.startStandaloneCombat(aliceActor, bobDefender);
        t.passCombatStep(); // BEFORE_RANGE -> DETERMINE_RANGE

        // Alice plays Aid from Bats [ani] and uses its maneuver to go to LONG
        t.playAction(t.alice(), "100029", aliceActor, aidFromBats);
        CombatEffectView aidEffect = t.findCombatEffectByCard(aliceActor, "100029");
        t.maneuver(t.alice(), aidEffect.id(), "maneuver", CombatRange.LONG);

        // Bob uses .44 Magnum's maneuver to go back to CLOSE
        t.maneuver(t.bob(), magnum.id(), "100001:maneuver", CombatRange.CLOSE)
                .passCombatStep(); // DETERMINE_RANGE -> BEFORE_STRIKES

        // Before Immortal Grapple: Alice is committed to Aid from Bats; Bob is committed to .44 Magnum
        assertThat(combat.committedStrikeSource(aliceActor.id())).contains(aidEffect.id());
        assertThat(combat.committedStrikeSource(bobDefender.id())).contains(magnum.id());

        // Alice plays Immortal Grapple before strikes -> only HAND_STRIKE is allowed, forbidding both sources
        t.playAction(t.alice(), "100959", aliceActor, immortalGrapple)
                .passCombatStep(); // BEFORE_STRIKES -> CHOOSE_STRIKES

        // Both are committed to maneuver sources now forbidden by Immortal Grapple -> only NONE is legal
        assertThat(combat.legalStrikeCandidates(aliceActor.id()))
                .singleElement()
                .satisfies(c -> assertThat(c.kind()).isEqualTo(StrikeKind.NONE));
        assertThatThrownBy(() -> t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThat(combat.legalStrikeCandidates(bobDefender.id()))
                .singleElement()
                .satisfies(c -> assertThat(c.kind()).isEqualTo(StrikeKind.NONE));

        // Alice must declare NONE; Bob now has impulse in CHOOSE_STRIKES
        t.chooseStrike(t.alice(), StrikeKind.NONE);

        // Bob cannot play Dodge in CHOOSE_STRIKES because Bob is committed to .44 Magnum
        GameActionDefinition dodgeDef = t.env().cards().byId("100567").gameActions(t.game())
                .findFirst().orElseThrow();
        assertThat(dodgeDef.isUsable(t.game(), bobDefender)).isFalse();
        assertThatThrownBy(() -> t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Bob must declare NONE -> skips DAMAGE_RESOLUTION directly to GAIN_ADDITIONAL_STRIKE
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // On an additional strike pass (strikePass == 1), pass-0 commitment no longer restricts strikes
        combat.addAdditionalStrikes(bobDefender.id(), 1);
        t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (pass 1)
        assertThat(combat.strikePass()).isEqualTo(1);
        assertThat(combat.legalStrikeCandidates(bobDefender.id()))
                .extracting(StrikeCandidate::kind)
                .contains(StrikeKind.HAND_STRIKE);
    }
}
