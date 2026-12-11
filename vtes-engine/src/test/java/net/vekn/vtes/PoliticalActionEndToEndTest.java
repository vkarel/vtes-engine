package net.vekn.vtes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinitions;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.definitions.ReferendumDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.messages.CastBallot;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticalActionEndToEndTest {

        private static final String TEST_ON_SUCCESS_MOD = "996101";

        private record Table(
                        Environment env,
                        Game game,
                        PlayerView alice,
                        UUID aliceExt,
                        PlayerView bob,
                        UUID bobExt,
                        PlayerView charles,
                        UUID charlesExt) {

                UUID extFor(UUID playerId) {
                        if (alice.id().equals(playerId)) {
                                return aliceExt;
                        }
                        if (bob.id().equals(playerId)) {
                                return bobExt;
                        }
                        return charlesExt;
                }
        }

        private Table createTable(List<String> actionOutcomeLog) {
                Cards base = StandardCards.create();
                java.util.Map<String, net.vekn.vtes.cards.Card> cardMap = new java.util.HashMap<>();
                for (String stdId : List.of(
                                "100001", "100065", "100119", "100131", "100157", "100251",
                                "100414", "100519", "101056", "101073", "101353", "101686", "102131",
                                "102137", "102274")) {
                        cardMap.put(stdId, base.byId(stdId));
                }

                // 996101 custom ON_SUCCESS modifier to verify Freak-Drive-like success even on
                // failed referendum
                GameActionDefinitionBuilder onSuccessMod = GameActionDefinitionBuilder.create(TEST_ON_SUCCESS_MOD)
                                .name("On Success Test Mod")
                                .cardId(TEST_ON_SUCCESS_MOD)
                                .modifier(ActionEffectDefinition.modifier()
                                                .onSuccess((g, a, e) -> {
                                                        actionOutcomeLog.add("ON_SUCCESS");
                                                        a.actingMinion().ifPresent(
                                                                        m -> m.set(Attributes.LOCKED, false));
                                                })
                                                .onFailure((g, a, e) -> actionOutcomeLog.add("ON_FAILURE")));
                cardMap.put(TEST_ON_SUCCESS_MOD, CardBuilder.create(TEST_ON_SUCCESS_MOD)
                                .name("On Success Test Mod")
                                .type("Action Modifier")
                                .gameAction(onSuccessMod)
                                .build());

                // Custom synthetic titled & Lasombra vampires with deterministic IDs
                cardMap.put("996201", CardBuilder.create("996201")
                                .name("Alice Prince Presence")
                                .type("Vampire")
                                .capacity(8)
                                .group(1)
                                .sect(Sect.CAMARILLA)
                                .title(Title.PRINCE)
                                .disciplines("PRE CEL")
                                .build());
                cardMap.put("996202", CardBuilder.create("996202")
                                .name("Bob Priscus CEL PRE")
                                .type("Vampire")
                                .capacity(7)
                                .group(1)
                                .sect(Sect.SABBAT)
                                .title(Title.PRISCUS)
                                .disciplines("CEL PRE")
                                .build());
                cardMap.put("996203", CardBuilder.create("996203")
                                .name("Charles Priscus")
                                .type("Vampire")
                                .capacity(7)
                                .group(1)
                                .sect(Sect.SABBAT)
                                .title(Title.PRISCUS)
                                .disciplines("aus")
                                .build());
                cardMap.put("996204", CardBuilder.create("996204")
                                .name("Lasombra Untitled")
                                .type("Vampire")
                                .capacity(5)
                                .group(1)
                                .clan("Lasombra")
                                .sect(Sect.CAMARILLA)
                                .disciplines("dom pot")
                                .build());
                cardMap.put("996205", CardBuilder.create("996205")
                                .name("Lasombra Cardinal")
                                .type("Vampire")
                                .capacity(9)
                                .group(1)
                                .clan("Lasombra")
                                .sect(Sect.SABBAT)
                                .title(Title.CARDINAL)
                                .disciplines("DOM POT OBT")
                                .build());

                Cards cards = new CardsRepository(cardMap);
                GameActionDefinitions gaDefs = StandardGameActions.create(cards);
                ActionDefinitions actDefs = StandardGameActions.actionDefinitions(cards);
                ActionEffectDefinitions effDefs = StandardGameActions.actionEffectDefinitions(cards);
                ReferendumDefinitions refDefs = StandardGameActions.referendumDefinitions(cards);

                Environment env = Environment.builder()
                                .cards(cards)
                                .views(Views.instance())
                                .gameActionDefinitions(gaDefs)
                                .actionDefinitions(actDefs)
                                .actionEffectDefinitions(effDefs)
                                .referendumDefinitions(refDefs)
                                .build();

                UUID gameId = UUID.randomUUID();
                UUID aliceExt = UUID.randomUUID();
                UUID bobExt = UUID.randomUUID();
                UUID charlesExt = UUID.randomUUID();

                Entity gameE = EntityUtils.createTestGame(gameId);
                Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
                Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
                Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
                for (Entity p : List.of(aliceE, bobE, charlesE)) {
                        p.set(Attributes.POOL, "20");
                        p.set(Attributes.HAND_SIZE, "7");
                        p.set(Attributes.MASTER_ACTIONS, "1");
                }
                aliceE.set(Attributes.PREY, bobE.id().toString());
                aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
                bobE.set(Attributes.PREY, charlesE.id().toString());
                bobE.set(Attributes.PREDATOR, aliceE.id().toString());
                charlesE.set(Attributes.PREY, aliceE.id().toString());
                charlesE.set(Attributes.PREDATOR, bobE.id().toString());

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
                                game.getView(aliceE.id(), PlayerView.class),
                                aliceExt,
                                game.getView(bobE.id(), PlayerView.class),
                                bobExt,
                                game.getView(charlesE.id(), PlayerView.class),
                                charlesExt);
        }

        private View addVampire(Table t, PlayerView owner, String cardId, Region region, int blood) {
                Entity e = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, region)
                                .attribute(Attributes.BLOOD, blood)
                                .build();
                t.game().registerEntity(e);
                owner.reconcile();
                return t.game().getView(e.id());
        }

        private View addCard(Table t, PlayerView owner, String cardId, Region region, int index) {
                Entity e = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, owner.id())
                                .attribute(Attributes.CONTROLLER, owner.id())
                                .attribute(Attributes.CARD_ID, cardId)
                                .attribute(Attributes.REGION, region)
                                .attribute(Attributes.INDEX, index)
                                .build();
                t.game().registerEntity(e);
                owner.reconcile();
                return t.game().getView(e.id());
        }

        private void drainEvents(Game game) {
                while (game.handleEvent()) {
                        // drain
                }
        }

        private void passCancelWindow(Game game) {
                while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                && game.view().priorityPlayerId().isPresent()) {
                        game.view().passCancelPriority();
                }
                drainEvents(game);
        }

        private void passAllBlocks(Table t) {
                ActionView action = t.game().view().currentAction().orElseThrow();
                while (action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                || action.state() == ActionState.MODIFY_ACTION
                                || action.state() == ActionState.SELECT_BLOCKERS) {
                        UUID holder = action.impulsePlayerId().orElseThrow();
                        if (action.currentBlockingPlayerId().map(holder::equals).orElse(false)) {
                                t.game().input().receive(
                                                t.extFor(holder),
                                                DeclineBlocks.builder().gameId(t.game().id()).playerId(holder).build());
                        } else {
                                t.game().input().receive(
                                                t.extFor(holder),
                                                PassActionImpulse.builder().gameId(t.game().id()).playerId(holder)
                                                                .build());
                        }
                        drainEvents(t.game());
                }
                while (action.state() == ActionState.BLOCKS_DECLINED) {
                        UUID holder = action.impulsePlayerId().orElseThrow();
                        t.game().input().receive(
                                        t.extFor(holder),
                                        PassActionImpulse.builder().gameId(t.game().id()).playerId(holder).build());
                        drainEvents(t.game());
                }
        }

        private void passReferendumImpulseTo(Table t, UUID targetPlayerId) {
                ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
                while (!java.util.Optional.of(targetPlayerId).equals(ref.impulsePlayerId())) {
                        UUID holder = ref.impulsePlayerId().orElseThrow();
                        t.game().input().receive(
                                        t.extFor(holder),
                                        PassReferendumImpulse.builder().gameId(t.game().id()).playerId(holder).build());
                        drainEvents(t.game());
                }
        }

        private void passEntireReferendumPhase(Table t) {
                ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
                ReferendumState startState = ref.state();
                while (t.game().view().currentReferendum().isPresent() && ref.state() == startState) {
                        UUID holder = ref.impulsePlayerId().orElseThrow();
                        t.game().input().receive(
                                        t.extFor(holder),
                                        PassReferendumImpulse.builder().gameId(t.game().id()).playerId(holder).build());
                        drainEvents(t.game());
                }
        }

        @Test
        void shouldExecuteFullPoliticalPipelineWithKrcBribesAweBewitchingOrationPriscusAndVoterCaptivation() {
                Table t = createTable(new ArrayList<>());
                View alicePrince = addVampire(t, t.alice(), "996201", Region.READY, 4); // cap 8, blood 4
                View bobPriscus = addVampire(t, t.bob(), "996202", Region.READY, 4);
                View charlesPriscus = addVampire(t, t.charles(), "996203", Region.READY, 4);

                View krcCard = addCard(t, t.alice(), "101056", Region.HAND, 0);
                View bribesCard = addCard(t, t.alice(), "100251", Region.HAND, 1);
                View bewitchCard = addCard(t, t.alice(), "100157", Region.HAND, 2);
                View aweCard = addCard(t, t.alice(), "100119", Region.HAND, 3);
                View voterCapCard = addCard(t, t.alice(), "102131", Region.HAND, 4);
                View wakeCard = addCard(t, t.bob(), "102137", Region.HAND, 0);
                bobPriscus.set(Attributes.LOCKED, false);

                // 1. Play Kine Resources Contested (undirected political action)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101056").subjectId(alicePrince.id()).providerId(krcCard.id()).build());
                passCancelWindow(t.game());

                ActionView action = t.game().view().currentAction().orElseThrow();
                assertThat(action.isDirected()).isFalse();
                passAllBlocks(t);

                // 2. Provide KRC allocations during REFERENDUM_TERMS -> enters PRE_POLLING
                assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_TERMS);
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.ALLOCATIONS)
                                .value(t.bob().id() + "=2," + t.charles().id() + "=2")
                                .build());
                drainEvents(t.game());

                ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
                assertThat(ref.state()).isEqualTo(ReferendumState.PRE_POLLING);

                // 3. Play Bribes in PRE_POLLING -> Alice gains +1 pool immediately
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100251").subjectId(alicePrince.id()).providerId(bribesCard.id()).build());
                passCancelWindow(t.game());
                assertThat(t.alice().pool()).isEqualTo(21);

                passEntireReferendumPhase(t);
                assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

                // 4. Alice plays Bewitching Oration [PRE] (+4) and Awe [pre] (X=2 -> burns 2
                // blood, +3 votes)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100157_2").subjectId(alicePrince.id()).providerId(bewitchCard.id()).build());
                passCancelWindow(t.game());

                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100119").subjectId(alicePrince.id()).providerId(aweCard.id()).build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.AMOUNT).value("2").build());
                drainEvents(t.game());
                passCancelWindow(t.game());

                assertThat(alicePrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 4 - 2
                // Prince (2) + Bewitching [PRE] (4) + Awe [pre] (3) = 9 votes
                assertThat(ref.availableVotesForMinion(alicePrince)).isEqualTo(9);

                t.game().input().receive(t.aliceExt(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .sourceId(alicePrince.id()).side(VoteSide.FOR).amount(9).build());
                drainEvents(t.game());

                // Bob and Charles both vote AGAINST/FOR with Priscus ballots -> Bob FOR,
                // Charles AGAINST -> tie!
                passReferendumImpulseTo(t, t.bob().id());
                t.game().input().receive(t.bobExt(), CastBallot.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .minionId(bobPriscus.id()).side(VoteSide.FOR).build());
                drainEvents(t.game());

                passReferendumImpulseTo(t, t.charles().id());
                t.game().input().receive(t.charlesExt(), CastBallot.builder()
                                .gameId(t.game().id()).playerId(t.charles().id())
                                .minionId(charlesPriscus.id()).side(VoteSide.AGAINST).build());
                drainEvents(t.game());
                assertThat(ref.priscusVotesFor()).isZero();
                assertThat(ref.priscusVotesAgainst()).isZero();

                // Finish POLLING -> RESOLVING: passes 5 vs 0 (passedBy=5); Bob & Charles burn 2
                // pool each;
                // Bob voted only FOR so Bribes gives Bob +1 pool -> 20 - 2 + 1 = 19; Charles
                // voted AGAINST -> 18.
                passEntireReferendumPhase(t);
                assertThat(ref.outcome()).contains(ReferendumOutcome.PASSED);
                assertThat(ref.passedBy()).isEqualTo(10);
                assertThat(t.bob().pool()).isEqualTo(19);
                assertThat(t.charles().pool()).isEqualTo(18);
                assertThat(ref.state()).isEqualTo(ReferendumState.POST_REFERENDUM);

                // Wake cards are unusable during POST_REFERENDUM
                bobPriscus.set(Attributes.LOCKED, true);
                assertThat(t.env().gameActionDefinitions().byId(wakeCard.cardId()).isUsable(t.game(), bobPriscus))
                                .isFalse();

                // 5. In POST_REFERENDUM Alice plays Voter Captivation [PRE]: 2 pool + remaining
                // 3 blood capped at 8 (2+3=5)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("102131_2").subjectId(alicePrince.id()).providerId(voterCapCard.id())
                                .build());
                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.AMOUNT).value("2").build());
                drainEvents(t.game());
                passCancelWindow(t.game());

                assertThat(t.alice().pool()).isEqualTo(23); // 21 + 2
                assertThat(alicePrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8); // 2 + 8 (capped at capacity
                                                                                           // 8)

                passEntireReferendumPhase(t);
                assertThat(t.game().view().currentReferendum()).isEmpty();
                assertThat(t.game().view().currentAction()).isEmpty();
                assertThat(krcCard.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        }

        @Test
        void shouldResolveScalpelTongueAndDelayingTacticsCancellationWithCardReturnAndUnlock() {
                Table t = createTable(new ArrayList<>());
                View alicePrince = addVampire(t, t.alice(), "996201", Region.READY, 6);
                View bobCanceller = addVampire(t, t.bob(), "996202", Region.READY, 4);
                View krcCard = addCard(t, t.alice(), "101056", Region.HAND, 0);
                View bribesCard = addCard(t, t.alice(), "100251", Region.HAND, 1);
                View scalpelCard = addCard(t, t.bob(), "101686", Region.HAND, 0);
                View delayingCard = addCard(t, t.bob(), "100519", Region.HAND, 1);

                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("101056").subjectId(alicePrince.id()).providerId(krcCard.id()).build());
                passCancelWindow(t.game());
                passAllBlocks(t);

                t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .argumentName(Attributes.ALLOCATIONS)
                                .value(t.bob().id() + "=2," + t.charles().id() + "=2").build());
                drainEvents(t.game());

                // Play Bribes in PRE_POLLING (+1 immediate pool)
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100251").subjectId(alicePrince.id()).providerId(bribesCard.id()).build());
                passCancelWindow(t.game());
                passEntireReferendumPhase(t);

                ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
                t.game().input().receive(t.aliceExt(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .sourceId(alicePrince.id()).side(VoteSide.FOR).amount(2).build());
                drainEvents(t.game());
                assertThat(ref.castVotesFor()).isEqualTo(2);

                // Bob plays Scalpel Tongue [CEL][PRE] reaction -> cancels Alice's votes & burns
                // 1 blood
                passReferendumImpulseTo(t, t.bob().id());
                t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .actionId("101686_4").subjectId(bobCanceller.id()).providerId(scalpelCard.id())
                                .build());
                t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .argumentName(Attributes.TARGET_MINION).value(alicePrince.id().toString()).build());
                drainEvents(t.game());
                passCancelWindow(t.game());

                assertThat(ref.castVotesFor()).isZero();
                assertThat(ref.isMinionAbstaining(alicePrince.id())).isTrue();
                assertThat(alicePrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // burned 1 blood
                assertThat(bobCanceller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

                // Bob plays Delaying Tactics -> cancels referendum, returns KRC to Alice's
                // hand, unlocks actor, skips Bribes tally
                t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .actionId("100519").subjectId(bobCanceller.id()).providerId(delayingCard.id()).build());
                passCancelWindow(t.game());

                assertThat(bobCanceller.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
                assertThat(t.game().view().currentReferendum()).isEmpty();
                assertThat(t.game().view().currentAction()).isEmpty();
                assertThat(alicePrince.optionalBoolean(Attributes.LOCKED, false)).isFalse();
                assertThat(krcCard.region()).isEqualTo(Region.HAND);
                assertThat(t.bob().pool()).isEqualTo(20);
                assertThat(t.charles().pool()).isEqualTo(20);
        }

        @Test
        void shouldExecuteBanishmentConservativeAgitationAncillaEmpowermentAndParityShift() {
                // 1. Banishment: keeps blood & attached card on uncontrolled vampire while
                // clearing LOCKED
                Table t1 = createTable(new ArrayList<>());
                View actorPrince = addVampire(t1, t1.alice(), "996201", Region.READY, 4); // cap 8
                View youngerTarget = addVampire(t1, t1.bob(), "996204", Region.READY, 3); // cap 5
                youngerTarget.set(Attributes.LOCKED, true);
                View magnum = addCard(t1, t1.bob(), "100001", Region.IN_PLAY, 0);
                youngerTarget.attachView(magnum);
                View banishmentCard = addCard(t1, t1.alice(), "100131", Region.HAND, 0);

                t1.game().input().receive(t1.aliceExt(), ChooseGameAction.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .actionId("100131").subjectId(actorPrince.id()).providerId(banishmentCard.id())
                                .build());
                passCancelWindow(t1.game());
                passAllBlocks(t1);
                t1.game().input().receive(t1.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .argumentName(Attributes.TARGET_MINION).value(youngerTarget.id().toString()).build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1); // PRE_POLLING
                t1.game().input().receive(t1.aliceExt(), CastVotes.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .sourceId(actorPrince.id()).side(VoteSide.FOR).amount(2).build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1); // POLLING -> RESOLVING

                assertThat(youngerTarget.region()).isEqualTo(Region.UNCONTROLLED);
                assertThat(youngerTarget.optionalBoolean(Attributes.LOCKED, false)).isFalse();
                assertThat(youngerTarget.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
                assertThat(youngerTarget.attachedViews()).containsExactly(magnum);
                assertThat(magnum.region()).isEqualTo(Region.UNCONTROLLED);
                assertThat(t1.bob().uncontrolled()).extracting(View::id).doesNotContain(magnum.id());
                passEntireReferendumPhase(t1);

                // 2. Conservative Agitation (3 active players -> 3 pool burned) & Ancilla
                // Empowerment (READY + TORPOR)
                View aliceTorpor = addVampire(t1, t1.alice(), "996204", Region.TORPOR, 2);
                assertThat(aliceTorpor.region()).isEqualTo(Region.TORPOR);
                actorPrince.set(Attributes.LOCKED, false);
                View caCard = addCard(t1, t1.alice(), "100414", Region.HAND, 0);
                t1.game().input().receive(t1.aliceExt(), ChooseGameAction.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .actionId("100414").subjectId(actorPrince.id()).providerId(caCard.id()).build());
                passCancelWindow(t1.game());
                passAllBlocks(t1);
                t1.game().input().receive(t1.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .argumentName(Attributes.ALLOCATIONS)
                                .value(t1.bob().id() + "=2," + t1.charles().id() + "=1").build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1);
                t1.game().input().receive(t1.aliceExt(), CastVotes.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .sourceId(actorPrince.id()).side(VoteSide.FOR).amount(2).build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1);
                assertThat(t1.bob().pool()).isEqualTo(18);
                assertThat(t1.charles().pool()).isEqualTo(19);
                passEntireReferendumPhase(t1);

                // Ancilla Empowerment: Alice controls 2 minions (actorPrince READY +
                // aliceTorpor TORPOR), Bob=0, Charles=0
                actorPrince.set(Attributes.LOCKED, false);
                View ancillaCard = addCard(t1, t1.alice(), "100065", Region.HAND, 0);
                t1.game().input().receive(t1.aliceExt(), ChooseGameAction.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .actionId("100065").subjectId(actorPrince.id()).providerId(ancillaCard.id()).build());
                passCancelWindow(t1.game());
                passAllBlocks(t1);
                drainEvents(t1.game());
                passEntireReferendumPhase(t1);
                t1.game().input().receive(t1.aliceExt(), CastVotes.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .sourceId(actorPrince.id()).side(VoteSide.FOR).amount(2).build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1);
                assertThat(t1.alice().pool()).isEqualTo(18); // 20 - 2 minions (READY + TORPOR)
                passEntireReferendumPhase(t1);

                // 3. Parity Shift: Bob has 25 > Alice 18 -> Bob loses 3, Alice gets 2, Charles
                // gets 1
                t1.bob().set(Attributes.POOL, 25);
                actorPrince.set(Attributes.LOCKED, false);
                View parityCard = addCard(t1, t1.alice(), "101353", Region.HAND, 0);
                t1.game().input().receive(t1.aliceExt(), ChooseGameAction.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .actionId("101353").subjectId(actorPrince.id()).providerId(parityCard.id()).build());
                passCancelWindow(t1.game());
                passAllBlocks(t1);
                t1.game().input().receive(t1.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .argumentName(Attributes.TARGET_PLAYER).value(t1.bob().id().toString()).build());
                t1.game().input().receive(t1.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .argumentName(Attributes.ALLOCATIONS)
                                .value(t1.alice().id() + "=2," + t1.charles().id() + "=1").build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1);
                t1.game().input().receive(t1.aliceExt(), CastVotes.builder()
                                .gameId(t1.game().id()).playerId(t1.alice().id())
                                .sourceId(actorPrince.id()).side(VoteSide.FOR).amount(2).build());
                drainEvents(t1.game());
                passEntireReferendumPhase(t1);
                assertThat(t1.bob().pool()).isEqualTo(22);
                assertThat(t1.alice().pool()).isEqualTo(20);
                assertThat(t1.charles().pool()).isEqualTo(20);
                passEntireReferendumPhase(t1);
        }

        @Test
        void shouldRunParentOnSuccessOnFailedReferendumAndExecuteAmiciNoctisAndEdgeLifecycle() {
                List<String> outcomeLog = new ArrayList<>();
                Table t = createTable(outcomeLog);
                View lasombraCardinal = addVampire(t, t.alice(), "996205", Region.READY, 4); // titled Cardinal (3
                                                                                             // votes), cap 9
                View lasombraUntitled = addVampire(t, t.alice(), "996204", Region.READY, 2); // untitled Lasombra
                View alicePrince = addVampire(t, t.alice(), "996201", Region.READY, 4);

                // 1. Failed referendum still resolves parent action as SUCCESSFUL -> ON_SUCCESS
                // runs
                View pol1 = addCard(t, t.alice(), "100065", Region.HAND, 0);
                View mod1 = addCard(t, t.alice(), TEST_ON_SUCCESS_MOD, Region.HAND, 1);
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100065").subjectId(alicePrince.id()).providerId(pol1.id()).build());
                passCancelWindow(t.game());
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId(TEST_ON_SUCCESS_MOD).subjectId(alicePrince.id()).providerId(mod1.id())
                                .build());
                passCancelWindow(t.game());
                passAllBlocks(t);
                drainEvents(t.game());

                // Pass PRE_POLLING, then Bob casts 2 AGAINST votes (1 FOR vs 2 AGAINST ->
                // FAILED referendum)
                passEntireReferendumPhase(t); // PRE_POLLING
                t.bob().set(Attributes.VOTES, 2);
                ReferendumView ref1 = t.game().view().currentReferendum().orElseThrow();
                t.game().input().receive(t.aliceExt(),
                                PassReferendumImpulse.builder().gameId(t.game().id()).playerId(t.alice().id()).build());
                drainEvents(t.game());
                t.game().input().receive(t.bobExt(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .sourceId(t.bob().id()).side(VoteSide.AGAINST).amount(2).build());
                drainEvents(t.game());
                passEntireReferendumPhase(t); // POLLING -> FAILED
                assertThat(ref1.outcome()).contains(ReferendumOutcome.FAILED);
                passEntireReferendumPhase(t); // POST_REFERENDUM -> Action resolves SUCCESSFUL
                assertThat(outcomeLog).containsExactly("ON_SUCCESS");
                assertThat(alicePrince.optionalBoolean(Attributes.LOCKED, false)).isFalse();

                // 2. Amici Noctis: Lasombra Cardinal passes Ancilla Empowerment by 5 -> max cap
                // = 2 Lasombra + 2 pool (titled) = 4
                View pol2 = addCard(t, t.alice(), "100065", Region.HAND, 0);
                View amiciCard = addCard(t, t.alice(), "102274", Region.HAND, 1);
                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .actionId("100065").subjectId(lasombraCardinal.id()).providerId(pol2.id()).build());
                passCancelWindow(t.game());
                passAllBlocks(t);
                drainEvents(t.game());
                passEntireReferendumPhase(t); // PRE_POLLING

                t.game().input().receive(t.aliceExt(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .sourceId(lasombraCardinal.id()).side(VoteSide.FOR).amount(3).build());
                t.game().input().receive(t.aliceExt(), CastVotes.builder()
                                .gameId(t.game().id()).playerId(t.alice().id())
                                .sourceId(alicePrince.id()).side(VoteSide.FOR).amount(2).build());
                drainEvents(t.game());
                passEntireReferendumPhase(t); // POLLING -> PASSED by 5 (Alice burned 3 pool from Ancilla -> 17 pool)
                assertThat(t.alice().pool()).isEqualTo(17);

                // Save/reload JSON mid-POST_REFERENDUM before playing Amici Noctis
                String savedJson = t.game().toJson();
                Game reloaded = new Game.Builder().environment(t.env()).fromJson(savedJson).build();
                reloaded.reconcile();

                PlayerView rAlice = reloaded.getView(t.alice().id(), PlayerView.class);
                View rCardinal = reloaded.getView(lasombraCardinal.id());
                View rUntitled = reloaded.getView(lasombraUntitled.id());
                View rAmici = reloaded.getView(amiciCard.id());

                reloaded.input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(reloaded.id()).playerId(rAlice.id())
                                .actionId("102274").subjectId(rCardinal.id()).providerId(rAmici.id()).build());
                reloaded.input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                                .gameId(reloaded.id()).playerId(rAlice.id())
                                .argumentName(Attributes.ALLOCATIONS)
                                .value(rCardinal.id() + "=1," + rUntitled.id() + "=1," + rAlice.id() + "=2").build());
                drainEvents(reloaded);
                passCancelWindow(reloaded);

                assertThat(rCardinal.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
                assertThat(rUntitled.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
                assertThat(rAlice.pool()).isEqualTo(19); // 17 + 2

                // 3. The Edge official lifecycle: bleed >= 1 grants Edge -> UNLOCK grants +1
                // pool once WITHOUT burning Edge -> oust clears Edge
                ReferendumView rRef = reloaded.view().currentReferendum().orElseThrow();
                while (reloaded.view().currentReferendum().isPresent()) {
                        UUID holder = rRef.impulsePlayerId().orElseThrow();
                        reloaded.input().receive(
                                        t.extFor(holder),
                                        PassReferendumImpulse.builder().gameId(reloaded.id()).playerId(holder).build());
                        drainEvents(reloaded);
                }
                reloaded.view().setPhase(Phase.MINION);
                drainEvents(reloaded);
                reloaded.view().setWindow(GameWindow.MINION_PHASE_ACTION);
                rUntitled.set(Attributes.LOCKED, false);
                reloaded.input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(reloaded.id()).playerId(rAlice.id())
                                .actionId(StandardGameActions.BLEED).subjectId(rUntitled.id()).build());
                drainEvents(reloaded);
                passCancelWindow(reloaded);

                ActionView bleedAction = reloaded.view().currentAction().orElseThrow();
                while (reloaded.view().currentAction().isPresent()) {
                        UUID holder = bleedAction.impulsePlayerId().orElseThrow();
                        if (bleedAction.state() == ActionState.SELECT_BLOCKERS
                                        && bleedAction.currentBlockingPlayerId().map(holder::equals).orElse(false)) {
                                reloaded.input().receive(t.extFor(holder), DeclineBlocks.builder()
                                                .gameId(reloaded.id()).playerId(holder).build());
                        } else {
                                reloaded.input().receive(t.extFor(holder), PassActionImpulse.builder()
                                                .gameId(reloaded.id()).playerId(holder).build());
                        }
                        drainEvents(reloaded);
                }
                assertThat(reloaded.view().edgeHolderId()).contains(rAlice.id());

                reloaded.view().setPhase(Phase.UNLOCK);
                drainEvents(reloaded);
                reloaded.input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(reloaded.id()).playerId(rAlice.id())
                                .actionId(StandardGameActions.EDGE_UNLOCK_POOL).build());
                drainEvents(reloaded);

                assertThat(rAlice.pool()).isEqualTo(20);
                assertThat(reloaded.view().edgeHolderId()).contains(rAlice.id()); // NOT burned in UNLOCK
                assertThat(reloaded.view().isEdgeUnlockUsed()).isTrue();
        }

        @Test
        void shouldKeepAttachmentsInactiveInUncontrolledAndReactivateOnInfluenceOut() {
                Table t = createTable(new ArrayList<>());
                // Use EntityType.CARD vampire in READY (like an influenced-out crypt card)
                View vamp = addCard(t, t.bob(), "996204", Region.READY, 0); // cap 5
                vamp.set(Attributes.BLOOD, 5);
                View laptop = addCard(t, t.bob(), "101073", Region.IN_PLAY, 0); // +1 bleed equipment
                vamp.attachView(laptop);
                t.game().reconcile();

                assertThat(vamp.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

                // Move vampire to UNCONTROLLED (e.g., via Banishment)
                vamp.set(Attributes.LOCKED, false);
                vamp.moveTo(Region.UNCONTROLLED);
                t.bob().reconcile();

                assertThat(vamp.region()).isEqualTo(Region.UNCONTROLLED);
                assertThat(laptop.region()).isEqualTo(Region.UNCONTROLLED);
                assertThat(laptop.attachedToId()).contains(vamp.id());
                assertThat(vamp.attachedViews()).containsExactly(laptop);
                assertThat(t.bob().uncontrolled()).extracting(View::id).containsExactly(vamp.id());
                assertThat(vamp.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

                // Verify client serialization keeps attachment face-up & linked to host for both owner and opponent
                var serializer = net.vekn.vtes.client.ClientStateSerializer.create();
                var bobEntities = serializer.project(t.game(), t.bob().id(),
                                net.vekn.vtes.client.ClientSerializationMode.ALL).entities().stream()
                                .collect(java.util.stream.Collectors.toMap(
                                                net.vekn.vtes.client.ClientEntity::id, e -> e));
                var aliceEntities = serializer.project(t.game(), t.alice().id(),
                                net.vekn.vtes.client.ClientSerializationMode.ALL).entities().stream()
                                .collect(java.util.stream.Collectors.toMap(
                                                net.vekn.vtes.client.ClientEntity::id, e -> e));

                assertThat(bobEntities.get(laptop.id()).region()).isEqualTo(Region.UNCONTROLLED);
                assertThat(bobEntities.get(laptop.id()).cardId()).isEqualTo("101073");
                assertThat(bobEntities.get(laptop.id()).attributes()).containsEntry(Attributes.ATTACHED_TO, vamp.id().toString());
                assertThat(aliceEntities.get(vamp.id()).cardId()).isNull();
                assertThat(aliceEntities.get(laptop.id()).cardId()).isEqualTo("101073");
                assertThat(aliceEntities.get(laptop.id()).attributes()).containsEntry(Attributes.ATTACHED_TO, vamp.id().toString());

                // Influence the vampire back out -> attachment returns to IN_PLAY and resumes working
                t.game().view().setActivePlayer(t.bob().id());
                t.game().view().setPhase(Phase.INFLUENCE);
                drainEvents(t.game());

                t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                                .gameId(t.game().id()).playerId(t.bob().id())
                                .actionId(StandardGameActions.INFLUENCE_OUT).subjectId(vamp.id()).build());
                drainEvents(t.game());

                assertThat(vamp.region()).isEqualTo(Region.READY);
                assertThat(laptop.region()).isEqualTo(Region.IN_PLAY);
                assertThat(laptop.attachedToId()).contains(vamp.id());
                assertThat(vamp.attachedViews()).containsExactly(laptop);
                assertThat(vamp.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        }
}
