package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeCandidate;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * End-to-end integration tests for Combat Batch C1 cards in
 * {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerCombatBatchC1Test {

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
                return addVampire(game, controller, capacity, blood, null, disciplines);
        }

        private static MinionView addVampire(
                        Game game,
                        PlayerView controller,
                        int capacity,
                        int blood,
                        String clan,
                        Map<String, DisciplineLevel> disciplines) {
                Entity.Builder builder = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, controller.id())
                                .attribute(Attributes.CONTROLLER, controller.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.CAPACITY, capacity)
                                .attribute(Attributes.BLOOD, blood);
                if (clan != null) {
                        builder.attribute(Attributes.CLAN, clan);
                }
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

        private static CombatView startRushCombat(Fixture f, MinionView actor, MinionView defender, int handIndex) {
                View bumsRush = addHandCard(f.game(), f.alice(), "100266", handIndex);
                f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .actionId("100266")
                                .subjectId(actor.id())
                                .providerId(bumsRush.id())
                                .build());
                drainEvents(f.game());
                f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(defender.id().toString())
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
                return f.game().view().currentCombat().orElseThrow();
        }

        private static void passCombatImpulse(Fixture f, CombatView combat) {
                UUID holder = combat.impulsePlayerId().orElseThrow();
                f.game().input().receive(extIdFor(f, holder), PassCombatImpulse.builder()
                                .gameId(f.game().id())
                                .playerId(holder)
                                .build());
                drainEvents(f.game());
        }

        private static void passBothCombatImpulses(Fixture f, CombatView combat) {
                passCombatImpulse(f, combat);
                passCombatImpulse(f, combat);
        }

        private static void ensureImpulse(Fixture f, CombatView combat, UUID targetPlayerId) {
                if (!targetPlayerId.equals(combat.impulsePlayerId().orElse(null))) {
                        passCombatImpulse(f, combat);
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
        void bodyFlareDealsTwoAggravatedCloseOrRangedAtSuperior() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 6, Map.of(
                                Disciplines.PROTEAN, DisciplineLevel.INFERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 6, Map.of(
                                Disciplines.PROTEAN, DisciplineLevel.SUPERIOR));

                View aliceFlare = addHandCard(f.game(), f.alice(), "100230", 0);
                View bobFlare = addHandCard(f.game(), f.bob(), "100230", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                combat.setRange(CombatRange.LONG);
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                // At LONG range: [pro] Body Flare (only usable at CLOSE range) cannot be played
                // in CHOOSE_STRIKES
                assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, aliceFlare, "100230"))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(aliceActor.blood()).isEqualTo(6);

                // Alice declares NONE (no legal strike at LONG), passing impulse to Bob
                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.NONE).build());
                drainEvents(f.game());

                // Bob plays [PRO] Body Flare (costs 2 blood), which IS usable at LONG range for
                // 2R aggravated
                playCombatCard(f, f.bob(), bobDefender, bobFlare, "100230_2");
                assertThat(bobDefender.blood()).isEqualTo(4);

                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                passBothCombatImpulses(f, combat); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
                assertThat(aliceActor.blood()).isEqualTo(5); // 6 - 0 (invalid inf flare rejected) - 1 (2nd agg point
                                                             // burned 1 blood; 1st queued torpor)
                passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> PRESS
                passBothCombatImpulses(f, combat); // PRESS -> END_OF_ROUND completes and sends Alice to torpor
                assertThat(aliceActor.region()).isEqualTo(Region.TORPOR);
        }

        @Test
        void glancingBlowPreventsOneOpposingMinionDamageAndDelaysReplacementUntilUnlock() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 6, 5, Map.of(
                                Disciplines.POTENCE, DisciplineLevel.INFERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 6, 5, Map.of());

                View glancingBlow = addHandCard(f.game(), f.bob(), "100834", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());

                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                ensureImpulse(f, combat, f.bob().id());
                playCombatCard(f, f.bob(), bobDefender, glancingBlow, "100834");

                // Do not replace until your next unlock phase (hand size 7 minus 1 delayed
                // replacement = 6)
                assertThat(f.bob().hand()).hasSize(6);
                assertThat(f.bob().optionalString(Attributes.DELAYED_REPLACEMENTS)).isPresent()
                                .get().asString().contains(Phase.UNLOCK.name());

                CombatEffectView effect = combat.attachedEffects().stream()
                                .filter(e -> "100834".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                int packetId = combat.pendingDamagePackets().stream()
                                .filter(p -> bobDefender.id().equals(p.targetMinionId()))
                                .findFirst()
                                .orElseThrow()
                                .packetId();

                ensureImpulse(f, combat, f.bob().id());
                f.game().input().receive(f.bobExtId(), PreventDamage.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(effect.id())
                                .grantId("prevent")
                                .packetId(packetId)
                                .amount(1)
                                .build());
                drainEvents(f.game());

                passBothCombatImpulses(f, combat);
                assertThat(bobDefender.blood()).isEqualTo(5); // 1N hand strike completely prevented
        }

        @Test
        void pursuitGrantsManeuverAtInferiorAndLimitedAdditionalStrikeAtSuperior() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of(
                                Disciplines.CELERITY, DisciplineLevel.INFERIOR));

                View alicePursuit1 = addHandCard(f.game(), f.alice(), "101523", 0);
                View alicePursuit2 = addHandCard(f.game(), f.alice(), "101523", 1);
                View bobPursuit = addHandCard(f.game(), f.bob(), "101523", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 2);

                // Alice plays [CEL] Pursuit in BEFORE_RANGE -> gains 1 limited additional
                // strike
                playCombatCard(f, f.alice(), aliceActor, alicePursuit1, "101523_2");
                assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
                assertThat(combat.canGainLimitedAdditionalStrike(aliceActor.id())).isFalse();

                // A second limited additional strike in the same round is rejected
                ensureImpulse(f, combat, f.alice().id());
                assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, alicePursuit2, "101523_2"))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE

                // Bob plays [cel] Pursuit for a maneuver to LONG range
                ensureImpulse(f, combat, f.bob().id());
                playCombatCard(f, f.bob(), bobDefender, bobPursuit, "101523");
                CombatEffectView bobManeuver = combat.attachedEffects().stream()
                                .filter(e -> "101523".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                ensureImpulse(f, combat, f.bob().id());
                f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(bobManeuver.id())
                                .grantId("maneuver")
                                .targetRange(CombatRange.LONG)
                                .build());
                drainEvents(f.game());
                assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        }

        @Test
        void regoMotumPreventsTwoOrFourAndIsLimitedToOncePerRound() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 6, Map.of(
                                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));

                View tornSignpost = addHandCard(f.game(), f.alice(), "101993", 0);
                View rego1 = addHandCard(f.game(), f.bob(), "101588", 0);
                View rego2 = addHandCard(f.game(), f.bob(), "101588", 1);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                playCombatCard(f, f.alice(), aliceActor, tornSignpost, "101993_2"); // 3 strength
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());

                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                ensureImpulse(f, combat, f.bob().id());
                playCombatCard(f, f.bob(), bobDefender, rego1, "101588_2"); // [THA] prevents up to 4
                assertThat(bobDefender.blood()).isEqualTo(5);

                // Second Rego Motum in the same round is illegal
                ensureImpulse(f, combat, f.bob().id());
                assertThatThrownBy(() -> playCombatCard(f, f.bob(), bobDefender, rego2, "101588"))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                CombatEffectView effect = combat.attachedEffects().stream()
                                .filter(e -> "101588_2".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                int packetId = combat.pendingDamagePackets().stream()
                                .filter(p -> bobDefender.id().equals(p.targetMinionId()))
                                .findFirst()
                                .orElseThrow()
                                .packetId();

                f.game().input().receive(f.bobExtId(), PreventDamage.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(effect.id())
                                .grantId("prevent")
                                .packetId(packetId)
                                .amount(3)
                                .build());
                drainEvents(f.game());
                passBothCombatImpulses(f, combat);
                assertThat(bobDefender.blood()).isEqualTo(5);
        }

        @Test
        void sideStrikeDodgesAtInferiorAndGrantsLimitedAdditionalStrikeAtSuperior() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.CELERITY, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of(
                                Disciplines.CELERITY, DisciplineLevel.INFERIOR));

                View aliceSideStrike = addHandCard(f.game(), f.alice(), "101778", 0);
                View bobSideStrike = addHandCard(f.game(), f.bob(), "101778", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);

                // Alice plays [CEL] Side Strike in BEFORE_RANGE -> 1 limited additional strike
                playCombatCard(f, f.alice(), aliceActor, aliceSideStrike, "101778_2");
                assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);

                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                // Alice declares hand strike, passing impulse to Bob
                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());

                // Bob plays [cel] Side Strike as a dodge, automatically declaring DODGE and
                // resolving the pass
                playCombatCard(f, f.bob(), bobDefender, bobSideStrike, "101778");

                // Bob dodged Alice's hand strike and Alice enters GAIN_ADDITIONAL_STRIKE ->
                // strike pass 1
                assertThat(bobDefender.blood()).isEqualTo(5);
                assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
                assertThat(combat.strikePass()).isEqualTo(1);
        }

        @Test
        void slamDealsHandStrikePlusTwoAndOptionalCloseManeuverAtSuperior() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.POTENCE, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of());

                View aliceSlam = addHandCard(f.game(), f.alice(), "101798", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                combat.setRange(CombatRange.LONG);

                // Alice plays [POT] Slam (1 blood) and uses its CLOSE-only maneuver to move
                // LONG -> CLOSE
                playCombatCard(f, f.alice(), aliceActor, aliceSlam, "101798_2");
                assertThat(aliceActor.blood()).isEqualTo(4);
                CombatEffectView slamEffect = combat.attachedEffects().stream()
                                .filter(e -> "101798_2".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                ensureImpulse(f, combat, f.alice().id());
                f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.alice().id())
                                .sourceId(slamEffect.id())
                                .grantId("maneuver")
                                .targetRange(CombatRange.CLOSE)
                                .build());
                drainEvents(f.game());
                assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);

                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.HAND_STRIKE)
                                .sourceCardId(slamEffect.id())
                                .strikeDefinitionId("101798:sup")
                                .build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());

                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                passBothCombatImpulses(f, combat); // 1 strength + 2 = 3 normal damage
                assertThat(bobDefender.blood()).isEqualTo(2);
        }

        @Test
        void hungerOfMardukOnlyUsableBeforeRangeAndStealsBloodAtRanged() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 4, "Banu Haqim", Map.of(
                                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of());

                View hunger1 = addHandCard(f.game(), f.alice(), "102227", 0);
                View hunger2 = addHandCard(f.game(), f.alice(), "102227", 1);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 2);

                // Usable in BEFORE_RANGE
                playCombatCard(f, f.alice(), aliceActor, hunger1, "102227_2");
                CombatEffectView hungerEffect = combat.attachedEffects().stream()
                                .filter(e -> "102227:sup".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();

                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                combat.setRange(CombatRange.LONG);
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES

                // Not usable after BEFORE_RANGE
                ensureImpulse(f, combat, f.alice().id());
                assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, hunger2, "102227"))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.alice().id())
                                .kind(StrikeKind.SPECIAL)
                                .sourceCardId(hungerEffect.id())
                                .strikeDefinitionId("102227:sup")
                                .build());
                drainEvents(f.game());
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .kind(StrikeKind.NONE).build());
                drainEvents(f.game());

                // Steals 2 blood at LONG range
                assertThat(bobDefender.blood()).isEqualTo(3);
                assertThat(aliceActor.blood()).isEqualTo(6);
        }

        @Test
        void armsOfAhrimanGrantsLimitedAdditionalStrikeOrDodgeWithLimitedAdditionalStrike() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.OBLIVION, DisciplineLevel.SUPERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of(
                                Disciplines.OBLIVION, DisciplineLevel.INFERIOR));

                View aliceArms = addHandCard(f.game(), f.alice(), "102275", 0);
                View bobArms = addHandCard(f.game(), f.bob(), "102275", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);

                // Bob plays [obl] Arms of Ahriman in BEFORE_RANGE -> 1 limited additional
                // strike
                ensureImpulse(f, combat, f.bob().id());
                playCombatCard(f, f.bob(), bobDefender, bobArms, "102275");
                assertThat(combat.additionalStrikes(bobDefender.id())).isEqualTo(1);

                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
                passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
                passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

                // Alice plays [OBL] Arms of Ahriman in CHOOSE_STRIKES -> Dodge + 1 limited
                // additional strike
                ensureImpulse(f, combat, f.alice().id());
                playCombatCard(f, f.alice(), aliceActor, aliceArms, "102275_2");
                assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
                assertThat(combat.actingDeclaredStrike()).isPresent();
                f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                                .gameId(f.game().id()).playerId(f.bob().id())
                                .kind(StrikeKind.HAND_STRIKE).build());
                drainEvents(f.game());

                assertThat(aliceActor.blood()).isEqualTo(5); // Dodged Bob's hand strike
                assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
                passBothCombatImpulses(f, combat);
                assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
                assertThat(combat.strikePass()).isEqualTo(1);
        }

        @Test
        void shadowShiftGrantsLimitedAdditionalStrikeAtInferiorAndManeuverAtSuperior() {
                Fixture f = createStandardFixture();
                MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Map.of(
                                Disciplines.OBLIVION, DisciplineLevel.INFERIOR));
                MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Map.of(
                                Disciplines.OBLIVION, DisciplineLevel.SUPERIOR));

                View aliceShift = addHandCard(f.game(), f.alice(), "102305", 0);
                View bobShift = addHandCard(f.game(), f.bob(), "102305", 0);

                CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);

                // Alice plays [obl] Shadow Shift -> 1 limited additional strike
                playCombatCard(f, f.alice(), aliceActor, aliceShift, "102305");
                assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
                assertThat(combat.canGainLimitedAdditionalStrike(aliceActor.id())).isFalse();

                passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE

                // Bob plays [OBL] Shadow Shift -> Maneuver to LONG range
                ensureImpulse(f, combat, f.bob().id());
                playCombatCard(f, f.bob(), bobDefender, bobShift, "102305_2");
                CombatEffectView bobManeuver = combat.attachedEffects().stream()
                                .filter(e -> "102305_2".equals(e.definitionId()))
                                .findFirst()
                                .orElseThrow();
                ensureImpulse(f, combat, f.bob().id());
                f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                                .gameId(f.game().id())
                                .playerId(f.bob().id())
                                .sourceId(bobManeuver.id())
                                .grantId("maneuver")
                                .targetRange(CombatRange.LONG)
                                .build());
                drainEvents(f.game());
                assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        }
}
