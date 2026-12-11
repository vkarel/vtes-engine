package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Unit tests for First Blood vampires Batch 2B:
 * Epikasta Rigatos, Victor Donaldson, Vasily, Zane, and Mustafa, The Heir.
 */
class FirstBloodVampiresBatch2BTest {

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
                Map<String, Card> cardMap = new HashMap<>();
                StandardCards.create().all().forEach(c -> cardMap.put(c.id(), c));

                cardMap.put("test:simple-action", CardBuilder.create("test:simple-action")
                                .name("Test Simple Action")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                }))
                                                .assignable(CardRequirements.isVampire())
                                                .usable(CardRequirements.allOf(
                                                                CardRequirements.inPhase(Phase.MINION),
                                                                CardRequirements.isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .build());

                cardMap.put("test:simple-vote", CardBuilder.create("test:simple-vote")
                                .name("Test Simple Vote")
                                .type("Political Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .political(ReferendumDefinition.builder("test:simple-vote-ref"))
                                                .assignable(CardRequirements.isVampire())
                                                .usable(CardRequirements.allOf(
                                                                CardRequirements.inPhase(Phase.MINION),
                                                                CardRequirements.isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .build());

                cardMap.put("test:other-master", CardBuilder.create("test:other-master")
                                .name("Test Other Master")
                                .type("Master")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .master()
                                                .assignable(CardRequirements.isPlayer())
                                                .usable(CardRequirements.allOf(
                                                                CardRequirements.inPhase(Phase.MASTER),
                                                                CardRequirements.isActivePlayer()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .build());

                CardsRepository cards = new CardsRepository(cardMap);
                Environment env = Environment.builder()
                                .cards(cards)
                                .views(Views.instance())
                                .gameActionDefinitions(StandardGameActions.create(cards))
                                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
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
                aliceE.set(Attributes.MASTER_ACTIONS, "2");
                bobE.set(Attributes.MASTER_ACTIONS, "2");
                charlesE.set(Attributes.MASTER_ACTIONS, "2");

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
                game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

                return new Table(
                                env, game,
                                game.getView(aliceE.id(), PlayerView.class), aliceExt,
                                game.getView(bobE.id(), PlayerView.class), bobExt,
                                game.getView(charlesE.id(), PlayerView.class), charlesExt);
        }

        private MinionView addVampire(Table t, PlayerView owner, String cardId, int blood, Region region) {
                Entity e = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, region)
                                .attribute(Attributes.BLOOD, Integer.toString(blood))
                                .build();
                t.game().registerEntity(e);
                owner.reconcile();
                return t.game().getView(e.id(), MinionView.class);
        }

        private CardView addCard(Table t, PlayerView owner, String cardId, Region region) {
                Entity e = Entity.builder()
                                .id(UUID.randomUUID())
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, region)
                                .attribute(Attributes.INDEX, "0")
                                .build();
                t.game().registerEntity(e);
                owner.reconcile();
                return t.game().getView(e.id(), CardView.class);
        }

        private UUID extIdFor(Table t, UUID playerId) {
                if (playerId.equals(t.alice().id())) {
                        return t.aliceExt();
                }
                if (playerId.equals(t.bob().id())) {
                        return t.bobExt();
                }
                return t.charlesExt();
        }

        private void drainEvents(Game game) {
                while (game.handleEvent()) {
                        // drain
                }
        }

        private void passAllCancelPriority(Game game) {
                while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && game.view().priorityPlayerId().isPresent()) {
                        UUID prio = game.view().priorityPlayerId().orElseThrow();
                        game.queue().push(Events.passCancelPriority(prio));
                        drainEvents(game);
                }
        }

        private void sendWithoutAutoPassCancel(Table t, PlayerView player, InboundGameMessage msg) {
                t.game().input().receive(extIdFor(t, player.id()), msg);
                drainEvents(t.game());
        }

        private void send(Table t, PlayerView player, InboundGameMessage msg) {
                t.game().input().receive(extIdFor(t, player.id()), msg);
                drainEvents(t.game());
                passAllCancelPriority(t.game());
        }

        private void passAllActionAndReactionImpulse(Table t) {
                for (int i = 0; i < 12; i++) {
                        GameWindow w = t.game().view().currentWindow();
                        if (w != GameWindow.ACTION_DECLARATION && w != GameWindow.REACTION_WINDOW) {
                                return;
                        }
                        ActionView action = t.game().view().currentAction().orElse(null);
                        if (action == null) {
                                return;
                        }
                        UUID imp = action.impulsePlayerId().orElse(null);
                        if (imp == null) {
                                return;
                        }
                        t.game().input().receive(extIdFor(t, imp), PassActionImpulse.builder()
                                        .gameId(t.game().id()).playerId(imp).build());
                        drainEvents(t.game());
                        passAllCancelPriority(t.game());
                }
        }

        private void advanceReferendumPast(Table t, ReferendumState state) {
                for (int i = 0; i < 6; i++) {
                        ReferendumView ref = t.game().view().currentReferendum().orElse(null);
                        if (ref == null || ref.state() != state) {
                                return;
                        }
                        UUID imp = ref.impulsePlayerId().orElse(null);
                        if (imp == null) {
                                return;
                        }
                        t.game().input().receive(extIdFor(t, imp), PassReferendumImpulse.builder()
                                        .gameId(t.game().id()).playerId(imp).build());
                        drainEvents(t.game());
                        passAllCancelPriority(t.game());
                }
        }

        @Test
        void epikastaRigatosCanRecyclePlayedActionCardToLibrary() {
                Table t = createTable();
                t.alice().set(Attributes.HAND_SIZE, "0");
                MinionView epikasta = addVampire(t, t.alice(), "200427", 8, Region.READY);
                CardView actionCard = addCard(t, t.alice(), "test:simple-action", Region.HAND);

                // Epikasta plays test:simple-action
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(epikasta.id()).providerId(actionCard.id())
                                .actionId("test:simple-action").build());
                passAllActionAndReactionImpulse(t);

                // After resolution, actionCard is in Alice's ash heap and Epikasta's recycle
                // action is usable
                assertThat(actionCard.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(t.alice().usableGameActions())
                                .anyMatch(a -> "200427:recycle_action".equals(a.id()));

                // Alice uses Epikasta's ability -> actionCard moves to Alice's library
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(t.alice().id()).providerId(epikasta.id())
                                .actionId("200427:recycle_action").build());

                assertThat(actionCard.region()).isEqualTo(Region.LIBRARY);
                assertThat(t.alice().library()).contains(actionCard);
                assertThat(t.alice().ashHeap()).doesNotContain(actionCard);
                // Ability cannot be used a second time for the same card
                assertThat(t.alice().usableGameActions())
                                .noneMatch(a -> "200427:recycle_action".equals(a.id()));
        }

        @Test
        void victorDonaldsonCanRecycleCancelledGolcondaToLibrary() {
                Table t = createTable();
                t.game().view().setPhase(Phase.MASTER);
                t.game().view().setWindow(GameWindow.MASTER_PHASE);
                t.alice().set(Attributes.HAND_SIZE, "2");

                MinionView victor = addVampire(t, t.alice(), "201438", 6, Region.READY);
                MinionView golcondaTarget = addVampire(t, t.bob(), "201438", 8, Region.READY);
                golcondaTarget.set(Attributes.CAPACITY, 8);
                CardView golconda = addCard(t, t.alice(), "100842", Region.HAND);
                CardView otherMaster = addCard(t, t.alice(), "test:other-master", Region.HAND);
                CardView sudden1 = addCard(t, t.bob(), "101896", Region.HAND);
                CardView sudden2 = addCard(t, t.bob(), "101896", Region.HAND);

                // First, play and cancel a non-Golconda card -> Victor's recycle ability must
                // NOT trigger
                sendWithoutAutoPassCancel(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(t.alice().id()).providerId(otherMaster.id())
                                .actionId("test:other-master").build());
                if (java.util.Optional.of(t.alice().id()).equals(t.game().view().priorityPlayerId())) {
                        t.game().queue().push(Events.passCancelPriority(t.alice().id()));
                        drainEvents(t.game());
                }
                send(t, t.bob(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .subjectId(t.bob().id()).providerId(sudden1.id())
                                .actionId("101896").build());
                assertThat(otherMaster.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(t.alice().usableGameActions())
                                .noneMatch(a -> "201438:recycle_golconda".equals(a.id()));

                // Next, play Golconda: Inner Peace (100842) and cancel it with Sudden Reversal
                t.bob().set(Attributes.OUT_OF_TURN_MASTER_USED, (String) null);
                sendWithoutAutoPassCancel(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(t.alice().id()).providerId(golconda.id())
                                .actionId("100842").build());
                sendWithoutAutoPassCancel(t, t.alice(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(golcondaTarget.id().toString()).build());
                if (java.util.Optional.of(t.alice().id()).equals(t.game().view().priorityPlayerId())) {
                        t.game().queue().push(Events.passCancelPriority(t.alice().id()));
                        drainEvents(t.game());
                }
                send(t, t.bob(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .subjectId(t.bob().id()).providerId(sudden2.id())
                                .actionId("101896").build());

                assertThat(golconda.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(t.alice().usableGameActions())
                                .anyMatch(a -> "201438:recycle_golconda".equals(a.id()));

                // Alice uses Victor's ability -> Golconda moves to library
                t.alice().set(Attributes.HAND_SIZE, "0");
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(t.alice().id()).providerId(victor.id())
                                .actionId("201438:recycle_golconda").build());

                assertThat(golconda.region()).isEqualTo(Region.LIBRARY);
                assertThat(t.alice().library()).contains(golconda);
        }

        @Test
        void zaneContestsPrinceTitleAndVasilyPaysExtraContestCostWithoutEdge() {
                Table t = createTable();
                MinionView zane = addVampire(t, t.alice(), "201501", 5, Region.READY);
                MinionView vasily = addVampire(t, t.bob(), "201430", 6, Region.READY);

                // Zane calls a referendum to receive (and contest) Vasily's Prince of Prague
                // title at +1 stealth
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(zane.id()).providerId(zane.id())
                                .actionId("201501:contest_prince_title").build());

                ActionView action = t.game().view().currentAction().orElseThrow();
                assertThat(action.stealth()).isEqualTo(1);
                passAllActionAndReactionImpulse(t);

                // Referendum terms: choose Vasily as target Prince
                send(t, t.alice(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(vasily.id().toString()).build());
                advanceReferendumPast(t, ReferendumState.PRE_POLLING);

                // Alice casts Zane's 1 Primogen vote FOR, then passes polling
                send(t, t.alice(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .sourceId(zane.id()).side(VoteSide.FOR).amount(1).build());
                advanceReferendumPast(t, ReferendumState.POLLING);
                advanceReferendumPast(t, ReferendumState.POST_REFERENDUM);

                // Zane is now Prince of Prague, and both Zane and Vasily are contesting the
                // title
                assertThat(zane.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
                assertThat(zane.optionalString(Attributes.CITY)).contains("Prague");
                assertThat(zane.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
                assertThat(vasily.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
                assertThat(CardRequirements.isTitled().test(t.game(), zane)).isFalse();
                assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), zane)).isFalse();
                assertThat(CardRequirements.isNonTitled().test(t.game(), zane)).isTrue();
                assertThat(CardRequirements.isTitled().test(t.game(), vasily)).isFalse();

                // Client serialization exposes contestedTitle for UI presentation
                ClientGameUpdate aliceUpdate = ClientStateSerializer.create().project(t.game(), t.alice().id());
                assertThat(aliceUpdate.entities().stream()
                                .filter(e -> e.id().equals(zane.id()))
                                .findFirst())
                                .isPresent()
                                .get()
                                .satisfies(e -> assertThat(
                                                e.evaluatedAttributes().get(Attributes.CONTESTED_TITLE).value())
                                                .isEqualTo("true"));
                assertThat(aliceUpdate.entities().stream()
                                .filter(e -> e.id().equals(vasily.id()))
                                .findFirst())
                                .isPresent()
                                .get()
                                .satisfies(e -> assertThat(
                                                e.evaluatedAttributes().get(Attributes.CONTESTED_TITLE).value())
                                                .isEqualTo("true"));

                // Contested title grants 0 votes in a referendum
                t.game().view().setActivePlayer(t.alice().id());
                t.game().view().setPhase(Phase.MINION);
                t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
                MinionView voter = addVampire(t, t.alice(), "200427", 8, Region.READY);
                CardView voteCard = addCard(t, t.alice(), "test:simple-vote", Region.HAND);
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(voter.id()).providerId(voteCard.id())
                                .actionId("test:simple-vote").build());
                passAllActionAndReactionImpulse(t);
                ReferendumView voteRef = t.game().view().currentReferendum().orElseThrow();
                assertThat(voteRef.availableVotesForMinion(zane)).isZero();
                assertThat(voteRef.availableVotesForMinion(vasily)).isZero();
                advanceReferendumPast(t, ReferendumState.PRE_POLLING);
                advanceReferendumPast(t, ReferendumState.POLLING);
                advanceReferendumPast(t, ReferendumState.POST_REFERENDUM);

                // On Bob's unlock phase WITHOUT the Edge: mandatory contest actions block
                // ending phase
                t.game().view().setActivePlayer(t.bob().id());
                t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
                drainEvents(t.game());
                assertThat(t.game().view().canEndCurrentPhase()).isFalse();
                assertThat(vasily.usableGameActions())
                                .anyMatch(a -> StandardGameActions.PAY_TITLE_CONTEST.equals(a.id()))
                                .anyMatch(a -> StandardGameActions.YIELD_TITLE_CONTEST.equals(a.id()));
                send(t, t.bob(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .subjectId(vasily.id()).actionId(StandardGameActions.PAY_TITLE_CONTEST).build());
                assertThat(vasily.blood()).isEqualTo(4);
                assertThat(vasily.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
                assertThat(t.game().view().canEndCurrentPhase()).isTrue();

                // Give Bob the Edge -> Vasily pays only 1 blood on unlock phase
                t.game().view().set(Attributes.EDGE_HOLDER, t.bob().id());
                t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
                drainEvents(t.game());
                assertThat(t.game().view().canEndCurrentPhase()).isFalse();
                send(t, t.bob(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .subjectId(vasily.id()).actionId(StandardGameActions.PAY_TITLE_CONTEST).build());
                assertThat(vasily.blood()).isEqualTo(3);
                assertThat(vasily.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();

                // Remove Edge and reduce Vasily to 1 blood -> cannot pay 2 blood, only
                // YIELD_TITLE_CONTEST is usable
                t.game().view().set(Attributes.EDGE_HOLDER, (UUID) null);
                vasily.set(Attributes.BLOOD, 1);
                t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
                drainEvents(t.game());
                assertThat(t.game().view().canEndCurrentPhase()).isFalse();
                assertThat(vasily.usableGameActions())
                                .noneMatch(a -> StandardGameActions.PAY_TITLE_CONTEST.equals(a.id()))
                                .anyMatch(a -> StandardGameActions.YIELD_TITLE_CONTEST.equals(a.id()));
                send(t, t.bob(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .subjectId(vasily.id()).actionId(StandardGameActions.YIELD_TITLE_CONTEST).build());
                assertThat(vasily.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
                assertThat(vasily.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
                assertThat(CardRequirements.isTitled().test(t.game(), vasily)).isFalse();
                assertThat(t.game().view().canEndCurrentPhase()).isTrue();
                // Zane does NOT regain title benefits on Bob's turn; he stays contested until
                // Alice's unlock phase
                assertThat(zane.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();

                // On Alice's unlock phase, Zane (last contender) regains full title benefits at
                // no blood cost
                int zaneBloodBefore = zane.blood();
                t.game().view().setActivePlayer(t.alice().id());
                t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
                drainEvents(t.game());
                assertThat(zane.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
                assertThat(zane.blood()).isEqualTo(zaneBloodBefore);
                assertThat(CardRequirements.isTitled().test(t.game(), zane)).isTrue();
                assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), zane)).isTrue();
                assertThat(t.game().view().canEndCurrentPhase()).isTrue();

                // Verify Zane now grants 2 Prince votes in a referendum
                t.game().view().setPhase(Phase.MINION);
                t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
                CardView voteCard2 = addCard(t, t.alice(), "test:simple-vote", Region.HAND);
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(voter.id()).providerId(voteCard2.id())
                                .actionId("test:simple-vote").build());
                passAllActionAndReactionImpulse(t);
                ReferendumView voteRef2 = t.game().view().currentReferendum().orElseThrow();
                assertThat(voteRef2.availableVotesForMinion(zane)).isEqualTo(2);
                assertThat(voteRef2.availableVotesForMinion(vasily)).isZero();
        }

        @Test
        void titleUniquenessRulesRespectPerClanUniqueAndNonUnique() {
                Table t = createTable();
                // NON_UNIQUE: two Primogens do NOT contest
                MinionView primogen1 = addVampire(t, t.alice(), "201501", 5, Region.READY); // Zane (Primogen)
                MinionView primogen2 = addVampire(t, t.bob(), "201504", 8, Region.READY); // Zelios (Primogen)
                t.game().checkContest(primogen1);
                t.game().checkContest(primogen2);
                assertThat(primogen1.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
                assertThat(primogen2.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

                // PER_CLAN: two Justicars of same clan contest; different clan does not
                MinionView justicarVentrue1 = addVampire(t, t.alice(), "201026", 6, Region.READY);
                justicarVentrue1.set(Attributes.TITLE, Title.JUSTICAR);
                MinionView justicarToreador = addVampire(t, t.bob(), "200427", 8, Region.READY);
                justicarToreador.set(Attributes.TITLE, Title.JUSTICAR);
                t.game().checkContest(justicarVentrue1);
                t.game().checkContest(justicarToreador);
                assertThat(justicarVentrue1.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
                assertThat(justicarToreador.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

                MinionView justicarVentrue2 = addVampire(t, t.charles(), "201438", 6, Region.READY);
                justicarVentrue2.set(Attributes.TITLE, Title.JUSTICAR);
                t.game().checkContest(justicarVentrue2);
                assertThat(justicarVentrue1.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
                assertThat(justicarVentrue2.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
                assertThat(justicarToreador.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

                // UNIQUE: two Regents contest regardless of clan
                MinionView regent1 = addVampire(t, t.alice(), "200533", 5, Region.READY);
                regent1.set(Attributes.TITLE, Title.REGENT);
                MinionView regent2 = addVampire(t, t.bob(), "200707", 5, Region.READY);
                regent2.set(Attributes.TITLE, Title.REGENT);
                t.game().checkContest(regent2);
                assertThat(regent1.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
                assertThat(regent2.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        }

        @Test
        void mustafaTheHeirOlderOpponentToreadorForcesVoteOnce() {
                Table t = createTable();
                MinionView mustafa = addVampire(t, t.bob(), "201026", 6, Region.READY); // Cap 6 Ventrue Prince (2
                                                                                        // votes)
                MinionView olderToreador = addVampire(t, t.alice(), "200427", 8, Region.READY); // Epikasta Cap 8
                                                                                                // Toreador
                MinionView equalToreador = addVampire(t, t.alice(), "201430", 6, Region.READY); // Vasily Cap 6 Toreador
                MinionView olderNonToreador = addVampire(t, t.alice(), "200138", 8, Region.READY); // Cap 8 non-Toreador
                CardView voteCard = addCard(t, t.alice(), "test:simple-vote", Region.HAND);

                // Start a political action so we enter POLLING
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(olderToreador.id()).providerId(voteCard.id())
                                .actionId("test:simple-vote").build());
                passAllActionAndReactionImpulse(t);
                advanceReferendumPast(t, ReferendumState.PRE_POLLING);

                // Only older opponent Toreador (Epikasta) can use Mustafa's force_vote ability
                assertThat(olderToreador.usableGameActions())
                                .anyMatch(a -> "201026:force_vote".equals(a.id()));
                assertThat(equalToreador.usableGameActions())
                                .noneMatch(a -> "201026:force_vote".equals(a.id()));
                assertThat(olderNonToreador.usableGameActions())
                                .noneMatch(a -> "201026:force_vote".equals(a.id()));

                // Reduce Mustafa's blood to 5 so we can verify 1 blood moves from Epikasta to
                // Mustafa
                mustafa.set(Attributes.BLOOD, 5);
                send(t, t.alice(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .subjectId(olderToreador.id()).providerId(mustafa.id())
                                .actionId("201026:force_vote").build());

                assertThat(olderToreador.blood()).isEqualTo(7);
                assertThat(mustafa.blood()).isEqualTo(6);

                // Epikasta can use this game action only once per polling step
                assertThat(olderToreador.usableGameActions())
                                .noneMatch(a -> "201026:force_vote".equals(a.id()));

                // Alice casts Mustafa's 2 votes on her impulse
                send(t, t.alice(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .sourceId(mustafa.id()).side(VoteSide.FOR).amount(2).build());

                // Pass impulse to Bob; Bob cannot cast Mustafa's votes (0 left and overridden)
                send(t, t.alice(), PassReferendumImpulse.builder()
                                .gameId(t.game().id()).playerId(t.alice().id()).build());
                assertThatThrownBy(() -> send(t, t.bob(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .sourceId(mustafa.id()).side(VoteSide.AGAINST).amount(1).build()))
                                .isInstanceOf(RuntimeException.class);
        }
}
