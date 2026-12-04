package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeCandidate;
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
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclarePress;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * End-to-end integration tests exercising the Batch 7b standard combat, weapon,
 * carryover, and retainer card definitions loaded directly from
 * {@link StandardCards#create()}.
 */
class StandardCardsCombatIntegrationTest {

        private record Fixture(
                        Environment env,
                        Game game,
                        PlayerView alice,
                        UUID aliceExtId,
                        PlayerView bob,
                        UUID bobExtId) {
        }

        private Fixture createStandardFixture() {
                Cards cards = StandardCards.create();
                Environment env = Environment.builder()
                                .cards(cards)
                                .views(Views.instance())
                                .gameActionDefinitions(StandardGameActions.create(cards))
                                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                                .build();

                UUID gameId = UUID.randomUUID();
                UUID aliceExtId = UUID.randomUUID();
                UUID bobExtId = UUID.randomUUID();

                Entity gameE = EntityUtils.createTestGame(gameId);
                Entity aliceE = EntityUtils.player("Alice", gameId, aliceExtId);
                Entity bobE = EntityUtils.player("Bob", gameId, bobExtId);
                aliceE.set(Attributes.POOL, "20");
                bobE.set(Attributes.POOL, "20");
                aliceE.set(Attributes.HAND_SIZE, "7");
                bobE.set(Attributes.HAND_SIZE, "7");
                aliceE.set(Attributes.PREY, bobE.id().toString());
                aliceE.set(Attributes.PREDATOR, bobE.id().toString());
                bobE.set(Attributes.PREY, aliceE.id().toString());
                bobE.set(Attributes.PREDATOR, aliceE.id().toString());

                Game game = new Game.Builder()
                                .environment(env)
                                .id(gameId)
                                .entity(gameE)
                                .entity(aliceE)
                                .entity(bobE)
                                .build();
                game.reconcile();
                game.view().setActivePlayer(aliceE.id());
                game.view().setPhase(Phase.MINION);
                game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

                PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
                PlayerView bob = game.getView(bobE.id(), PlayerView.class);

                for (int i = 0; i < 6; i++) {
                        addLibraryCard(game, alice.id(), "100567", i);
                        addLibraryCard(game, bob.id(), "100567", i);
                }
                game.reconcile();
                return new Fixture(env, game, alice, aliceExtId, bob, bobExtId);
        }

        private static MinionView addVampire(
                        Game game,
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
                game.registerEntity(entity);
                game.reconcile();
                return game.getView(entity.id(), MinionView.class);
        }

        private static View addHandCard(Game game, PlayerView controller, String cardId, int index) {
                Entity card = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, controller.id())
                                .attribute(Attributes.CONTROLLER, controller.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, index)
                                .build();
                game.registerEntity(card);
                game.reconcile();
                return game.getView(card.id());
        }

        private static void addLibraryCard(Game game, UUID ownerId, String cardId, int index) {
                Entity card = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, ownerId)
                                .attribute(Attributes.CONTROLLER, ownerId)
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.LIBRARY)
                                .attribute(Attributes.INDEX, index)
                                .build();
                game.registerEntity(card);
        }

        private static void drainEvents(Game game) {
                while (game.handleEvent()) {
                        // Drain all queued events
                }
        }

        private static void passAllCancelPriority(Game game) {
                while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && game.view().priorityPlayerId().isPresent()) {
                        UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
                        game.queue().push(Events.passCancelPriority(priorityPlayer));
                        drainEvents(game);
                }
        }

        private static UUID extIdFor(Fixture f, UUID playerId) {
                return f.alice().id().equals(playerId) ? f.aliceExtId() : f.bobExtId();
        }

        private static void passBothCombatImpulses(Fixture f, CombatView combat) {
                for (int i = 0; i < 2; i++) {
                        UUID holder = combat.impulsePlayerId().orElseThrow();
                        f.game().input().receive(extIdFor(f, holder), PassCombatImpulse.builder()
                                        .gameId(f.game().id())
                                        .playerId(holder)
                                        .build());
                        drainEvents(f.game());
                }
        }

        private static void playCombatCard(
                        Fixture f,
                        PlayerView player,
                        MinionView combatant,
                        View handCard,
                        String actionId) {
                f.game().input().receive(extIdFor(f, player.id()), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(player.id())
                                .actionId(actionId)
                                .subjectId(combatant.id())
                                .providerId(handCard.id())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());
        }

        @Test
        void bumsRushWithTornSignpostImmortalGrappleSkinOfSteelAndTasteOfVitae() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.POTENCE, DisciplineLevel.SUPERIOR,
                                Disciplines.CELERITY, DisciplineLevel.INFERIOR,
                                Disciplines.PRESENCE, DisciplineLevel.INFERIOR));
                MinionView aliceAlly = addVampire(f.game(), f.alice(), 5, 4, Map.of(
                                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 6, Map.of(
                                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR,
                                Disciplines.AUSPEX, DisciplineLevel.INFERIOR));

                View bumsRush = addHandCard(f.game(), f.alice(), "100266", 0);
                View tornSignpost = addHandCard(f.game(), f.alice(), "101993", 1);
                View immortalGrapple = addHandCard(f.game(), f.alice(), "100959", 2);
                View tasteOfVitae = addHandCard(f.game(), f.alice(), "101945", 3);

                View skinOfSteel = addHandCard(f.game(), f.bob(), "101792", 0);
                View bobDodge = addHandCard(f.game(), f.bob(), "100567", 1);

                // Choose Bum's Rush -> argument validator rejects targeting own ready minion,
                // accepts Bob's defender
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .actionId("100266")
                                .subjectId(aliceActor.id())
                                .providerId(bumsRush.id())
                                .build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(aliceAlly.id().toString())
                                .build());
                assertThatThrownBy(() -> drainEvents(f.game()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(f.game().view().currentGameAction()).isPresent().get()
                                .satisfies(ga -> {
                                        assertThat(ga.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                                        assertThat(ga.optionalId(Attributes.TARGET_MINION)).isEmpty();
                                });

                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(bobDefender.id().toString())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());

                ActionView rushAction = f.game().view().currentAction().orElseThrow();
                assertThat(rushAction.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);

                // Bob declines blocks -> unblocked resolution triggers resolveEnterCombatAction
                // -> opens combat
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());

                CombatView combat = f.game().view().currentCombat().orElseThrow();
                assertThat(rushAction.state()).isEqualTo(ActionState.IN_COMBAT);
                assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
                CombatEffectView bumsPress = combat.attachedEffects().stream()
                                .filter(e -> "100266:press".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();

                // Advance BEFORE_RANGE -> DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);

                // Alice plays Torn Signpost [POT] (+2 strength, COMBAT duration)
                playCombatCard(f, f.alice(), aliceActor, tornSignpost, "101993_2");
                assertThat(combat.effectiveStrength(aliceActor.id())).isEqualTo(3);

                // Bob passes impulse back to Alice, Alice plays Immortal Grapple [POT] (ROUND
                // duration)
                f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                playCombatCard(f, f.alice(), aliceActor, immortalGrapple, "100959_2");

                // Complete BEFORE_STRIKES -> CHOOSE_STRIKES
                f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

                // Verify Immortal Grapple restricts legal strike candidates strictly to
                // HAND_STRIKE at CLOSE range
                List<StrikeCandidate> bobLegal = combat.legalStrikeCandidates(bobDefender.id());
                assertThat(bobLegal).extracting(StrikeCandidate::kind).containsExactly(StrikeKind.HAND_STRIKE);

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE)
                                .build());
                drainEvents(f.game());

                // Dodge strike is forbidden under Immortal Grapple
                assertThatThrownBy(() -> {
                        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                        .gameId(f.game().id())
                                        .playerId(f.bob().id())
                                        .kind(StrikeKind.DODGE)
                                        .build());
                        drainEvents(f.game());
                }).isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(bobDodge.region()).isEqualTo(Region.HAND);

                // Bob hand-strikes back (1N vs Alice's 3N) -> opens DAMAGE_RESOLUTION
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .kind(StrikeKind.HAND_STRIKE)
                                .build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

                // Alice passes impulse to Bob; Bob plays Skin of Steel [FOR] (pays 1 blood -> 5
                // left)
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                playCombatCard(f, f.bob(), bobDefender, skinOfSteel, "101792_2");
                assertThat(bobDefender.blood()).isEqualTo(5);

                CombatEffectView skinEffect = combat.attachedEffects().stream()
                                .filter(e -> "101792_2".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                int bobPacketId = combat.pendingDamagePackets().stream()
                                .filter(p -> bobDefender.id().equals(p.targetMinionId()))
                                .findFirst()
                                .orElseThrow()
                                .packetId();

                // Alice passes impulse back to Bob, Bob prevents 2 of 3 damage using Skin of
                // Steel
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PreventDamage.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(skinEffect.id())
                                .grantId("prevent")
                                .packetId(bobPacketId)
                                .amount(2)
                                .build());
                drainEvents(f.game());

                // Pass both impulses to exit DAMAGE_RESOLUTION -> each mends 1 blood for
                // unprevented damage
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
                assertThat(aliceActor.blood()).isEqualTo(4); // 5 - 1 mended damage
                assertThat(bobDefender.blood()).isEqualTo(4); // 6 - 1 Skin of Steel cost - 1 mended remaining 1N damage
                assertThat(combat.bloodLostToDamageThisRound(bobDefender.id())).isEqualTo(1);
                assertThat(combat.bloodLostToDamageThisRound(aliceActor.id())).isEqualTo(1);

                // Pass GAIN_ADDITIONAL_STRIKE -> PRESS
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.PRESS);

                // Alice uses Bum's Rush carryover press to CONTINUE
                f.game().input().receive(f.aliceExtId(), DeclarePress.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .sourceId(bumsPress.id())
                                .grantId("press")
                                .direction(PressDirection.CONTINUE)
                                .build());
                drainEvents(f.game());
                assertThat(combat.pressContinues()).isTrue();

                // Bob and Alice pass to finish PRESS -> END_OF_ROUND
                f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);

                // Alice plays Taste of Vitae in END_OF_ROUND -> gains strictly Bob's blood lost
                // to damage (1, not 2!)
                assertThat(f.game().gameActionDefinitions().byId("101945").isUsable(f.game(), aliceActor)).isTrue();
                playCombatCard(f, f.alice(), aliceActor, tasteOfVitae, "101945");
                assertThat(aliceActor.blood()).isEqualTo(5); // 4 + 1 gained back

                // Bob and Alice pass END_OF_ROUND -> Round 2 starts!
                f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());

                assertThat(combat.round()).isEqualTo(2);
                assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
                // Torn Signpost (COMBAT) persists into Round 2; ROUND and exhausted UNTIL_USED
                // effects were cleaned up
                assertThat(combat.effectiveStrength(aliceActor.id())).isEqualTo(3);
                assertThat(combat.attachedEffects())
                                .extracting(CombatEffectView::definitionId)
                                .containsExactly("101993_2");
        }

        @Test
        void spiritsTouchCarryoverAndMagnumVsDodgeAcrossRounds() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 6, 5, Map.of());
                MinionView bobBlocker = addVampire(f.game(), f.bob(), 6, 5, Map.of(
                                Disciplines.AUSPEX, DisciplineLevel.SUPERIOR));

                // Equip .44 Magnum cleanly as an in-play equipment on Bob's vampire
                View magnumInHand = addHandCard(f.game(), f.bob(), "100001", 0);
                f.game().view().setActivePlayer(f.bob().id());
                f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .actionId("100001")
                                .subjectId(bobBlocker.id())
                                .providerId(magnumInHand.id())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), DeclineBlocks.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());

                assertThat(magnumInHand.region()).isEqualTo(Region.IN_PLAY);
                assertThat(f.bob().pool()).isEqualTo(18);
                assertThat(bobBlocker.attachedViews()).extracting(View::id).contains(magnumInHand.id());

                // Flip active turn to Alice; Bob unlocks blocker and prepares Spirit's Touch
                // [AUS]
                bobBlocker.set(Attributes.LOCKED, false);
                f.game().view().setActivePlayer(f.alice().id());
                f.game().view().setPhase(Phase.MINION);
                f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

                View spiritsTouch = addHandCard(f.game(), f.bob(), "101850", 0);
                View aliceDodge = addHandCard(f.game(), f.alice(), "100567", 0);

                // Alice hunts (+1 stealth, undirected)
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .actionId(StandardGameActions.HUNT)
                                .subjectId(aliceActor.id())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());

                // Alice passes impulse -> Bob declares block with bobBlocker
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .minionId(bobBlocker.id())
                                .build());
                drainEvents(f.game());

                ActionView huntAction = f.game().view().currentAction().orElseThrow();
                if (Optional.of(f.alice().id()).equals(huntAction.impulsePlayerId())) {
                        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                        .gameId(f.game().id()).playerId(f.alice().id()).build());
                        drainEvents(f.game());
                }
                assertThat(f.game().gameActionDefinitions().byId("101850_2").isUsable(f.game(), bobBlocker)).isTrue();
                f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .actionId("101850_2")
                                .subjectId(bobBlocker.id())
                                .providerId(spiritsTouch.id())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());
                assertThat(huntAction.intercept()).isEqualTo(1);

                // Pass impulses -> Alice accepts DeclareBlocked -> GameEventHandler opens
                // combat automatically
                if (Optional.of(f.alice().id()).equals(huntAction.impulsePlayerId())) {
                        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                                        .gameId(f.game().id()).playerId(f.alice().id()).build());
                } else {
                        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                        .gameId(f.game().id()).playerId(f.bob().id()).build());
                        drainEvents(f.game());
                        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                                        .gameId(f.game().id()).playerId(f.alice().id()).build());
                }
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                assertThat(huntAction.state()).isEqualTo(ActionState.IN_COMBAT);
                assertThat(huntAction.outcome()).contains(ActionOutcome.BLOCKED);
                CombatView combat = f.game().view().currentCombat().orElseThrow();

                CombatEffectView spiritsEffect = combat.attachedEffects().stream()
                                .filter(e -> "101850:maneuver".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                assertThat(spiritsEffect.subjectId()).contains(bobBlocker.id());

                // Round 1: BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);

                // Alice passes; Bob uses .44 Magnum's ONCE_PER_COMBAT maneuver to go to LONG
                // range
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(magnumInHand.id())
                                .grantId("100001:maneuver")
                                .targetRange(CombatRange.LONG)
                                .build());
                drainEvents(f.game());
                assertThat(combat.range()).isEqualTo(CombatRange.LONG);

                // Pass DETERMINE_RANGE -> BEFORE_STRIKES -> CHOOSE_STRIKES
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

                // Alice plays Dodge (100567) in CHOOSE_STRIKES, automatically declaring DODGE
                // against Bob's .44 Magnum shot
                playCombatCard(f, f.alice(), aliceActor, aliceDodge, "100567");
                assertThat(combat.actingDeclaredStrike()).isPresent();
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .kind(StrikeKind.WEAPON_STRIKE)
                                .weaponCardId(magnumInHand.id())
                                .build());
                drainEvents(f.game());

                // Dodge neutralized .44 Magnum 2N damage -> skipped DAMAGE_RESOLUTION directly
                // to GAIN_ADDITIONAL_STRIKE
                assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
                assertThat(aliceActor.blood()).isEqualTo(5);

                // Advance to Round 2 via press to verify Spirit's Touch persists across rounds
                combat.setPressContinues(true);
                passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> PRESS
                passBothCombatImpulses(f, combat); // PRESS -> END_OF_ROUND
                passBothCombatImpulses(f, combat); // END_OF_ROUND -> Round 2 BEFORE_RANGE

                assertThat(combat.round()).isEqualTo(2);
                assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
                assertThat(combat.attachedEffects())
                                .extracting(CombatEffectView::id)
                                .contains(spiritsEffect.id());

                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());

                // .44 Magnum's ONCE_PER_COMBAT maneuver is exhausted in Round 2
                assertThatThrownBy(() -> {
                        f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                                        .gameId(f.game().id())
                                        .playerId(f.bob().id())
                                        .sourceId(magnumInHand.id())
                                        .grantId("100001:maneuver")
                                        .targetRange(CombatRange.LONG)
                                        .build());
                        drainEvents(f.game());
                }).isInstanceOf(EngineInvalidArgumentException.class);

                // Spirit's Touch carryover (UNTIL_USED) still succeeds in Round 2 and
                // auto-cleans up on use
                f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(spiritsEffect.id())
                                .grantId("maneuver")
                                .targetRange(CombatRange.LONG)
                                .build());
                drainEvents(f.game());
                assertThat(combat.range()).isEqualTo(CombatRange.LONG);
                assertThat(f.game().views().anyMatch(v -> spiritsEffect.id().equals(v.id()))).isFalse();
        }

        @Test
        void murderOfCrowsBypassesDodgeBlurAdditionalStrikesAndMajestySuperiorUnlock() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 6, Map.of(
                                Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR,
                                Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 6, 5, Map.of(
                                Disciplines.PRESENCE, DisciplineLevel.SUPERIOR));

                // Employ real Murder of Crows [ANI] on Alice's vampire
                View crowsInHand = addHandCard(f.game(), f.alice(), "101254", 0);
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .actionId("101254_2")
                                .subjectId(aliceActor.id())
                                .providerId(crowsInHand.id())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());

                assertThat(crowsInHand.region()).isEqualTo(Region.IN_PLAY);
                assertThat(crowsInHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
                assertThat(aliceActor.blood()).isEqualTo(5);

                // Unlock Alice's vampire and enter combat with Bob's defender -> Murder of
                // Crows auto-attaches
                aliceActor.set(Attributes.LOCKED, false);
                View rushCard = addHandCard(f.game(), f.alice(), "100266", 0);
                View blurCard = addHandCard(f.game(), f.alice(), "100227", 1);
                View bobDodgeCard = addHandCard(f.game(), f.bob(), "100567", 0);
                View bobMajestyCard = addHandCard(f.game(), f.bob(), "101144", 1);

                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .actionId("100266")
                                .subjectId(aliceActor.id())
                                .providerId(rushCard.id())
                                .build());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(bobDefender.id().toString())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());

                CombatView combat = f.game().view().currentCombat().orElseThrow();
                assertThat(combat.attachedEffects())
                                .extracting(CombatEffectView::definitionId)
                                .contains("101254:strike");

                // Advance to CHOOSE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                // Pass 0: Alice hand-strikes; Bob plays Dodge and chooses DODGE
                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE)
                                .build());
                drainEvents(f.game());

                playCombatCard(f, f.bob(), bobDefender, bobDodgeCard, "100567");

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

                // Pass DAMAGE_RESOLUTION -> Bob loses 1 blood (5 -> 4), enters
                // GAIN_ADDITIONAL_STRIKE
                passBothCombatImpulses(f, combat);
                assertThat(bobDefender.blood()).isEqualTo(4);
                assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

                // Alice plays Blur [CEL] (pays 1 blood -> 4 left, adds +2 additional strikes)
                playCombatCard(f, f.alice(), aliceActor, blurCard, "100227_2");
                assertThat(aliceActor.blood()).isEqualTo(4);
                assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(2);

                // Pass GAIN_ADDITIONAL_STRIKE -> Strike Pass 1 (Alice strikes, Bob skipped ->
                // NONE)
                f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
                assertThat(combat.strikePass()).isEqualTo(1);
                assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
                assertThat(combat.declaredStrike(bobDefender.id())).isPresent()
                                .get().extracting(d -> d.kind()).isEqualTo(StrikeKind.NONE);

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE)
                                .build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                passBothCombatImpulses(f, combat); // Bob blood 4 -> 3
                assertThat(bobDefender.blood()).isEqualTo(3);

                // On Strike Pass 2, Bob (locked, granted an additional strike) plays Majesty
                // [PRE] -> ends combat & unlocks
                combat.addAdditionalStrikes(bobDefender.id(), 1);
                bobDefender.set(Attributes.LOCKED, true);
                passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> Strike Pass 2

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE)
                                .build());
                drainEvents(f.game());

                playCombatCard(f, f.bob(), bobDefender, bobMajestyCard, "101144_2");
                assertThat(bobDefender.blood()).isEqualTo(2);

                assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
                assertThat(combat.combatEndedByStrike()).isTrue();
                assertThat(bobDefender.isLocked()).isFalse();
                assertThat(aliceActor.blood()).isEqualTo(4); // Alice's hand strike was canceled by COMBAT_ENDS
                assertThat(bobDefender.blood()).isEqualTo(2);

                passBothCombatImpulses(f, combat); // END_OF_COMBAT finishes combat and cleans up suspended action
                assertThat(f.game().view().currentCombat()).isEmpty();
                assertThat(f.game().view().currentAction()).isEmpty();
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        }

        @Test
        void blockedActionCombatMidCombatJsonSerializationRoundtripAndAsyncTorpor() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
                MinionView bobBlocker = addVampire(f.game(), f.bob(), 6, 1, Map.of());
                View tornSignpost = addHandCard(f.game(), f.alice(), "101993", 0);

                // Alice declares bleed against Bob
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .actionId(StandardGameActions.BLEED)
                                .subjectId(aliceActor.id())
                                .build());
                drainEvents(f.game());
                passAllCancelPriority(f.game());

                // Bob blocks -> Alice declares blocked -> GameEventHandler automatically opens
                // combat
                f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobBlocker.id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());

                ActionView bleedAction = f.game().view().currentAction().orElseThrow();
                assertThat(bleedAction.state()).isEqualTo(ActionState.IN_COMBAT);
                assertThat(bleedAction.outcome()).contains(ActionOutcome.BLOCKED);
                CombatView combat = f.game().view().currentCombat().orElseThrow();
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_BEFORE_RANGE);

                // Advance to BEFORE_STRIKES, play Torn Signpost [POT] (+2 strength -> 3N), and
                // trade hand strikes
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                playCombatCard(f, f.alice(), aliceActor, tornSignpost, "101993_2");
                f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), PassCombatImpulse.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());

                // Pass DAMAGE_RESOLUTION: Bob mends 1 blood (0 left, 2 unmended) -> TORPOR
                // pending in END_OF_ROUND
                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
                assertThat(bobBlocker.region()).isEqualTo(Region.READY);
                assertThat(bobBlocker.goingToTorpor()).isTrue();
                assertThat(combat.bloodLostToDamageThisRound(bobBlocker.id())).isEqualTo(1);

                // Serialize entire game mid-combat to JSON and reconstruct cleanly
                String json = f.game().toJson();
                Game reloaded = new Game.Builder()
                                .environment(f.env())
                                .id(f.game().id())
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

                // Finish combat on reloaded game: END_OF_ROUND passes -> END_OF_COMBAT passes
                // -> async TORPOR & cleanup
                Fixture reloadedFixture = new Fixture(
                                f.env(),
                                reloaded,
                                reloaded.getView(f.alice().id(), PlayerView.class), f.aliceExtId(),
                                reloaded.getView(f.bob().id(), PlayerView.class), f.bobExtId());
                passBothCombatImpulses(reloadedFixture, reloadedCombat); // END_OF_ROUND -> END_OF_COMBAT
                assertThat(reloadedCombat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
                passBothCombatImpulses(reloadedFixture, reloadedCombat); // END_OF_COMBAT -> ChangeMinionRegionEvent +
                                                                         // cleanup

                assertThat(reloadedBlocker.region()).isEqualTo(Region.TORPOR);
                assertThat(reloadedBlocker.isLocked()).isTrue();
                assertThat(reloadedActor.blood()).isEqualTo(4);
                assertThat(reloaded.view().currentCombat()).isEmpty();
                assertThat(reloaded.view().currentAction()).isEmpty();
                assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        }

        @Test
        void maneuverFromWeaponOrCombatCardCommitsInitialStrikeAndForcesNoneWhenForbidden() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.ANIMALISM, DisciplineLevel.INFERIOR,
                                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of());
                Entity magnumE = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, f.bob().id())
                                .attribute(Attributes.CONTROLLER, f.bob().id())
                                .attribute(Attributes.CARD_ID, "100001")
                                .attribute(Attributes.REGION, Region.IN_PLAY)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.ATTACHED_TO, bobDefender.id())
                                .build();
                f.game().registerEntity(magnumE);
                View magnum = f.game().getView(magnumE.id());
                bobDefender.attachView(magnum);
                f.game().reconcile();

                View aidFromBats = addHandCard(f.game(), f.alice(), "100029", 0);
                addHandCard(f.game(), f.bob(), "100567", 0);
                View immortalGrapple = addHandCard(f.game(), f.alice(), "100959", 0);

                CombatView combat = CombatView.createStandalone(f.game(), aliceActor.id(), bobDefender.id());
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE

                // Alice plays Aid from Bats [ani] and uses its maneuver to go to LONG
                playCombatCard(f, f.alice(), aliceActor, aidFromBats, "100029");
                CombatEffectView aidEffect = combat.attachedEffects().stream()
                                .filter(e -> "100029".equals(e.cardId()))
                                .findFirst()
                                .orElseThrow();
                if (!f.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
                        f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                                        .gameId(f.game().id()).playerId(f.bob().id()).build());
                        drainEvents(f.game());
                }
                f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .sourceId(aidEffect.id())
                                .grantId("maneuver")
                                .targetRange(CombatRange.LONG)
                                .build());
                drainEvents(f.game());

                // Bob uses .44 Magnum's maneuver to go back to CLOSE
                f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(magnum.id())
                                .grantId("100001:maneuver")
                                .targetRange(CombatRange.CLOSE)
                                .build());
                drainEvents(f.game());

                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                // Before Immortal Grapple: Alice is committed to Aid from Bats; Bob is committed to .44 Magnum
                assertThat(combat.committedStrikeSource(aliceActor.id())).contains(aidEffect.id());
                assertThat(combat.committedStrikeSource(bobDefender.id())).contains(magnum.id());

                // Alice plays Immortal Grapple before strikes -> only HAND_STRIKE is allowed, forbidding both Aid from Bats and .44 Magnum!
                playCombatCard(f, f.alice(), aliceActor, immortalGrapple, "100959");
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                // Both Alice (Aid from Bats) and Bob (.44 Magnum) are committed to their maneuver sources,
                // which are now forbidden by Immortal Grapple -> neither can choose HAND_STRIKE, only NONE is legal!
                assertThat(combat.legalStrikeCandidates(aliceActor.id()))
                                .singleElement()
                                .satisfies(c -> assertThat(c.kind()).isEqualTo(StrikeKind.NONE));
                assertThatThrownBy(() -> {
                        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                        .gameId(f.game().id()).playerId(f.alice().id())
                                        .kind(StrikeKind.HAND_STRIKE).build());
                        drainEvents(f.game());
                }).isInstanceOf(EngineInvalidArgumentException.class);

                assertThat(combat.legalStrikeCandidates(bobDefender.id()))
                                .singleElement()
                                .satisfies(c -> assertThat(c.kind()).isEqualTo(StrikeKind.NONE));

                // Alice must declare NONE; Bob now has impulse in CHOOSE_STRIKES
                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.NONE)
                                .build());
                drainEvents(f.game());

                // Bob cannot play Dodge in CHOOSE_STRIKES because Bob is committed to .44 Magnum
                GameActionDefinition dodgeDef = f.env().cards().byId("100567").gameActions(f.game())
                                .findFirst().orElseThrow();
                assertThat(dodgeDef.isUsable(f.game(), bobDefender)).isFalse();
                // Bob cannot choose HAND_STRIKE either
                assertThatThrownBy(() -> {
                        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                        .gameId(f.game().id()).playerId(f.bob().id())
                                        .kind(StrikeKind.HAND_STRIKE).build());
                        drainEvents(f.game());
                }).isInstanceOf(EngineInvalidArgumentException.class);

                // Bob must declare NONE -> skips DAMAGE_RESOLUTION directly to GAIN_ADDITIONAL_STRIKE
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .kind(StrikeKind.NONE).build());
                drainEvents(f.game());
                assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

                // On an additional strike pass (strikePass == 1), pass-0 commitment no longer restricts strikes
                combat.addAdditionalStrikes(bobDefender.id(), 1);
                passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (pass 1)
                assertThat(combat.strikePass()).isEqualTo(1);
                assertThat(combat.legalStrikeCandidates(bobDefender.id()))
                                .extracting(StrikeCandidate::kind)
                                .contains(StrikeKind.HAND_STRIKE);
        }
}
