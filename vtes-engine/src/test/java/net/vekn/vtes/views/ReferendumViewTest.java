package net.vekn.vtes.views;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.definitions.ReferendumDefinitionsRepository;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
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
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReferendumViewTest {

    private static final String TEST_POLITICAL_ID = "991001";
    private static final String TEST_TERMLESS_POL_ID = "991002";
    private static final String TEST_EXTRA_VOTES_MOD_ID = "991003";

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            PlayerView bob,
            PlayerView charles,
            View alicePrince,
            View bobPriscus,
            View charlesPriscus,
            View charlesTorporPrince,
            View politicalCardInHand) {
    }

    private Table createTable() {
        List<String> resolvedRefs = new java.util.ArrayList<>();
        GameActionDefinitionBuilder targetedPolBuilder = GameActionDefinitionBuilder.create(TEST_POLITICAL_ID)
                .name("Test Targeted Political")
                .cardId(TEST_POLITICAL_ID)
                .political(ReferendumDefinition.builder()
                        .termValidator(Attributes.TARGET_PLAYER, (a, v) -> true)
                        .resolvePassed((g, ref) -> {
                            resolvedRefs.add("PASSED:" + ref.passedBy());
                            ref.targetPlayer().ifPresent(p -> StandardGameActions.payPool(g, p, 3));
                        })
                        .resolveFailed((g, ref) -> resolvedRefs.add("FAILED")));

        GameActionDefinitionBuilder simplePolBuilder = GameActionDefinitionBuilder.create(TEST_TERMLESS_POL_ID)
                .name("Test Termless Political")
                .cardId(TEST_TERMLESS_POL_ID)
                .political(ReferendumDefinition.builder()
                        .resolvePassed((g, ref) -> StandardGameActions.gainActingPlayerPool(ref.action().orElseThrow(), 2)));

        GameActionDefinitionBuilder voteModBuilder = GameActionDefinitionBuilder.create(TEST_EXTRA_VOTES_MOD_ID)
                .name("Bonus Votes")
                .cardId(TEST_EXTRA_VOTES_MOD_ID)
                .modifier(ActionEffectDefinition.modifier()
                        .onAttach((g, a, e) -> e.set(Attributes.VOTES, 4)));

        var cardTargetedPol = CardBuilder.create(TEST_POLITICAL_ID)
                .name("Test Targeted Political")
                .type("Political Action")
                .gameAction(targetedPolBuilder)
                .build();
        var cardSimplePol = CardBuilder.create(TEST_TERMLESS_POL_ID)
                .name("Test Termless Political")
                .type("Political Action")
                .gameAction(simplePolBuilder)
                .build();
        var cardVoteMod = CardBuilder.create(TEST_EXTRA_VOTES_MOD_ID)
                .name("Bonus Votes")
                .type("Action Modifier")
                .gameAction(voteModBuilder)
                .build();

        var vPrince = CardBuilder.create("990201")
                .name("Alice Prince")
                .type("Vampire")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .build();
        var vPriscus = CardBuilder.create("990202")
                .name("Priscus Elder")
                .type("Vampire")
                .capacity(7)
                .group(1)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .build();
        var vJusticar = CardBuilder.create("990203")
                .name("Charles Justicar")
                .type("Vampire")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .build();

        Cards baseCards = StandardCards.create();
        Map<String, net.vekn.vtes.cards.Card> cardMap = new java.util.HashMap<>();
        cardMap.put(TEST_POLITICAL_ID, cardTargetedPol);
        cardMap.put(TEST_TERMLESS_POL_ID, cardSimplePol);
        cardMap.put(TEST_EXTRA_VOTES_MOD_ID, cardVoteMod);
        cardMap.put(vPrince.id(), vPrince);
        cardMap.put(vPriscus.id(), vPriscus);
        cardMap.put(vJusticar.id(), vJusticar);
        for (String id : List.of("200001", "200002")) {
            cardMap.put(id, baseCards.byId(id));
        }
        Cards customCards = new CardsRepository(cardMap);

        Environment env = Environment.builder()
                .cards(customCards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(customCards))
                .actionDefinitions(StandardGameActions.actionDefinitions(customCards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(customCards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(customCards))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, UUID.randomUUID());
        Entity bobE = EntityUtils.player("Bob", gameId, UUID.randomUUID());
        Entity charlesE = EntityUtils.player("Charles", gameId, UUID.randomUUID());
        for (Entity p : List.of(aliceE, bobE, charlesE)) {
            p.set(Attributes.POOL, "20");
            p.set(Attributes.HAND_SIZE, "7");
            p.set(Attributes.MASTER_ACTIONS, "1");
            p.set(Attributes.TRANSFERS, "4");
            p.set(Attributes.OUSTED, "false");
        }
        // Seating: Alice -> Bob -> Charles -> Alice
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

        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);
        PlayerView charles = game.getView(charlesE.id(), PlayerView.class);

        View alicePrince = addMinion(game, alice, "990201", Region.READY, 6);
        View bobPriscus = addMinion(game, bob, "990202", Region.READY, 5);
        View charlesPriscus = addMinion(game, charles, "990202", Region.READY, 5);
        View charlesTorporPrince = addMinion(game, charles, "990201", Region.TORPOR, 3);
        View polCard = addCard(game, alice, TEST_POLITICAL_ID, Region.HAND, 0);

        return new Table(env, game, alice, bob, charles, alicePrince, bobPriscus, charlesPriscus,
                charlesTorporPrince, polCard);
    }

    private View addMinion(Game game, PlayerView owner, String cardId, Region region, int blood) {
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

    private View addCard(Game game, PlayerView owner, String cardId, Region region, int index) {
        Entity e = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain queue
        }
    }

    private ActionView declarePoliticalAction(Table t, String actionDefId, View cardView) {
        GameActionView ga = t.game().view().newGameAction(ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(actionDefId)
                .subjectId(t.alicePrince().id())
                .providerId(cardView.id())
                .build());
        assertThat(ga.id()).isNotNull();
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                && t.game().view().priorityPlayerId().isPresent()) {
            t.game().view().passCancelPriority();
        }
        drainEvents(t.game());
        assertThat(t.game().view().currentGameAction()).isEmpty();
        return t.game().view().currentAction().orElseThrow();
    }

    private void advancePastAllBlocksToReferendumTerms(Table t, ActionView action) {
        assertThat(action.actionKind()).isEqualTo(ActionKind.POLITICAL);
        assertThat(action.isDirected()).isFalse();
        assertThat(action.blockingOrder()).containsExactly(t.bob().id(), t.charles().id());

        while (action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || action.state() == ActionState.MODIFY_ACTION
                || action.state() == ActionState.SELECT_BLOCKERS) {
            UUID holder = action.impulsePlayerId().orElseThrow();
            if (action.currentBlockingPlayerId().map(holder::equals).orElse(false)) {
                action.declineBlocks(holder);
            } else {
                action.passImpulse(holder);
            }
        }
        while (action.state() == ActionState.BLOCKS_DECLINED) {
            action.passImpulse(action.impulsePlayerId().orElseThrow());
        }
        assertThat(action.state()).isEqualTo(ActionState.REFERENDUM);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_TERMS);
    }

    @Test
    void shouldValidateReferendumDefinitionAndBuilderInvariants() {
        assertThatThrownBy(() -> ReferendumDefinition.builder().build())
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ReferendumDefinition.builder(" ").build())
                .isInstanceOf(IllegalStateException.class);
        ReferendumDefinition def = ReferendumDefinition.builder("ref_custom").build();
        assertThat(def.id()).isEqualTo("ref_custom");
        assertThat(def.termsGameActionId()).isEqualTo("ref_custom:terms");
        assertThat(def.hasPassedResolver()).isFalse();
        assertThat(def.hasFailedResolver()).isFalse();

        ReferendumDefinitionsRepository repo = new ReferendumDefinitionsRepository(List.of(def));
        assertThat(repo.byId("ref_custom")).isSameAs(def);
        assertThat(repo.findById("missing")).isEmpty();
        assertThatThrownBy(() -> repo.byId("missing")).isInstanceOf(NoSuchElementException.class);

        Table t = createTable();
        assertThatThrownBy(() -> ReferendumView.builder(t.game())
                .callingPlayerId(t.alice().id())
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(() -> ReferendumView.builder(t.game())
                .referendumDefinitionId("unknown_ref")
                .callingPlayerId(t.alice().id())
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(() -> ReferendumView.builder(t.game())
                .referendumDefinitionId(TEST_POLITICAL_ID)
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);
    }

    @Test
    void shouldCalculateVotesPriscusBallotsAbstentionAndEdgeBurnAccurately() {
        Table t = createTable();
        ActionView action = declarePoliticalAction(t, TEST_POLITICAL_ID, t.politicalCardInHand());
        advancePastAllBlocksToReferendumTerms(t, action);

        GameActionView termsAction = t.game().view().currentGameAction().orElseThrow();
        termsAction.handleArgument(Attributes.TARGET_PLAYER, t.bob().id().toString());
        drainEvents(t.game());

        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref.state()).isEqualTo(ReferendumState.PRE_POLLING);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_PRE_POLLING);
        assertThat(ref.targetPlayerId()).contains(t.bob().id());

        // Minion vote counts: Prince=2, Torpor Prince=0, Priscus=0 votes / 1 ballot
        assertThat(ref.totalVotesForMinion(t.alicePrince())).isEqualTo(2);
        assertThat(ref.totalVotesForMinion(t.charlesTorporPrince())).isZero();
        assertThat(ref.totalVotesForMinion(t.bobPriscus())).isZero();
        assertThat(ref.totalBallotsForMinion(t.bobPriscus())).isEqualTo(1);
        assertThat(ref.totalBallotsForMinion(t.alicePrince())).isZero();

        // Direct player votes & attribute effects
        t.alicePrince().addAttributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 1, "+1 vote perm"));
        t.alice().addAttributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 2, "+2 Methuselah votes"));
        assertThat(ref.totalVotesForMinion(t.alicePrince())).isEqualTo(3);
        assertThat(ref.totalVotesForPlayer(t.alice())).isEqualTo(2);

        // Pass pre-polling around the table
        ref.passImpulse(t.alice().id());
        ref.passImpulse(t.bob().id());
        ref.passImpulse(t.charles().id());
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_POLLING);

        // Vampire must cast all available votes on one side (partial vote is rejected)
        assertThatThrownBy(() -> ref.castVotes(t.alice().id(), t.alicePrince().id(), VoteSide.FOR, 2, false))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("must cast all available votes");
        ref.castVotes(t.alice().id(), t.alicePrince().id(), VoteSide.FOR, 3, false);
        assertThat(ref.availableVotesForMinion(t.alicePrince())).isZero();
        ref.castVotes(t.alice().id(), t.alice().id(), VoteSide.FOR, 1, false);
        ref.castVotes(t.alice().id(), t.alice().id(), VoteSide.AGAINST, 1, false);
        assertThat(ref.availableVotesForPlayer(t.alice())).isZero();
        assertThatThrownBy(() -> ref.castVotes(t.alice().id(), t.alice().id(), VoteSide.FOR, 1, false))
                .isInstanceOf(EngineInvalidArgumentException.class);
        ref.passImpulse(t.alice().id());

        // Bob casts Priscus ballot FOR (+3 FOR) and burns The Edge for 1 FOR
        t.game().view().setEdgeHolder(t.bob().id());
        assertThat(ref.canBurnEdgeForVote(t.bob().id())).isTrue();
        ref.castBallot(t.bob().id(), t.bobPriscus().id(), VoteSide.FOR);
        ref.castVotes(t.bob().id(), null, VoteSide.FOR, 1, true);
        assertThat(ref.isEdgeBurned()).isTrue();
        assertThat(t.game().view().edgeHolderId()).isEmpty();
        assertThat(ref.effectiveVotesFor()).isEqualTo(1 + 3 + 1 + 1 + 3);
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(1);
        assertThat(ref.playersWhoVotedForOnly()).containsExactly(t.bob().id());
        ref.passImpulse(t.bob().id());

        // Charles ties Priscus sub-referendum with 1 AGAINST ballot -> Priscus block drops to 0
        ref.castBallot(t.charles().id(), t.charlesPriscus().id(), VoteSide.AGAINST);
        assertThat(ref.priscusVotesFor()).isZero();
        assertThat(ref.priscusVotesAgainst()).isZero();
        assertThat(ref.effectiveVotesFor()).isEqualTo(6);
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(1);

        // Cancel Charles's Priscus ballot via abstention (Scalpel Tongue): Bob wins Priscus block back!
        ref.cancelMinionVotesAndAbstain(t.charlesPriscus().id());
        assertThat(ref.isMinionAbstaining(t.charlesPriscus().id())).isTrue();
        assertThat(ref.ballotsAgainst()).isZero();
        assertThat(ref.priscusVotesFor()).isEqualTo(3);
        assertThat(ref.totalBallotsForMinion(t.charlesPriscus())).isZero();
        ref.passImpulse(t.charles().id());

        // Alice and Bob pass consecutively -> RESOLVING
        ref.passImpulse(t.alice().id());
        ref.passImpulse(t.bob().id());
        assertThat(ref.state()).isEqualTo(ReferendumState.RESOLVING);
        drainEvents(t.game());

        // Referendum PASSED by 9 - 1 = 8; Bob burned 3 pool; POST_REFERENDUM opens
        assertThat(ref.outcome()).contains(ReferendumOutcome.PASSED);
        assertThat(ref.passedBy()).isEqualTo(8);
        assertThat(t.bob().pool()).isEqualTo(17);
        assertThat(ref.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_POST);

        // Full-table passes in POST_REFERENDUM finish action
        ref.passImpulse(t.alice().id());
        ref.passImpulse(t.bob().id());
        ref.passImpulse(t.charles().id());
        drainEvents(t.game());

        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(t.politicalCardInHand().region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldCancelReferendumReturnCardUnlockActorAndSerializeStateRoundTrip() {
        Table t = createTable();
        ActionView action = declarePoliticalAction(t, TEST_POLITICAL_ID, t.politicalCardInHand());
        advancePastAllBlocksToReferendumTerms(t, action);

        GameActionView termsAction = t.game().view().currentGameAction().orElseThrow();
        termsAction.handleArgument(Attributes.TARGET_PLAYER, t.charles().id().toString());
        drainEvents(t.game());

        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        ref.passImpulse(t.alice().id());
        ref.passImpulse(t.bob().id());
        ref.passImpulse(t.charles().id());
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        // Cast 2 votes FOR and save/reload JSON mid-POLLING
        ref.castVotes(t.alice().id(), t.alicePrince().id(), VoteSide.FOR, 2, false);
        String savedJson = t.game().toJson();
        Game reloaded = new Game.Builder()
                .environment(t.env())
                .fromJson(savedJson)
                .build();
        reloaded.reconcile();

        ReferendumView reloadedRef = reloaded.view().currentReferendum().orElseThrow();
        assertThat(reloadedRef.state()).isEqualTo(ReferendumState.POLLING);
        assertThat(reloadedRef.castVotesFor()).isEqualTo(2);
        assertThat(reloadedRef.availableVotesForMinion(reloaded.getView(t.alicePrince().id()))).isZero();
        assertThat(reloadedRef.targetPlayerId()).contains(t.charles().id());

        // Cancel on reloaded game (simulating Delaying Tactics)
        reloadedRef.cancel();
        drainEvents(reloaded);

        assertThat(reloaded.view().currentReferendum()).isEmpty();
        assertThat(reloaded.view().currentAction()).isEmpty();
        assertThat(reloaded.view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(reloaded.getView(t.alicePrince().id()).optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(reloaded.getView(t.politicalCardInHand().id()).region()).isEqualTo(Region.HAND);
        assertThat(reloaded.getView(t.charles().id(), PlayerView.class).pool()).isEqualTo(20);
    }

    @Test
    void shouldStartTermlessReferendumImmediatelyAndManageEdgeUnlockAndOust() {
        Table t = createTable();
        View termlessCard = addCard(t.game(), t.alice(), TEST_TERMLESS_POL_ID, Region.HAND, 1);

        // Termless political action automatically skips REFERENDUM_TERMS once ready
        ActionView action = declarePoliticalAction(t, TEST_TERMLESS_POL_ID, termlessCard);
        advancePastAllBlocksToReferendumTerms(t, action);
        drainEvents(t.game());

        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref.state()).isEqualTo(ReferendumState.PRE_POLLING);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_PRE_POLLING);

        // Edge cleared on oust
        t.game().view().setEdgeHolder(t.charles().id());
        t.game().view().oustPlayer(t.charles());
        assertThat(t.game().view().edgeHolderId()).isEmpty();

        // Edge unlock pool action works once per unlock phase without burning The Edge
        ReferendumView current = t.game().view().currentReferendum().orElseThrow();
        current.passImpulse(t.alice().id());
        current.passImpulse(t.bob().id());
        current.passImpulse(t.alice().id());
        current.passImpulse(t.bob().id());
        drainEvents(t.game());
        assertThat(current.outcome()).contains(ReferendumOutcome.PASSED);
        current.passImpulse(t.alice().id());
        current.passImpulse(t.bob().id());
        drainEvents(t.game());
        assertThat(t.game().view().currentAction()).isEmpty();

        t.game().view().setEdgeHolder(t.alice().id());
        t.game().view().setPhase(Phase.UNLOCK);
        drainEvents(t.game());
        assertThat(t.alice().usableGameActions())
                .anyMatch(def -> StandardGameActions.EDGE_UNLOCK_POOL.equals(def.id()));
        t.game().view().newGameAction(ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.EDGE_UNLOCK_POOL)
                .build());
        drainEvents(t.game());

        assertThat(t.alice().pool()).isEqualTo(23);
        assertThat(t.game().view().edgeHolderId()).contains(t.alice().id());
        assertThat(t.game().view().isEdgeUnlockUsed()).isTrue();
        assertThat(t.alice().usableGameActions())
                .noneMatch(def -> StandardGameActions.EDGE_UNLOCK_POOL.equals(def.id()));
    }

    @Test
    void callingPlayerShouldFailFastWhenEntityMissing() {
        Table t = createTable();
        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId(TEST_TERMLESS_POL_ID)
                .callingPlayerId(t.alice().id())
                .build();
        assertThat(ref.callingPlayer()).isEqualTo(t.alice());

        ref.set(Attributes.CALLING_PLAYER, UUID.randomUUID());
        assertThatThrownBy(ref::callingPlayer)
                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class);
    }
}
