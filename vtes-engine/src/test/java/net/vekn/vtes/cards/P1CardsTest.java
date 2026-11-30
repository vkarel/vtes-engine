package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Comprehensive unit and integration tests for all 18 Priority 1 (P1) cards
 * and the Bum's Rush carryover verification.
 */
class P1CardsTest {

        private record Table(
                        Environment env,
                        Game game,
                        PlayerView alice,
                        UUID aliceExt,
                        PlayerView bob,
                        UUID bobExt,
                        PlayerView charles,
                        UUID charlesExt) {
        }

        private Table createTable() {
                Cards cards = StandardCards.create();
                Environment env = Environment.builder()
                                .cards(cards)
                                .views(Views.instance())
                                .gameActionDefinitions(StandardGameActions.create(cards))
                                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                                .triggerDefinitions(StandardTriggers.create(cards))
                                .build();

                UUID gameId = UUID.randomUUID();
                UUID aliceExt = UUID.randomUUID();
                UUID bobExt = UUID.randomUUID();
                UUID charlesExt = UUID.randomUUID();

                Entity gameE = EntityUtils.createTestGame(gameId);
                Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
                Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
                Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
                aliceE.set(Attributes.POOL, "20");
                bobE.set(Attributes.POOL, "20");
                charlesE.set(Attributes.POOL, "20");
                aliceE.set(Attributes.HAND_SIZE, "7");
                bobE.set(Attributes.HAND_SIZE, "7");
                charlesE.set(Attributes.HAND_SIZE, "7");
                aliceE.set(Attributes.MASTER_ACTIONS, "1");
                bobE.set(Attributes.MASTER_ACTIONS, "1");
                charlesE.set(Attributes.MASTER_ACTIONS, "1");

                aliceE.set(Attributes.PREY, bobE.id().toString());
                aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
                bobE.set(Attributes.PREDATOR, aliceE.id().toString());
                bobE.set(Attributes.PREY, charlesE.id().toString());
                charlesE.set(Attributes.PREDATOR, bobE.id().toString());
                charlesE.set(Attributes.PREY, aliceE.id().toString());

                Game game = new Game.Builder()
                                .environment(env)
                                .id(gameId)
                                .entity(gameE)
                                .entity(aliceE)
                                .entity(bobE)
                                .entity(charlesE)
                                .build();
                game.reconcile();
                game.view().setActivePlayer(aliceE.id());
                game.view().setPriorityPlayer(aliceE.id());
                game.view().setPhase(Phase.MINION);
                game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

                return new Table(
                                env,
                                game,
                                game.getView(aliceE.id(), PlayerView.class),
                                aliceExt,
                                game.getView(bobE.id(), PlayerView.class),
                                bobExt,
                                game.getView(charlesE.id(), PlayerView.class),
                                charlesExt);
        }

