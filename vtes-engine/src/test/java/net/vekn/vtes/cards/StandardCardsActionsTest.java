package net.vekn.vtes.cards;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardCardsActionsTest {

        private record Table(
                        Environment env,
                        Game game,
                        GameActionDefinitions defs,
                        PlayerView alice,
                        UUID aliceExt,
                        PlayerView bob,
                        UUID bobExt,
                        PlayerView charles,
                        UUID charlesExt) {
        }

        private Table createTable() {
                Cards cards = StandardCards.create();
                GameActionDefinitions defs = StandardGameActions.create(cards);
                Environment env = Environment.builder()
                                .cards(cards)
                                .views(Views.instance())
                                .gameActionDefinitions(defs)
                                .build();

                UUID gameId = UUID.randomUUID();
                Entity gameE = EntityUtils.createTestGame(gameId);
                UUID aliceExt = UUID.randomUUID();
                UUID bobExt = UUID.randomUUID();
                UUID charlesExt = UUID.randomUUID();
                Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
                Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
                Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
                aliceE.set(Attributes.POOL, "20");
                bobE.set(Attributes.POOL, "20");
                charlesE.set(Attributes.POOL, "20");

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
                game.view().setPhase(Phase.MINION);
                game.handleAllEvents();
                game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

                return new Table(
                                env,
                                game,
                                defs,
                                game.getView(aliceE.id(), PlayerView.class),
                                aliceExt,
                                game.getView(bobE.id(), PlayerView.class),
                                bobExt,
                                game.getView(charlesE.id(), PlayerView.class),
                                charlesExt);
        }

        private static View addVampireInRegion(Game game, PlayerView owner, String cardId, Region region, int blood) {
                Entity e = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, region)
                                .attribute(Attributes.BLOOD, blood)
                                .build();
                game.registerEntity(e);
                owner.reconcile();
                return game.getView(e.id());
        }

        private static View addUncontrolledVampire(Game game, PlayerView owner, String cardId, int blood) {
                Entity e = Entity.builder()
                                .type(EntityType.UNCONTROLLED)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.BLOOD, blood)
                                .build();
                game.registerEntity(e);
                owner.reconcile();
                return game.getView(e.id());
        }

        private static Entity addCardToHand(Game game, PlayerView owner, String cardId, int index) {
                Entity card = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, index)
                                .build();
                game.registerEntity(card);
                owner.reconcile();
                return card;
        }

        private static void passAllCancelPriority(Game game) {
                while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && game.view().priorityPlayerId().isPresent()) {
                        UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
                        game.queue().push(Events.passCancelPriority(priorityPlayerId));
                        game.handleEvent();
                }
        }

        private static void drainQueue(Game game) {
                while (game.handleEvent()) {
                        // drain
                }
        }

        private static void drainUntilCancelWindow(Game game) {
                while (game.handleEvent() && game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                        // advance until cancel window opens
                }
        }

        private static ActionView startTargetedPlayerAction(
                        Table t,
                        View actor,
                        String actionDefId,
                        Entity cardEntity,
                        UUID targetPlayerId) {
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId(actionDefId)
                                .providerId(cardEntity.id())
                                .subjectId(actor.id())
                                .build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_PLAYER)
                                .value(targetPlayerId.toString())
                                .build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());
                return t.game().view().currentAction().orElseThrow();
        }

        private static ActionView startPreyBleedCardAction(
                        Table t,
                        View actor,
                        String actionDefId,
                        Entity cardEntity) {
                ActionView action = startNoArgAction(t, actor, actionDefId, cardEntity);
                assertThat(action.targetPlayerId()).contains(t.bob().id());
                return action;
        }

        private static ActionView startTargetCardAction(
                        Table t,
                        View actor,
                        String actionDefId,
                        Entity cardEntity,
                        UUID targetCardId) {
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId(actionDefId)
                                .providerId(cardEntity.id())
                                .subjectId(actor.id())
                                .build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD)
                                .value(targetCardId.toString())
                                .build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());
                return t.game().view().currentAction().orElseThrow();
        }

        private static ActionView startNoArgAction(
                        Table t,
                        View actor,
                        String actionDefId,
                        Entity cardEntity) {
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId(actionDefId)
                                .providerId(cardEntity.id())
                                .subjectId(actor.id())
                                .build());
                passAllCancelPriority(t.game());
                drainQueue(t.game());
                return t.game().view().currentAction().orElseThrow();
        }

        private static void passImpulseForCurrentHolder(Game game, Table t) {
                UUID impulse = game.view().currentAction()
                                .flatMap(ActionView::impulsePlayerId)
                                .orElseThrow();
                UUID extId = impulse.equals(t.alice().id()) ? t.aliceExt()
                                : impulse.equals(t.bob().id()) ? t.bobExt() : t.charlesExt();
                game.input().receive(extId, PassActionImpulse.builder()
                                .gameId(game.id()).playerId(impulse).build());
                drainQueue(game);
        }

        private static void resolveUnblockedSingleDefender(Table t, PlayerView defender, UUID defenderExt) {
                while (t.game().view().currentAction().isPresent()) {
                        ActionView action = t.game().view().currentAction().orElseThrow();
                        if (action.state() == ActionState.SELECT_BLOCKERS
                                        && Optional.of(defender.id()).equals(action.currentBlockingPlayerId())
                                        && Optional.of(defender.id()).equals(action.impulsePlayerId())) {
                                t.game().input().receive(defenderExt, DeclineBlocks.builder()
                                                .gameId(t.game().id())
                                                .playerId(defender.id())
                                                .build());
                                drainQueue(t.game());
                        } else {
                                passImpulseForCurrentHolder(t.game(), t);
                        }
                }
        }

        private static void enterBlocksDeclinedBobImpulse(Table t) {
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .build());
                drainQueue(t.game());
                while (t.game().view().currentAction()
                                .map(a -> a.state() == ActionState.SELECT_BLOCKERS)
                                .orElse(false)) {
                        passImpulseForCurrentHolder(t.game(), t);
                }
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .build());
                drainQueue(t.game());
        }

        private static void playBobReactionNoArgs(Table t, View reactor, String actionDefId, Entity cardEntity) {
                t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .actionId(actionDefId)
                                .providerId(cardEntity.id())
                                .subjectId(reactor.id())
                                .build());
                passAllCancelPriority(t.game());
                drainQueue(t.game());
        }

        private static void blockWithBobAndDeclareBlocked(Table t, View blocker) {
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .minionId(blocker.id())
                                .build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .build());
                drainQueue(t.game());
                t.game().input().receive(t.aliceExt(), DeclareBlocked.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                                .gameId(t.game().id())
                                .playerId(t.bob().id())
                                .build());
                drainQueue(t.game());
                finishCombatNoDamage(t.game());
        }

        @Test
        void shouldResolveBleedCardsWithLiveBonusesAndConditionalRewards() {
                Table t = createTable();
                // Madison (cap 6, DOM FOR PRE, Camarilla, zero innate bleed bonus)
                View madison = addVampireInRegion(t.game(), t.alice(), "201557", Region.READY, 6);
                // Alan Sovereign (cap 6, pre dom AUS, zero innate bleed bonus)
                View alan = addVampireInRegion(t.game(), t.alice(), "200040", Region.READY, 6);
                // Accorri Giovanni (cap 6, DOM nec, no pre)
                View accorri = addVampireInRegion(t.game(), t.alice(), "200010", Region.READY, 6);
                // Aaron Duggan (cap 2, no cap 5)
                View aaron = addVampireInRegion(t.game(), t.alice(), "200003", Region.READY, 2);

                Entity compHacking = addCardToHand(t.game(), t.alice(), "100390", 0);
                Entity intimidationInf = addCardToHand(t.game(), t.alice(), "100999", 1);
                Entity intimidationSup = addCardToHand(t.game(), t.alice(), "100999", 2);
                Entity socialInf = addCardToHand(t.game(), t.alice(), "101819", 3);
                Entity socialSup = addCardToHand(t.game(), t.alice(), "101819", 4);
                Entity legalInf = addCardToHand(t.game(), t.alice(), "101089", 5);
                Entity legalSup = addCardToHand(t.game(), t.alice(), "101089", 6);
                Entity forgeryCard = addCardToHand(t.game(), t.alice(), "100768", 7);
                Entity governInf = addCardToHand(t.game(), t.alice(), "100845", 8);
                Entity enchantInf = addCardToHand(t.game(), t.alice(), "100640", 9);
                Entity scoutingInf = addCardToHand(t.game(), t.alice(), "101698", 10);
                Entity publicInf = addCardToHand(t.game(), t.alice(), "101513", 11);
                Entity mediaInf = addCardToHand(t.game(), t.alice(), "101193", 12);

                // Assignability sanity: Aaron (cap 2) cannot play Forgery (cap >= 5)
                assertThat(t.defs().byId("100768").isAssignable(t.game(), aaron)).isFalse();
                assertThat(t.defs().byId("100768").isAssignable(t.game(), accorri)).isTrue();

                // 1. Computer Hacking (100390, +1 bleed -> 2)
                ActionView a1 = startPreyBleedCardAction(t, aaron, "100390", compHacking);
                assertThat(a1.actionKind()).isEqualTo(ActionKind.BLEED);
                assertThat(a1.isDirected()).isTrue();
                assertThat(a1.bleedAmount()).isEqualTo(2);
                assertThat(aaron.optionalBoolean(Attributes.LOCKED, false)).isTrue();
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(18);
                assertThat(t.game().getView(compHacking.id()).region()).isEqualTo(Region.ASH_HEAP);

                // 2. Intimidation [pre] (+1 -> 2) and [PRE] (+2 -> 3)
                ActionView a2 = startPreyBleedCardAction(t, alan, "100999", intimidationInf);
                assertThat(a2.bleedAmount()).isEqualTo(2);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(16);

                ActionView a3 = startPreyBleedCardAction(t, madison, "100999_2", intimidationSup);
                assertThat(a3.bleedAmount()).isEqualTo(3);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(13);

                // 3. Social Charm [pre] (+1 -> 2, no pool) and [PRE] (+1 -> 2, +1 pool to
                // Alice)
                alan.set(Attributes.LOCKED, false);
                ActionView a4 = startPreyBleedCardAction(t, alan, "101819", socialInf);
                assertThat(a4.bleedAmount()).isEqualTo(2);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(11);
                assertThat(t.alice().pool()).isEqualTo(20);

                madison.set(Attributes.LOCKED, false);
                ActionView a5 = startPreyBleedCardAction(t, madison, "101819_2", socialSup);
                assertThat(a5.bleedAmount()).isEqualTo(2);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(9);
                assertThat(t.alice().pool()).isEqualTo(21);

                // 4. Legal Manipulations [pre] (1 blood cost on success, +2 -> 3) & [PRE] (+2
                // -> 3, +1 pool)
                alan.set(Attributes.LOCKED, false);
                ActionView a6 = startPreyBleedCardAction(t, alan, "101089", legalInf);
                assertThat(a6.bleedAmount()).isEqualTo(3);
                assertThat(alan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // cost paid on success only
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(alan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(t.bob().pool()).isEqualTo(6);
                assertThat(t.alice().pool()).isEqualTo(21);

                madison.set(Attributes.LOCKED, false);
                ActionView a7 = startPreyBleedCardAction(t, madison, "101089_2", legalSup);
                assertThat(a7.bleedAmount()).isEqualTo(3);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(t.bob().pool()).isEqualTo(3);
                assertThat(t.alice().pool()).isEqualTo(22);

                // 5. Forgery (bleed 1, actor gains 1 blood on success)
                accorri.set(Attributes.LOCKED, false);
                ActionView a8 = startPreyBleedCardAction(t, accorri, "100768", forgeryCard);
                assertThat(a8.bleedAmount()).isEqualTo(1);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(2);
                assertThat(accorri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);

                // Reset Bob pool for inferior bleed checks on Govern, Enchant Kindred, Scouting
                // Mission, Public Trust, Media Influence
                t.bob().set(Attributes.POOL, 20);
                alan.set(Attributes.LOCKED, false);
                madison.set(Attributes.LOCKED, false);
                accorri.set(Attributes.LOCKED, false);

                ActionView a9 = startPreyBleedCardAction(t, alan, "100845", governInf);
                assertThat(a9.bleedAmount()).isEqualTo(3);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(17);
                assertThat(alan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

                alan.set(Attributes.LOCKED, false);
                ActionView a10 = startPreyBleedCardAction(t, alan, "100640", enchantInf);
                assertThat(a10.bleedAmount()).isEqualTo(2);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(15);

                alan.set(Attributes.LOCKED, false);
                ActionView a11 = startPreyBleedCardAction(t, alan, "101698", scoutingInf);
                assertThat(a11.bleedAmount()).isEqualTo(2);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(13);

                alan.set(Attributes.LOCKED, false);
                ActionView a12 = startPreyBleedCardAction(t, alan, "101513", publicInf);
                assertThat(a12.bleedAmount()).isEqualTo(3);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(10);
                assertThat(alan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

                alan.set(Attributes.LOCKED, false);
                ActionView a13 = startPreyBleedCardAction(t, alan, "101193", mediaInf);
                assertThat(a13.bleedAmount()).isEqualTo(3);
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(7);
                assertThat(alan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        @Test
        void shouldSuppressZeroBleedRewardsAndSkipBloodCostWhenBlocked() {
                Table t = createTable();
                View madison = addVampireInRegion(t.game(), t.alice(), "201557", Region.READY, 6);
                View apache = addVampireInRegion(t.game(), t.alice(), "200122", Region.READY, 5);
                View abaddon = addVampireInRegion(t.game(), t.bob(), "201663", Region.READY, 8);
                View aliceUnc = addUncontrolledVampire(t.game(), t.alice(), "200003", 0);

                Entity socialSup = addCardToHand(t.game(), t.alice(), "101819", 0);
                Entity kindredInf = addCardToHand(t.game(), t.alice(), "101055", 1);
                Entity forgeryCard = addCardToHand(t.game(), t.alice(), "100768", 2);
                Entity publicSup = addCardToHand(t.game(), t.alice(), "101513", 3);
                Entity legalSup = addCardToHand(t.game(), t.alice(), "101089", 4);
                Entity governInf = addCardToHand(t.game(), t.alice(), "100845", 5);
                Entity mediaInf = addCardToHand(t.game(), t.alice(), "101193", 6);

                Entity counter1 = addCardToHand(t.game(), t.bob(), "101948", 0);
                Entity counter2 = addCardToHand(t.game(), t.bob(), "101948", 1);
                Entity counter3 = addCardToHand(t.game(), t.bob(), "101948", 2);
                Entity counter4 = addCardToHand(t.game(), t.bob(), "101948", 3);
                Entity bannerCard = addCardToHand(t.game(), t.bob(), "100132", 4);

                // 1. Social Charm [PRE] (+1 -> 2) reduced to 0 by Telepathic Counter [AUS] (-2)
                ActionView a1 = startPreyBleedCardAction(t, madison, "101819_2", socialSup);
                enterBlocksDeclinedBobImpulse(t);
                playBobReactionNoArgs(t, abaddon, "101948_2", counter1);
                assertThat(a1.bleedAmount()).isZero();
                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }
                assertThat(t.bob().pool()).isEqualTo(20);
                assertThat(t.alice().pool()).isEqualTo(20); // No 1 pool gained on 0 bleed

                // 2. Kindred Spirits [dem] (1 bleed) reduced to 0 -> no 1 pool gained
                ActionView a2 = startTargetedPlayerAction(t, apache, "101055", kindredInf, t.bob().id());
                enterBlocksDeclinedBobImpulse(t);
                playBobReactionNoArgs(t, abaddon, "101948_2", counter2);
                assertThat(a2.bleedAmount()).isZero();
                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }
                assertThat(t.bob().pool()).isEqualTo(20);
                assertThat(t.alice().pool()).isEqualTo(20);

                // 3. Forgery (1 bleed) reduced to 0 -> no 1 blood gained
                madison.set(Attributes.LOCKED, false);
                ActionView a3 = startPreyBleedCardAction(t, madison, "100768", forgeryCard);
                enterBlocksDeclinedBobImpulse(t);
                playBobReactionNoArgs(t, abaddon, "101948_2", counter3);
                assertThat(a3.bleedAmount()).isZero();
                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }
                assertThat(t.bob().pool()).isEqualTo(20);
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);

                // 4. Public Trust [PRE] (3 bleed) reduced to 0 (-2 Telepathic Counter [AUS], -1
                // Banner vs Camarilla Madison):
                // 1 blood cost IS paid (bleed succeeded at 0!), but NO uncontrolled blood is
                // added (< 1 bleed)
                madison.set(Attributes.LOCKED, false);
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101513_2").providerId(publicSup.id()).subjectId(madison.id()).build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(aliceUnc.id().toString()).build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                enterBlocksDeclinedBobImpulse(t);
                playBobReactionNoArgs(t, abaddon, "101948_2", counter4);
                playBobReactionNoArgs(t, abaddon, "100132", bannerCard);
                assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isZero();
                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }
                assertThat(t.bob().pool()).isEqualTo(20);
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(aliceUnc.optionalInteger(Attributes.BLOOD, 0)).isZero();

                // 5. Blocked blood-cost actions pay ZERO blood and still go to ASH_HEAP
                madison.set(Attributes.LOCKED, false);
                abaddon.set(Attributes.LOCKED, false);
                startPreyBleedCardAction(t, madison, "101089_2", legalSup);
                blockWithBobAndDeclareBlocked(t, abaddon);
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(t.game().getView(legalSup.id()).region()).isEqualTo(Region.ASH_HEAP);

                madison.set(Attributes.LOCKED, false);
                abaddon.set(Attributes.LOCKED, false);
                startPreyBleedCardAction(t, madison, "100845", governInf);
                blockWithBobAndDeclareBlocked(t, abaddon);
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(t.game().getView(governInf.id()).region()).isEqualTo(Region.ASH_HEAP);

                madison.set(Attributes.LOCKED, false);
                abaddon.set(Attributes.LOCKED, false);
                startPreyBleedCardAction(t, madison, "101193", mediaInf);
                blockWithBobAndDeclareBlocked(t, abaddon);
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(t.game().getView(mediaInf.id()).region()).isEqualTo(Region.ASH_HEAP);
        }

        @Test
        void shouldAllowKindredSpiritsCrossTableBleedWhileStandardBleedTargetsPreyOnly() {
                Table t = createTable();
                View apache = addVampireInRegion(t.game(), t.alice(), "200122", Region.READY, 5);
                Entity kindredInf = addCardToHand(t.game(), t.alice(), "101055", 0);
                Entity kindredSup = addCardToHand(t.game(), t.alice(), "101055", 1);
                Entity hackingCard = addCardToHand(t.game(), t.alice(), "100390", 2);

                // Computer Hacking skips GATHERING_ARGUMENTS, enters CANCEL_WINDOW directly, and targets prey (Bob)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100390").providerId(hackingCard.id()).subjectId(apache.id()).build());
                GameActionView hackingGa = t.game().view().currentGameAction().orElseThrow();
                assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(hackingGa.argumentPromptSpec()).isEmpty();
                passAllCancelPriority(t.game());
                drainQueue(t.game());
                ActionView hackingAct = t.game().view().currentAction().orElseThrow();
                assertThat(hackingAct.targetPlayerId()).contains(t.bob().id());
                assertThat(hackingAct.blockingOrder()).containsExactly(t.bob().id());
                resolveUnblockedSingleDefender(t, t.bob(), t.bobExt());
                assertThat(t.bob().pool()).isEqualTo(18);
                apache.set(Attributes.LOCKED, false);

                // Kindred Spirits [dem] exposes EntityChoiceSpec for all opponents, rejects self (Alice), accepts Charles (predator)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101055").providerId(kindredInf.id()).subjectId(apache.id()).build());
                GameActionView kindredGa = t.game().view().currentGameAction().orElseThrow();
                assertThat(kindredGa.argumentPromptSpec()).isPresent();
                net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec spec =
                        (net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec) kindredGa.argumentPromptSpec().orElseThrow();
                assertThat(spec.entityTypes()).containsExactly(EntityType.PLAYER);
                assertThat(spec.candidateIds()).containsExactlyInAnyOrder(t.bob().id(), t.charles().id());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_PLAYER).value(t.alice().id().toString()).build());
                assertThatThrownBy(() -> drainQueue(t.game()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(t.game().view().currentAction()).isEmpty(); // self rejected

                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_PLAYER).value(t.charles().id().toString()).build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView a1 = t.game().view().currentAction().orElseThrow();
                assertThat(a1.targetPlayerId()).contains(t.charles().id());
                assertThat(a1.blockingOrder()).containsExactly(t.charles().id());
                assertThat(a1.bleedAmount()).isEqualTo(1);
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());
                assertThat(t.charles().pool()).isEqualTo(19);
                assertThat(t.alice().pool()).isEqualTo(21);

                // Kindred Spirits [DEM] (+1 bleed -> 2) bleeding Charles + gaining 1 pool
                apache.set(Attributes.LOCKED, false);
                ActionView a2 = startTargetedPlayerAction(t, apache, "101055_2", kindredSup, t.charles().id());
                assertThat(a2.bleedAmount()).isEqualTo(2);
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());
                assertThat(t.charles().pool()).isEqualTo(17);
                assertThat(t.alice().pool()).isEqualTo(22);
        }

        @Test
        void shouldResolveUncontrolledBloodActionsWithCapacityClanAndBlockingRules() {
                Table t = createTable();
                // Actors
                View madison = addVampireInRegion(t.game(), t.alice(), "201557", Region.READY, 6); // cap 6 DOM PRE
                View alan = addVampireInRegion(t.game(), t.alice(), "200040", Region.READY, 6); // cap 6 DOM pre
                View badger = addVampireInRegion(t.game(), t.alice(), "200159", Region.READY, 6); // cap 6 Gangrel
                View bobBlocker = addVampireInRegion(t.game(), t.bob(), "201663", Region.READY, 8);

                // Start with only equal/older uncontrolled vampire for Alice + opponent's
                // younger uncontrolled
                View olderUnc = addUncontrolledVampire(t.game(), t.alice(), "201629", 0); // cap 7
                View equalUnc = addUncontrolledVampire(t.game(), t.alice(), "200010", 0); // cap 6
                View bobYoungerUnc = addUncontrolledVampire(t.game(), t.bob(), "200018", 0); // cap 1 owned by Bob

                // With only equal/older uncontrolled vampires, younger-only actions and Thing
                // are unusable
                assertThat(t.defs().byId("100845_2").isUsable(t.game(), madison)).isFalse();
                assertThat(t.defs().byId("100640_2").isUsable(t.game(), madison)).isFalse();
                assertThat(t.defs().byId("101698_2").isUsable(t.game(), alan)).isFalse();
                assertThat(t.defs().byId("101972").isUsable(t.game(), badger)).isFalse();

                // Add younger non-Gangrel uncontrolled vampire (cap 2): Govern/Enchant/Scouting
                // usable; Thing still false
                View youngNonGangrel = addUncontrolledVampire(t.game(), t.alice(), "200003", 0);
                assertThat(t.defs().byId("100845_2").isUsable(t.game(), madison)).isTrue();
                assertThat(t.defs().byId("100640_2").isUsable(t.game(), madison)).isTrue();
                assertThat(t.defs().byId("101698_2").isUsable(t.game(), alan)).isTrue();
                assertThat(t.defs().byId("101972").isUsable(t.game(), badger)).isFalse();

                // Add younger Gangrel uncontrolled vampire (Anastasia Grey, cap 3): Thing now
                // usable
                View youngGangrel = addUncontrolledVampire(t.game(), t.alice(), "200077", 0);
                assertThat(t.defs().byId("101972").isUsable(t.game(), badger)).isTrue();

                Entity governSup = addCardToHand(t.game(), t.alice(), "100845", 0);
                Entity governBlocked = addCardToHand(t.game(), t.alice(), "100845", 1);
                Entity enchantSup = addCardToHand(t.game(), t.alice(), "100640", 2);
                Entity scoutingSup = addCardToHand(t.game(), t.alice(), "101698", 3);
                Entity thingCard = addCardToHand(t.game(), t.alice(), "101972", 4);

                // Govern [DOM] validator rejects equalUnc (cap 6), olderUnc (cap 7), ready
                // alan, bobYoungerUnc, then accepts youngNonGangrel
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100845_2").providerId(governSup.id()).subjectId(madison.id()).build());
                for (UUID invalidTarget : List.of(equalUnc.id(), olderUnc.id(), alan.id(), bobYoungerUnc.id())) {
                        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                        .gameId(t.game().id()).playerId(t.alice().id())
                                        .argumentName(Attributes.TARGET_CARD).value(invalidTarget.toString()).build());
                        assertThatThrownBy(() -> drainQueue(t.game()))
                                        .isInstanceOf(EngineInvalidArgumentException.class);
                        assertThat(t.game().view().currentAction()).isEmpty();
                }
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(youngNonGangrel.id().toString()).build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView govAct = t.game().view().currentAction().orElseThrow();
                assertThat(govAct.isDirected()).isFalse();
                assertThat(govAct.stealth()).isEqualTo(1);
                assertThat(govAct.blockingOrder()).containsExactly(t.bob().id(), t.charles().id());

                // Undirected: pass through both Bob (prey) and Charles (predator)
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());

                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(youngNonGangrel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

                // Govern [DOM] (+1 stealth) when blocked via +1 intercept (Enhanced Senses): 0
                // blood cost paid, 0 blood added
                Entity enhancedSenses = addCardToHand(t.game(), t.bob(), "100644", 0);
                madison.set(Attributes.LOCKED, false);
                startTargetCardAction(t, madison, "100845_2", governBlocked, youngNonGangrel.id());
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bobBlocker.id()).build());
                drainQueue(t.game());
                playBobReactionNoArgs(t, bobBlocker, "100644", enhancedSenses);
                t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.aliceExt(), DeclareBlocked.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                finishCombatNoDamage(t.game());
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(youngNonGangrel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
                assertThat(t.game().getView(governBlocked.id()).region()).isEqualTo(Region.ASH_HEAP);

                // Enchant Kindred [PRE] (+1 stealth, +2 blood) & Scouting Mission [DOM] (+1
                // stealth, +2 blood)
                madison.set(Attributes.LOCKED, false);
                ActionView enchAct = startTargetCardAction(t, madison, "100640_2", enchantSup, youngNonGangrel.id());
                assertThat(enchAct.isDirected()).isFalse();
                assertThat(enchAct.stealth()).isEqualTo(1);
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());
                assertThat(youngNonGangrel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

                ActionView scoutAct = startTargetCardAction(t, alan, "101698_2", scoutingSup, youngNonGangrel.id());
                assertThat(scoutAct.isDirected()).isFalse();
                assertThat(scoutAct.stealth()).isEqualTo(1);
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());
                assertThat(youngNonGangrel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);

                // Thing (101972): rejects non-Gangrel uncontrolled, accepts youngGangrel (+2
                // blood)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101972").providerId(thingCard.id()).subjectId(badger.id()).build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(youngNonGangrel.id().toString()).build());
                assertThatThrownBy(() -> drainQueue(t.game()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(t.game().view().currentAction()).isEmpty();

                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(youngGangrel.id().toString()).build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView thingAct = t.game().view().currentAction().orElseThrow();
                assertThat(thingAct.isDirected()).isFalse();
                assertThat(thingAct.stealth()).isEqualTo(1);
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());
                assertThat(youngGangrel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        @Test
        void shouldGatherPublicTrustTargetCardWithDeflectionAndResolveMediaInfluenceSuperior() {
                Table t = createTable();
                View madison = addVampireInRegion(t.game(), t.alice(), "201557", Region.READY, 6);
                View allyUnlocked = addVampireInRegion(t.game(), t.alice(), "200010", Region.READY, 4);
                View allyLocked = addVampireInRegion(t.game(), t.alice(), "200003", Region.READY, 2);
                allyLocked.set(Attributes.LOCKED, true);
                View allyTorpor = addVampireInRegion(t.game(), t.alice(), "200009", Region.TORPOR, 1);
                View bobUnlocked = addVampireInRegion(t.game(), t.bob(), "201663", Region.READY, 8);
                View olderUnc = addUncontrolledVampire(t.game(), t.alice(), "201629", 0); // cap 7 > madison cap 6

                Entity publicSup = addCardToHand(t.game(), t.alice(), "101513", 0);
                Entity mediaSup = addCardToHand(t.game(), t.alice(), "101193", 1);
                Entity deflectSup = addCardToHand(t.game(), t.bob(), "100518", 0);

                // Public Trust [PRE]: allows even older uncontrolled vampire, redirects cleanly
                // via Deflection while preserving TARGET_CARD
                assertThat(t.defs().byId("101513_2").isUsable(t.game(), madison)).isTrue();
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101513_2").providerId(publicSup.id()).subjectId(madison.id()).build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_CARD).value(olderUnc.id().toString()).build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                enterBlocksDeclinedBobImpulse(t);
                t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .actionId("100518_2").providerId(deflectSup.id()).subjectId(bobUnlocked.id()).build());
                t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .argumentName(Attributes.TARGET_PLAYER).value(t.charles().id().toString()).build());
                drainUntilCancelWindow(t.game());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView redirected = t.game().view().currentAction().orElseThrow();
                assertThat(redirected.targetPlayerId()).contains(t.charles().id());
                assertThat(redirected.targetCardId()).contains(olderUnc.id());
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());
                assertThat(t.charles().pool()).isEqualTo(17);
                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(olderUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

                // Media Influence [PRE] (101193_2): undirected, stealth 0, pays 1 blood on
                // success, +1 blood to each other unlocked ready friendly vampire
                madison.set(Attributes.LOCKED, false);
                ActionView mediaAct = startNoArgAction(t, madison, "101193_2", mediaSup);
                assertThat(mediaAct.isDirected()).isFalse();
                assertThat(mediaAct.stealth()).isZero();
                t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                drainQueue(t.game());
                t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(t.game().id()).playerId(t.bob().id()).build());
                drainQueue(t.game());
                resolveUnblockedSingleDefender(t, t.charles(), t.charlesExt());

                assertThat(madison.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // locked -> paid 1, did NOT gain
                assertThat(allyUnlocked.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // gained 1
                assertThat(allyLocked.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // locked -> skipped
                assertThat(allyTorpor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1); // torpor -> skipped
                assertThat(olderUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1); // uncontrolled -> skipped
                assertThat(bobUnlocked.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7); // Deflection cost only, not
                                                                                           // gained
        }

        @Test
        void shouldPreserveBaseBleedAcrossJsonSerializationAndReconcile() {
                Table t = createTable();
                View alan = addVampireInRegion(t.game(), t.alice(), "200040", Region.READY, 6);
                Entity governInf = addCardToHand(t.game(), t.alice(), "100845", 0);

                ActionView beforeJson = startPreyBleedCardAction(t, alan, "100845", governInf);
                assertThat(beforeJson.bleedAmount()).isEqualTo(3);

                String json = t.game().toJson();
                Game restored = new Game.Builder().environment(t.env()).fromJson(json).build();
                restored.reconcile();

                ActionView restoredAction = restored.view().currentAction().orElseThrow();
                assertThat(restoredAction.bleedAmount()).isEqualTo(3);

                restored.input().receive(t.aliceExt(), PassActionImpulse.builder()
                                .gameId(restored.id()).playerId(t.alice().id()).build());
                drainQueue(restored);
                restored.input().receive(t.bobExt(), DeclineBlocks.builder()
                                .gameId(restored.id()).playerId(t.bob().id()).build());
                drainQueue(restored);
                while (restored.view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(restored, t);
                }

                assertThat(restored.getView(t.bob().id(), PlayerView.class).pool()).isEqualTo(17);
                assertThat(restored.getView(alan.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        }

        @Test
        void shouldResolveHeartOfTheCityInferiorAndSuperiorInPlayWithBleedBonusAndSingleCopyLimit() {
                Table t = createTable();
                View delilahInf = addVampireInRegion(t.game(), t.alice(), "200330", Region.READY, 3); // pre (cap 2)
                View madisonSup = addVampireInRegion(t.game(), t.alice(), "201557", Region.READY, 6); // PRE (cap 6)
                Entity hotc1 = addCardToHand(t.game(), t.alice(), "100904", 0);
                Entity hotc2 = addCardToHand(t.game(), t.alice(), "100904", 1);
                Entity hotc3 = addCardToHand(t.game(), t.alice(), "100904", 2);

                assertThat(delilahInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
                assertThat(madisonSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

                // 1. Inferior [pre]: +1 base stealth, undirected, costs 2 blood, attaches in play -> +1 bleed
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100904").subjectId(delilahInf.id()).providerId(hotc1.id()).build());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView infAction = t.game().view().currentAction().orElseThrow();
                assertThat(infAction.stealth()).isEqualTo(1);
                assertThat(infAction.isDirected()).isFalse();

                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }

                View hotc1View = t.game().getView(hotc1.id());
                assertThat(hotc1View.region()).isEqualTo(Region.IN_PLAY);
                assertThat(hotc1View.attachedToId()).contains(delilahInf.id());
                assertThat(hotc1View.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_INFERIOR);
                assertThat(delilahInf.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
                assertThat(delilahInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

                // Same vampire cannot play a second Heart of the City
                delilahInf.set(Attributes.LOCKED, false);
                delilahInf.set(Attributes.BLOOD, 3);
                t.alice().reconcile();
                assertThat(delilahInf.usableGameActions().stream().map(def -> def.id()))
                                .doesNotContain("100904", "100904_2");

                // 2. Superior [PRE]: costs 2 blood, attaches in play -> +2 bleed
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100904_2").subjectId(madisonSup.id()).providerId(hotc2.id()).build());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }

                View hotc2View = t.game().getView(hotc2.id());
                assertThat(hotc2View.region()).isEqualTo(Region.IN_PLAY);
                assertThat(hotc2View.attachedToId()).contains(madisonSup.id());
                assertThat(hotc2View.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(madisonSup.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
                assertThat(madisonSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

                // Unused 3rd copy still in hand does not crash or attach
                assertThat(t.game().getView(hotc3.id()).region()).isEqualTo(Region.HAND);
        }

        @Test
        void shouldResolvePulseOfTheCanailleSuperiorInPlayWithPlusTwoBleedAndSingleCopyLimit() {
                Table t = createTable();
                View astridInf = addVampireInRegion(t.game(), t.alice(), "200148", Region.READY, 5); // aus (cap 7)
                View alephSup = addVampireInRegion(t.game(), t.alice(), "200045", Region.READY, 4); // AUS (cap 4)
                Entity pulseInf = addCardToHand(t.game(), t.alice(), "101517", 0);
                Entity pulseSup = addCardToHand(t.game(), t.alice(), "101517", 1);

                assertThat(astridInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
                assertThat(alephSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

                // 1. Inferior [aus]: +1 base stealth, undirected, costs 3 blood, does NOT attach in play
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101517").subjectId(astridInf.id()).providerId(pulseInf.id()).build());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView infAction = t.game().view().currentAction().orElseThrow();
                assertThat(infAction.stealth()).isEqualTo(1);
                assertThat(infAction.isDirected()).isFalse();

                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }

                assertThat(t.game().getView(pulseInf.id()).region()).isEqualTo(Region.ASH_HEAP);
                assertThat(astridInf.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
                assertThat(astridInf.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

                // 2. Superior [AUS]: +1 base stealth, undirected, costs 3 blood, attaches in play -> +2 bleed
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101517_2").subjectId(alephSup.id()).providerId(pulseSup.id()).build());
                passAllCancelPriority(t.game());
                drainQueue(t.game());

                ActionView supAction = t.game().view().currentAction().orElseThrow();
                assertThat(supAction.stealth()).isEqualTo(1);
                assertThat(supAction.isDirected()).isFalse();

                while (t.game().view().currentAction().isPresent()) {
                        passImpulseForCurrentHolder(t.game(), t);
                }

                View pulseSupView = t.game().getView(pulseSup.id());
                assertThat(pulseSupView.region()).isEqualTo(Region.IN_PLAY);
                assertThat(pulseSupView.attachedToId()).contains(alephSup.id());
                assertThat(pulseSupView.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(alephSup.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
                assertThat(alephSup.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

                // Same vampire cannot play a second Pulse of the Canaille
                alephSup.set(Attributes.LOCKED, false);
                alephSup.set(Attributes.BLOOD, 4);
                t.alice().reconcile();
                assertThat(alephSup.usableGameActions().stream().map(def -> def.id()))
                                .doesNotContain("101517_2");
        }

        private static void finishCombatNoDamage(Game game) {
                CombatView combat = game.view().currentCombat().orElseThrow();
                for (int s = 0; s < 3; s++) {
                        for (int p = 0; p < 2; p++) {
                                game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
                                drainQueue(game);
                        }
                }
                game.queue().push(Events.chooseStrike(
                                combat.actingPlayerId(), StrikeKind.COMBAT_ENDS, null, null, null, false, false));
                game.queue().push(Events.chooseStrike(
                                combat.defendingPlayerId(), StrikeKind.HAND_STRIKE, null, null, null, false, false));
                drainQueue(game);
                for (int p = 0; p < 2; p++) {
                        game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
                        drainQueue(game);
                }
        }
}