        private MinionView addVampire(
                        Table t,
                        PlayerView owner,
                        int blood,
                        int capacity,
                        Map<String, DisciplineLevel> disciplines,
                        String clan,
                        Region region) {
                Entity.Builder builder = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, region)
                                .attribute(Attributes.BLOOD, blood)
                                .attribute(Attributes.CAPACITY, capacity)
                                .attribute(Attributes.STRENGTH, 1)
                                .attribute(Attributes.BLEED_AMOUNT, 1)
                                .attribute(Attributes.LOCKED, false);
                for (Map.Entry<String, DisciplineLevel> e : disciplines.entrySet()) {
                        builder.attribute(e.getKey(), e.getValue());
                }
                if (clan != null && !clan.isBlank()) {
                        builder.attribute(Attributes.CLAN, clan);
                }
                Entity entity = builder.build();
                t.game().registerEntity(entity);
                t.game().reconcile();
                return t.game().getView(entity.id(), MinionView.class);
        }

        private CardView addHandCard(Table t, PlayerView owner, String cardId) {
                Entity c = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, owner.hand().size())
                                .build();
                t.game().registerEntity(c);
                t.game().reconcile();
                return t.game().getView(c.id(), CardView.class);
        }

        private CardView addLibraryCard(Table t, PlayerView owner, String cardId) {
                Entity c = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.LIBRARY)
                                .attribute(Attributes.INDEX, owner.library().size())
                                .build();
                t.game().registerEntity(c);
                t.game().reconcile();
                return t.game().getView(c.id(), CardView.class);
        }

        private UUID extIdFor(Table t, UUID playerId) {
                if (t.alice().id().equals(playerId)) {
                        return t.aliceExt();
                }
                if (t.bob().id().equals(playerId)) {
                        return t.bobExt();
                }
                return t.charlesExt();
        }

        private void drainEvents(Game game) {
                while (game.handleEvent()) {
                        // Drain queue
                }
        }

        private void passAllCancelPriority(Game game) {
                while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && game.view().priorityPlayerId().isPresent()) {
                        UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
                        game.queue().push(Events.passCancelPriority(priorityPlayer));
                        drainEvents(game);
                }
        }

        private void send(Table t, PlayerView player, InboundGameMessage message) {
                t.game().input().receive(extIdFor(t, player.id()), message);
                drainEvents(t.game());
                passAllCancelPriority(t.game());
        }

        private void playCardAction(Table t, PlayerView player, CardView card, int actionIndex, View subject) {
                String actionId = card.card().gameActionIds().get(actionIndex);
                send(t, player, ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(player.id())
                                .actionId(actionId)
                                .providerId(card.id())
                                .subjectId(subject.id())
                                .build());
        }

        private void startAction(Table t, PlayerView player, MinionView actor, String stdActionId) {
                send(t, player, ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(player.id())
                                .actionId(stdActionId)
                                .subjectId(actor.id())
                                .build());
        }

        private void passAction(Table t, PlayerView player) {
                send(t, player, PassActionImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(player.id())
                                .build());
        }

        private void passCombat(Table t, PlayerView player) {
                send(t, player, PassCombatImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(player.id())
                                .build());
        }

        private void passCurrentCombatImpulse(Table t, CombatView combat) {
                UUID holderId = combat.impulsePlayerId().orElseThrow();
                PlayerView holder = t.game().getView(holderId, PlayerView.class);
                passCombat(t, holder);
        }

        private void advanceActionUnblocked(Table t) {
                for (int i = 0; i < 20; i++) {
                        var opt = t.game().view().currentAction();
                        if (opt.isEmpty()) {
                                return;
                        }
                        ActionView action = opt.get();
                        if (action.state() == ActionState.IN_COMBAT || action.state() == ActionState.POST_BLOCK) {
                                return;
                        }
                        UUID holderId = action.impulsePlayerId().orElseThrow();
                        PlayerView holder = t.game().getView(holderId, PlayerView.class);
                        if (action.state() == ActionState.SELECT_BLOCKERS && action.canPlayerDeclineBlocks(holderId)) {
                                send(t, holder, DeclineBlocks.builder().gameId(t.game().id()).playerId(holderId)
                                                .build());
                        } else {
                                passAction(t, holder);
                        }
                }
        }

        @Test
        void shouldImplementLostInCrowdsInferiorAndSuperior() {
                Table t = createTable();
                MinionView actor = addVampire(t, t.alice(), 5, 5,
                                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Nosferatu", Region.READY);
                MinionView blocker = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView card = addHandCard(t, t.alice(), "101125");

                startAction(t, t.alice(), actor, StandardGameActions.BLEED);
                passAction(t, t.alice()); // SELECT_BLOCKERS -> Bob
                send(t, t.bob(), DeclareBlock.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
                passAction(t, t.bob()); // BLOCK_ATTEMPT -> Alice

                ActionView action = t.game().view().currentAction().orElseThrow();
                assertThat(action.stealth()).isEqualTo(0);
                playCardAction(t, t.alice(), card, 1, actor); // [OBF] +2 stealth
                assertThat(action.stealth()).isEqualTo(2);

                advanceActionUnblocked(t);

                CardView card2 = addHandCard(t, t.alice(), "101125");
                MinionView actor2 = addVampire(t, t.alice(), 5, 5,
                                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR), "Nosferatu", Region.READY);
                MinionView blocker2 = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                startAction(t, t.alice(), actor2, StandardGameActions.BLEED);
                passAction(t, t.alice());
                send(t, t.bob(), DeclareBlock.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker2.id()).build());
                passAction(t, t.bob());

                ActionView action2 = t.game().view().currentAction().orElseThrow();
                playCardAction(t, t.alice(), card2, 0, actor2); // [obf] +1 stealth
                assertThat(action2.stealth()).isEqualTo(1);
        }

        @Test
        void shouldImplementCloakTheGatheringWithNonActingSuperiorVampire() {
                Table t = createTable();
                MinionView actor = addVampire(t, t.alice(), 5, 5,
                                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Malkavian", Region.READY);
                MinionView helper = addVampire(t, t.alice(), 5, 5,
                                Map.of(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR), "Malkavian", Region.READY);
                MinionView blocker = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView cloak = addHandCard(t, t.alice(), "100362");

                startAction(t, t.alice(), actor, StandardGameActions.BLEED);
                passAction(t, t.alice());
                send(t, t.bob(), DeclareBlock.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
                passAction(t, t.bob());
                ActionView action = t.game().view().currentAction().orElseThrow();

                var supDef = t.game().gameActionDefinitions().byId(cloak.card().gameActionIds().get(1));
                assertThat(supDef.isUsable(t.game(), actor)).isFalse();
                assertThat(supDef.isUsable(t.game(), helper)).isTrue();

                playCardAction(t, t.alice(), cloak, 1, helper);
                assertThat(action.stealth()).isEqualTo(1);
        }

        @Test
        void shouldImplementChangeOfTargetAndPreventRepeatActionThisTurn() {
                Table t = createTable();
                MinionView actor = addVampire(t, t.alice(), 5, 5, Map.of(), "Toreador", Region.READY);
                MinionView blocker = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView cot = addHandCard(t, t.alice(), "100323");

                startAction(t, t.alice(), actor, StandardGameActions.BLEED);
                passAction(t, t.alice()); // SELECT_BLOCKERS -> Bob
                send(t, t.bob(), DeclareBlock.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .minionId(blocker.id())
                                .build());
                passAction(t, t.bob()); // impulse to Alice in BLOCK_ATTEMPT

                playCardAction(t, t.alice(), cot, 0, actor);

                assertThat(t.game().view().currentAction()).isEmpty();
                assertThat(actor.isLocked()).isFalse();
                assertThat(blocker.isLocked()).isFalse();
                assertThat(t.bob().pool()).isEqualTo(20);

                var bleedDef = t.game().gameActionDefinitions().byId(StandardGameActions.BLEED);
                assertThat(bleedDef.isUsable(t.game(), actor)).isFalse();

                t.game().queue().push(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
                drainEvents(t.game());
                assertThat(bleedDef.isUsable(t.game(), actor)).isTrue();
        }

        @Test
        void shouldGrantAmbushManeuverAndBumsRushPressOnlyWhenUnblocked() {
                // 1. Unblocked Ambush grants 1 maneuver
                Table t1 = createTable();
                MinionView a1 = addVampire(t1, t1.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
                MinionView d1 = addVampire(t1, t1.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView ambush = addHandCard(t1, t1.alice(), "100046");

                playCardAction(t1, t1.alice(), ambush, 0, a1);
                send(t1, t1.alice(), ProvideGameActionArgument.builder()
                                .gameId(t1.game().id())
                                .playerId(t1.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(d1.id().toString())
                                .build());
                advanceActionUnblocked(t1);

                CombatView combat1 = t1.game().view().currentCombat().orElseThrow();
                while (combat1.step() == CombatStep.BEFORE_RANGE) {
                        passCurrentCombatImpulse(t1, combat1);
                }
                assertThat(combat1.availableManeuverGrants(a1.id())).isNotEmpty();
                send(t1, t1.alice(), DeclareManeuver.builder()
                                .gameId(t1.game().id())
                                .playerId(t1.alice().id())
                                .sourceId(combat1.availableManeuverGrants(a1.id()).getFirst().sourceId())
                                .grantId("maneuver")
                                .targetRange(CombatRange.LONG)
                                .build());
                assertThat(combat1.range()).isEqualTo(CombatRange.LONG);

                // 2. Blocked Ambush does NOT grant maneuver
                Table t2 = createTable();
                MinionView a2 = addVampire(t2, t2.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
                MinionView d2 = addVampire(t2, t2.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                MinionView blocker2 = addVampire(t2, t2.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView ambush2 = addHandCard(t2, t2.alice(), "100046");

                playCardAction(t2, t2.alice(), ambush2, 0, a2);
                send(t2, t2.alice(), ProvideGameActionArgument.builder()
                                .gameId(t2.game().id())
                                .playerId(t2.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(d2.id().toString())
                                .build());
                passAction(t2, t2.alice());
                send(t2, t2.bob(), DeclareBlock.builder()
                                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(blocker2.id()).build());
                passAction(t2, t2.bob());
                send(t2, t2.alice(), DeclareBlocked.builder()
                                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
                passAction(t2, t2.bob());

                CombatView combat2 = t2.game().view().currentCombat().orElseThrow();
                assertThat(combat2.availableManeuverGrants(a2.id())).isEmpty();

                // 3. Unblocked Bum's Rush grants press, blocked Bum's Rush does NOT
                Table t3 = createTable();
                MinionView a3 = addVampire(t3, t3.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
                MinionView d3 = addVampire(t3, t3.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView rush = addHandCard(t3, t3.alice(), "100266");

                playCardAction(t3, t3.alice(), rush, 0, a3);
                send(t3, t3.alice(), ProvideGameActionArgument.builder()
                                .gameId(t3.game().id())
                                .playerId(t3.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(d3.id().toString())
                                .build());
                advanceActionUnblocked(t3);

                CombatView combat3 = t3.game().view().currentCombat().orElseThrow();
                assertThat(combat3.attachedEffects())
                                .anyMatch(e -> "100266:press".equals(e.definitionId()));

                Table t4 = createTable();
                MinionView a4 = addVampire(t4, t4.alice(), 5, 5, Map.of(), "Nosferatu", Region.READY);
                MinionView d4 = addVampire(t4, t4.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                MinionView blocker4 = addVampire(t4, t4.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                CardView rush4 = addHandCard(t4, t4.alice(), "100266");

                playCardAction(t4, t4.alice(), rush4, 0, a4);
                send(t4, t4.alice(), ProvideGameActionArgument.builder()
                                .gameId(t4.game().id())
                                .playerId(t4.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(d4.id().toString())
                                .build());
                passAction(t4, t4.alice());
                send(t4, t4.bob(), DeclareBlock.builder()
                                .gameId(t4.game().id()).playerId(t4.bob().id()).minionId(blocker4.id()).build());
                passAction(t4, t4.bob());
                send(t4, t4.alice(), DeclareBlocked.builder()
                                .gameId(t4.game().id()).playerId(t4.alice().id()).build());
                passAction(t4, t4.bob());

                CombatView combat4 = t4.game().view().currentCombat().orElseThrow();
                assertThat(combat4.attachedEffects())
                                .noneMatch(e -> "100266:press".equals(e.definitionId()));
        }

        @Test
        void shouldImplementArmyOfRatsTriggerAndBurnAction() {
                Table t = createTable();
                MinionView actor = addVampire(t, t.alice(), 5, 5,
                                Map.of(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR), "Nosferatu", Region.READY);
                CardView rats = addHandCard(t, t.alice(), "100093");

                playCardAction(t, t.alice(), rats, 0, actor);
                ActionView action = t.game().view().currentAction().orElseThrow();
                assertThat(action.stealth()).isEqualTo(1);
                advanceActionUnblocked(t);

                assertThat(rats.isInPlay()).isTrue();

                // Mandatory trigger on controller's (Alice's) unlock phase burns 1 pool from
                // prey (Bob)
                t.game().queue().push(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
                drainEvents(t.game());
                assertThat(t.bob().pool()).isEqualTo(19);

                // Burn in-play Army of Rats via (D) action by Bob's minion
                MinionView bobMinion = addVampire(t, t.bob(), 5, 5, Map.of(), "Ventrue", Region.READY);
                t.game().view().setActivePlayer(t.bob().id());
                t.game().view().setPhase(Phase.MINION);
                t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

                send(t, t.bob(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .actionId("burn_in_play:100093")
                                .providerId(rats.id())
                                .subjectId(bobMinion.id())
                                .build());
                send(t, t.bob(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .argumentName(Attributes.TARGET_CARD)
                                .value(rats.id().toString())
                                .build());
                advanceActionUnblocked(t);

                assertThat(rats.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        }

        @Test
        void shouldImplementDominateKineBleedAndStealLocation() {
                Table t = createTable();
                MinionView actor = addVampire(t, t.alice(), 5, 5,
                                Map.of(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR), "Ventrue", Region.READY);
                CardView dk1 = addHandCard(t, t.alice(), "100573");

                playCardAction(t, t.alice(), dk1, 0, actor);
                ActionView action1 = t.game().view().currentAction().orElseThrow();
                assertThat(action1.stealth()).isEqualTo(1);
                advanceActionUnblocked(t);

                assertThat(actor.blood()).isEqualTo(3);
                assertThat(t.bob().pool()).isEqualTo(18);

                actor.set(Attributes.LOCKED, false);
                CardView barrens = addHandCard(t, t.bob(), "100135");
                barrens.moveTo(Region.IN_PLAY);
                t.bob().attachView(barrens);
                t.bob().reconcile();

                CardView dk2 = addHandCard(t, t.alice(), "100573");
                playCardAction(t, t.alice(), dk2, 1, actor);
                send(t, t.alice(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD)
                                .value(barrens.id().toString())
                                .build());
                advanceActionUnblocked(t);

                assertThat(actor.blood()).isEqualTo(1);
                assertThat(barrens.controllerId()).isEqualTo(t.alice().id());
                assertThat(barrens.isInPlay()).isTrue();
        }

        @Test
        void shouldImplementRollingWithThePunchesSoakTheftAndWeightedStickAndCarrionCrows() {
                Table t = createTable();
                MinionView aliceVamp = addVampire(t, t.alice(), 5, 6,
                                Map.of(
                                                Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR,
                                                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR),
                                "Ventrue", Region.READY);
                MinionView bobVamp = addVampire(t, t.bob(), 5, 6,
                                Map.of(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR), "Nosferatu", Region.READY);
                bobVamp.set(Attributes.STRENGTH, 3);

                CardView carrion = addHandCard(t, t.bob(), "100301");
                CardView rolling = addHandCard(t, t.alice(), "101649");
                CardView soak = addHandCard(t, t.alice(), "101817");
                CardView theft = addHandCard(t, t.alice(), "101966");
                CardView stick = addHandCard(t, t.bob(), "102169");

                assertThat(stick.card().isImplemented()).isTrue();
                assertThat(rolling.card().isImplemented()).isTrue();
                assertThat(soak.card().isImplemented()).isTrue();
                assertThat(theft.card().isImplemented()).isTrue();
                assertThat(carrion.card().isImplemented()).isTrue();

                CombatView combat = CombatView.builder(t.game())
                                .actingMinionId(aliceVamp.id())
                                .defendingMinionId(bobVamp.id())
                                .actingPlayerId(t.alice().id())
                                .defendingPlayerId(t.bob().id())
                                .step(CombatStep.BEFORE_RANGE)
                                .range(CombatRange.CLOSE)
                                .build();
                combat.setImpulsePlayer(t.alice().id());
                t.game().view().setCurrentCombat(combat.id());
                t.game().view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);

                passCombat(t, t.alice());
                playCardAction(t, t.bob(), carrion, 1, bobVamp);
                CardView carrion2 = addHandCard(t, t.bob(), "100301");
                var carrionDef = t.game().gameActionDefinitions().byId(carrion2.card().gameActionIds().get(1));
                assertThat(carrionDef.isUsable(t.game(), bobVamp)).isFalse();

                while (combat.step() == CombatStep.BEFORE_RANGE) {
                        passCurrentCombatImpulse(t, combat);
                }
                while (combat.step() == CombatStep.DETERMINE_RANGE) {
                        passCurrentCombatImpulse(t, combat);
                }

                if (t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
                        playCardAction(t, t.alice(), theft, 1, aliceVamp);
                        playCardAction(t, t.bob(), stick, 0, bobVamp);
                } else {
                        playCardAction(t, t.bob(), stick, 0, bobVamp);
                        playCardAction(t, t.alice(), theft, 1, aliceVamp);
                }
                while (combat.step() == CombatStep.BEFORE_STRIKES) {
                        passCurrentCombatImpulse(t, combat);
                }

                send(t, t.alice(), ChooseStrike.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .kind(StrikeKind.SPECIAL)
                                .sourceCardId(theft.id())
                                .strikeDefinitionId("101966:sup")
                                .build());
                send(t, t.bob(), ChooseStrike.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .kind(StrikeKind.WEAPON_STRIKE)
                                .weaponCardId(stick.id())
                                .strikeDefinitionId("102169:strike")
                                .build());

                assertThat(bobVamp.blood()).isEqualTo(3);
                assertThat(aliceVamp.blood()).isEqualTo(6);

                assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                assertThat(combat.pendingDamagePackets()).hasSize(2);

                playCardAction(t, t.alice(), rolling, 1, aliceVamp);
                var minionPacket = combat.pendingDamagePackets().stream()
                                .filter(p -> p.sourceKind() == DamageSourceKind.MINION)
                                .findFirst().orElseThrow();
                var cardPacket = combat.pendingDamagePackets().stream()
                                .filter(p -> p.sourceKind() == DamageSourceKind.CARD)
                                .findFirst().orElseThrow();

                UUID rollingEffId = combat.attachedEffects().stream()
                                .filter(e -> "101649".equals(e.optionalCardId().orElse(null)))
                                .findFirst().orElseThrow().id();

                assertThatThrownBy(() -> send(t, t.alice(), PreventDamage.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .packetId(cardPacket.packetId())
                                .sourceId(rollingEffId)
                                .grantId("prevent_all")
                                .amount(2)
                                .build())).isInstanceOf(EngineInvalidArgumentException.class);

                if (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
                        passCurrentCombatImpulse(t, combat);
                }
                send(t, t.alice(), PreventDamage.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .packetId(minionPacket.packetId())
                                .sourceId(rollingEffId)
                                .grantId("prevent_all")
                                .amount(4)
                                .build());

                if (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
                        passCurrentCombatImpulse(t, combat);
                }
                playCardAction(t, t.alice(), soak, 0, aliceVamp);
                if (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
                        passCurrentCombatImpulse(t, combat);
                }
                UUID soakEffId = combat.attachedEffects().stream()
                                .filter(e -> "101817".equals(e.optionalCardId().orElse(null)))
                                .findFirst().orElseThrow().id();
                send(t, t.alice(), PreventDamage.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .packetId(cardPacket.packetId())
                                .sourceId(soakEffId)
                                .grantId("prevent")
                                .amount(2)
                                .build());

                assertThat(aliceVamp.blood()).isEqualTo(6);
        }

        @Test
        void shouldImplementTheBarrensChantryAndFame() {
                Table t = createTable();
                t.game().view().setPhase(Phase.MASTER);
                t.game().view().setWindow(GameWindow.MASTER_PHASE);

                MinionView tremere = addVampire(t, t.alice(), 4, 5,
                                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR), "Tremere", Region.READY);
                MinionView torporTremere = addVampire(t, t.alice(), 2, 5,
                                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR), "Tremere", Region.TORPOR);
                CardView barrens = addHandCard(t, t.alice(), "100135");
                CardView handFodder = addHandCard(t, t.alice(), "101125");
                CardView libCard = addLibraryCard(t, t.alice(), "100362");

                playCardAction(t, t.alice(), barrens, 0, t.alice());
                assertThat(barrens.isInPlay()).isTrue();

                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId("100135:use")
                                .providerId(barrens.id())
                                .subjectId(t.alice().id())
                                .build());
                send(t, t.alice(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD)
                                .value(handFodder.id().toString())
                                .build());
                assertThat(barrens.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                assertThat(handFodder.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
                assertThat(libCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

                t.alice().set(Attributes.MASTER_ACTIONS, 1);
                CardView chantry = addHandCard(t, t.alice(), "100329");
                playCardAction(t, t.alice(), chantry, 0, t.alice());
                assertThat(chantry.isInPlay()).isTrue();

                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId("100329:use")
                                .providerId(chantry.id())
                                .subjectId(t.alice().id())
                                .build());
                send(t, t.alice(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(torporTremere.id().toString())
                                .build());
                assertThat(chantry.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                assertThat(t.alice().pool()).isEqualTo(19);
                assertThat(torporTremere.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.READY);

                t.alice().set(Attributes.MASTER_ACTIONS, 1);
                CardView fame = addHandCard(t, t.alice(), "100698");
                playCardAction(t, t.alice(), fame, 0, t.alice());
                send(t, t.alice(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(tremere.id().toString())
                                .build());
                assertThat(fame.isInPlay()).isTrue();

                t.game().queue().push(Events.changeMinionRegion(
                                tremere.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                drainEvents(t.game());
                assertThat(t.alice().pool()).isEqualTo(16);

                t.game().queue().push(Events.trigger(TriggerContext.phaseBegin(Phase.UNLOCK, t.alice().id())));
                drainEvents(t.game());
                assertThat(t.alice().pool()).isEqualTo(15);
        }

        @Test
        void shouldImplementGuardDogsInstinctiveReactionPrecognitionAndCatsGuidance() {
                Table t = createTable();
                MinionView charlesActor = addVampire(t, t.charles(), 5, 5, Map.of(), "Ventrue", Region.READY);
                charlesActor.set(Attributes.STEALTH, 2);
                MinionView aliceBlocker = addVampire(t, t.alice(), 5, 5,
                                Map.of(
                                                Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR,
                                                Disciplines.AUSPEX, DisciplineLevel.SUPERIOR),
                                "Nosferatu", Region.READY);
                aliceBlocker.set(Attributes.LOCKED, true);

                t.game().view().setActivePlayer(t.charles().id());
                t.game().view().setPriorityPlayer(t.charles().id());
                CardView guardDogs = addHandCard(t, t.alice(), "100863");
                CardView instinct = addHandCard(t, t.alice(), "100995");
                CardView precog = addHandCard(t, t.alice(), "101475");

                startAction(t, t.charles(), charlesActor, StandardGameActions.BLEED);
                passAction(t, t.charles()); // SELECT_BLOCKERS -> Alice

                playCardAction(t, t.alice(), guardDogs, 1, aliceBlocker);
                assertThat(aliceBlocker.isLocked()).isFalse();

                send(t, t.alice(), DeclareBlock.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .minionId(aliceBlocker.id())
                                .build());

                playCardAction(t, t.alice(), instinct, 1, aliceBlocker);
                playCardAction(t, t.alice(), precog, 1, aliceBlocker);

                ActionView action = t.game().view().currentAction().orElseThrow();
                assertThat(action.intercept()).isEqualTo(2);

                passAction(t, t.alice());
                send(t, t.charles(), DeclareBlocked.builder()
                                .gameId(t.game().id()).playerId(t.charles().id()).build());
                passAction(t, t.alice());

                CombatView combat = t.game().view().currentCombat().orElseThrow();
                assertThat(combat.attachedEffects().stream()
                                .filter(e -> "101475".equals(e.optionalCardId().orElse(null)))
                                .findFirst()).isPresent();
                while (combat.step() == CombatStep.BEFORE_RANGE) {
                        passCurrentCombatImpulse(t, combat);
                }
                assertThat(combat.availableManeuverGrants(aliceBlocker.id())).isNotEmpty();

                // 2. Cats' Guidance [ani] POST_BLOCK unlock window
                Table t2 = createTable();
                MinionView actor2 = addVampire(t2, t2.alice(), 5, 5, Map.of(), "Ventrue", Region.READY);
                MinionView blocker2 = addVampire(t2, t2.bob(), 5, 5,
                                Map.of(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR), "Nosferatu", Region.READY);
                CardView cats = addHandCard(t2, t2.bob(), "100308");

                startAction(t2, t2.alice(), actor2, StandardGameActions.BLEED);
                passAction(t2, t2.alice());
                send(t2, t2.bob(), DeclareBlock.builder()
                                .gameId(t2.game().id())
                                .playerId(t2.bob().id())
                                .minionId(blocker2.id())
                                .build());
                passAction(t2, t2.bob());
                send(t2, t2.alice(), DeclareBlocked.builder()
                                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
                passAction(t2, t2.bob());

                while (t2.game().view().currentCombat().isPresent()) {
                        CombatView c = t2.game().view().currentCombat().get();
                        if (c.step() == CombatStep.CHOOSE_STRIKES) {
                                break;
                        }
                        passCurrentCombatImpulse(t2, c);
                }
                send(t2, t2.alice(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.alice().id()).kind(StrikeKind.DODGE).build());
                send(t2, t2.bob(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.bob().id()).kind(StrikeKind.DODGE).build());
                while (t2.game().view().currentCombat().isPresent()
                                && t2.game().view().currentCombat().get().impulsePlayerId().isPresent()) {
                        passCurrentCombatImpulse(t2, t2.game().view().currentCombat().orElseThrow());
                }

                ActionView postAction = t2.game().view().currentAction().orElseThrow();
                assertThat(postAction.state()).isEqualTo(ActionState.POST_BLOCK);
                assertThat(blocker2.isLocked()).isTrue();

                playCardAction(t2, t2.bob(), cats, 0, blocker2);
                assertThat(blocker2.isLocked()).isFalse();

                passAction(t2, t2.bob());
                assertThat(t2.game().view().currentAction()).isEmpty();
                assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        }

        @Test
        void shouldManageWeightedWalkingStickCountersAndBurnRules() {
                // 1. Equip during combat -> IN_PLAY attached with 5 counters + serialized to UI
                Table t = createTable();
                MinionView aliceVamp = addVampire(t, t.alice(), 5, 6, Map.of(), "Ventrue", Region.READY);
                MinionView bobVamp = addVampire(t, t.bob(), 5, 6,
                                Map.of(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR), "Ventrue", Region.READY);
                CardView stick = addHandCard(t, t.alice(), "102169");
                CardView majesty = addHandCard(t, t.bob(), "101144");
                CardView dodge = addHandCard(t, t.bob(), "100567");
                CardView soak = addHandCard(t, t.bob(), "101817");

                CombatView combat = CombatView.builder(t.game())
                                .actingMinionId(aliceVamp.id())
                                .defendingMinionId(bobVamp.id())
                                .actingPlayerId(t.alice().id())
                                .defendingPlayerId(t.bob().id())
                                .step(CombatStep.BEFORE_RANGE)
                                .range(CombatRange.CLOSE)
                                .build();
                combat.setImpulsePlayer(t.alice().id());
                t.game().view().setCurrentCombat(combat.id());
                t.game().view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);

                playCardAction(t, t.alice(), stick, 0, aliceVamp);
                assertThat(stick.isInPlay()).isTrue();
                assertThat(stick.optionalId(Attributes.ATTACHED_TO)).contains(aliceVamp.id());
                assertThat(stick.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);

                var serialized = ClientStateSerializer.create().project(t.game(), t.alice().id());
                var stickEntity = serialized.entities().stream()
                                .filter(e -> stick.id().equals(e.id()))
                                .findFirst()
                                .orElseThrow();
                assertThat(stickEntity.evaluatedAttributes()).containsKey(Attributes.COUNTERS);
                assertThat(stickEntity.evaluatedAttributes().get(Attributes.COUNTERS).value()).isEqualTo("5");

                // Advance to CHOOSE_STRIKES: Bob plays Combat Ends (Majesty) -> 0 counters
                // removed
                while (combat.step() == CombatStep.BEFORE_RANGE
                                || combat.step() == CombatStep.DETERMINE_RANGE
                                || combat.step() == CombatStep.BEFORE_STRIKES) {
                        passCurrentCombatImpulse(t, combat);
                }
                send(t, t.alice(), ChooseStrike.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(stick.id())
                                .strikeDefinitionId("102169:strike").build());
                send(t, t.bob(), ChooseStrike.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .kind(StrikeKind.COMBAT_ENDS).sourceCardId(majesty.id())
                                .strikeDefinitionId("101144:sce").build());
                assertThat(stick.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);
                assertThat(stick.isInPlay()).isTrue();

                // 2. New combat where Bob plays Dodge -> 0 counters removed
                Table t2 = createTable();
                MinionView a2 = addVampire(t2, t2.alice(), 5, 6, Map.of(), "Ventrue", Region.READY);
                MinionView b2 = addVampire(t2, t2.bob(), 5, 6,
                                Map.of(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR), "Ventrue", Region.READY);
                CardView stick2 = addHandCard(t2, t2.alice(), "102169");
                CardView dodge2 = addHandCard(t2, t2.bob(), "100567");
                CardView soak2 = addHandCard(t2, t2.bob(), "101817");

                CombatView combat2 = CombatView.builder(t2.game())
                                .actingMinionId(a2.id()).defendingMinionId(b2.id())
                                .actingPlayerId(t2.alice().id()).defendingPlayerId(t2.bob().id())
                                .step(CombatStep.BEFORE_RANGE).range(CombatRange.CLOSE).build();
                combat2.setImpulsePlayer(t2.alice().id());
                t2.game().view().setCurrentCombat(combat2.id());
                t2.game().view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);

                playCardAction(t2, t2.alice(), stick2, 0, a2);
                while (combat2.step() == CombatStep.BEFORE_RANGE
                                || combat2.step() == CombatStep.DETERMINE_RANGE
                                || combat2.step() == CombatStep.BEFORE_STRIKES) {
                        passCurrentCombatImpulse(t2, combat2);
                }
                send(t2, t2.alice(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.alice().id())
                                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(stick2.id())
                                .strikeDefinitionId("102169:strike").build());
                send(t2, t2.bob(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.bob().id())
                                .kind(StrikeKind.DODGE).sourceCardId(dodge2.id())
                                .strikeDefinitionId("100567:dodge").build());
                assertThat(stick2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);

                // End combat 2 cleanly and start combat 3 with stick2 still attached (5
                // counters)
                while (t2.game().view().currentCombat().isPresent()
                                && t2.game().view().currentCombat().get().impulsePlayerId().isPresent()) {
                        passCurrentCombatImpulse(t2, t2.game().view().currentCombat().get());
                }

                CombatView combat3 = CombatView.builder(t2.game())
                                .actingMinionId(a2.id()).defendingMinionId(b2.id())
                                .actingPlayerId(t2.alice().id()).defendingPlayerId(t2.bob().id())
                                .step(CombatStep.CHOOSE_STRIKES).range(CombatRange.CLOSE).build();
                combat3.setImpulsePlayer(t2.alice().id());
                t2.game().view().setCurrentCombat(combat3.id());
                t2.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

                // Alice strikes (strength 1 -> 2 damage), Bob prevents all 2 with Soak -> 2
                // counters removed (5 -> 3)
                send(t2, t2.alice(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.alice().id())
                                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(stick2.id())
                                .strikeDefinitionId("102169:strike").build());
                send(t2, t2.bob(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.bob().id()).kind(StrikeKind.HAND_STRIKE).build());

                assertThat(combat3.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
                assertThat(stick2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

                if (!t2.bob().id().equals(combat3.impulsePlayerId().orElse(null))) {
                        passCurrentCombatImpulse(t2, combat3);
                }
                playCardAction(t2, t2.bob(), soak2, 0, b2);
                if (!t2.bob().id().equals(combat3.impulsePlayerId().orElse(null))) {
                        passCurrentCombatImpulse(t2, combat3);
                }
                var pkt = combat3.pendingDamagePackets().getFirst();
                UUID soakEffId = combat3.attachedEffects().stream()
                                .filter(e -> "101817".equals(e.optionalCardId().orElse(null)))
                                .findFirst().orElseThrow().id();
                send(t2, t2.bob(), PreventDamage.builder()
                                .gameId(t2.game().id()).playerId(t2.bob().id())
                                .packetId(pkt.packetId()).sourceId(soakEffId)
                                .grantId("prevent").amount(2).build());
                assertThat(stick2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
                assertThat(stick2.isInPlay()).isTrue();

                // 3. Combat 4 with strength 2 -> 3 damage reduces counters 3 -> 0 and burns
                // stick to ASH_HEAP
                while (t2.game().view().currentCombat().isPresent()
                                && t2.game().view().currentCombat().get().impulsePlayerId().isPresent()) {
                        passCurrentCombatImpulse(t2, t2.game().view().currentCombat().get());
                }
                a2.set(Attributes.STRENGTH, 2);
                CombatView combat4 = CombatView.builder(t2.game())
                                .actingMinionId(a2.id()).defendingMinionId(b2.id())
                                .actingPlayerId(t2.alice().id()).defendingPlayerId(t2.bob().id())
                                .step(CombatStep.CHOOSE_STRIKES).range(CombatRange.CLOSE).build();
                combat4.setImpulsePlayer(t2.alice().id());
                t2.game().view().setCurrentCombat(combat4.id());
                t2.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

                send(t2, t2.alice(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.alice().id())
                                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(stick2.id())
                                .strikeDefinitionId("102169:strike").build());
                send(t2, t2.bob(), ChooseStrike.builder()
                                .gameId(t2.game().id()).playerId(t2.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
                assertThat(stick2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
                assertThat(a2.attachedViews()).doesNotContain(stick2);

                // 4. State-based CheckGameStateEvent burns an in-play stick whose counters
                // reach 0
                CardView stick3 = addHandCard(t2, t2.alice(), "102169");
                stick3.set(Attributes.COUNTERS, 0);
                stick3.moveTo(Region.IN_PLAY);
                a2.attachView(stick3);
                t2.game().queue().push(Events.checkGameState());
                drainEvents(t2.game());
                assertThat(stick3.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
                assertThat(a2.attachedViews()).doesNotContain(stick3);
        }
}
