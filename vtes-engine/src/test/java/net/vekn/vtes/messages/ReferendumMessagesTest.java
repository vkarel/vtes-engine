package net.vekn.vtes.messages;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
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
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReferendumMessagesTest {

    private static final String TEST_POL_ID = "995100";

    private record Fixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            PlayerView charles,
            UUID charlesExtId,
            View alicePrince,
            View bobPriscus,
            View charlesJusticar,
            View polCard,
            View aliceLibCard) {
    }

    private Fixture createFixture() {
        GameActionDefinitionBuilder polBuilder = GameActionDefinitionBuilder.create(TEST_POL_ID)
                .name("Test Message Political")
                .cardId(TEST_POL_ID)
                .political(ReferendumDefinition.builder()
                        .resolvePassed((g, r) -> r.action().ifPresent(a -> StandardGameActions.gainActingPlayerPool(a, 1))));
        Card polCardDef = CardBuilder.create(TEST_POL_ID)
                .name("Test Message Political")
                .type("Political Action")
                .gameAction(polBuilder)
                .build();
        Card princeDef = CardBuilder.create("995201")
                .name("Test Prince")
                .type("Vampire")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .build();
        Card priscusDef = CardBuilder.create("995202")
                .name("Test Priscus")
                .type("Vampire")
                .capacity(7)
                .group(1)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .build();
        Card justicarDef = CardBuilder.create("995203")
                .name("Test Justicar")
                .type("Vampire")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .build();

        Cards base = StandardCards.create();
        Map<String, Card> map = new java.util.HashMap<>();
        map.put(polCardDef.id(), polCardDef);
        map.put(princeDef.id(), princeDef);
        map.put(priscusDef.id(), priscusDef);
        map.put(justicarDef.id(), justicarDef);
        map.put("100001", base.byId("100001"));
        map.put("101896", base.byId("101896"));
        Cards customCards = new CardsRepository(map);

        Environment env = Environment.builder()
                .cards(customCards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(customCards))
                .actionDefinitions(StandardGameActions.actionDefinitions(customCards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(customCards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(customCards))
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
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);
        PlayerView charles = game.getView(charlesE.id(), PlayerView.class);

        View alicePrince = addMinion(game, alice, princeDef.id());
        View bobPriscus = addMinion(game, bob, priscusDef.id());
        View charlesJusticar = addMinion(game, charles, justicarDef.id());
        View polCard = addCard(game, alice, polCardDef.id(), Region.HAND, 0);
        View aliceLibCard = addCard(game, alice, "100001", Region.HAND, 1);

        return new Fixture(
                game,
                alice, aliceExt,
                bob, bobExt,
                charles, charlesExt,
                alicePrince, bobPriscus, charlesJusticar, polCard, aliceLibCard);
    }

    private static View addMinion(Game game, PlayerView owner, String cardId) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private static View addCard(Game game, PlayerView owner, String cardId, Region region, int index) {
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

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private UUID externalIdFor(Fixture f, UUID playerId) {
        if (f.alice().id().equals(playerId)) {
            return f.aliceExtId();
        }
        if (f.bob().id().equals(playerId)) {
            return f.bobExtId();
        }
        return f.charlesExtId();
    }

    private void startPrePollingReferendum(Fixture f) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(TEST_POL_ID)
                .subjectId(f.alicePrince().id())
                .providerId(f.polCard().id())
                .build());
        while (f.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                && f.game().view().priorityPlayerId().isPresent()) {
            f.game().view().passCancelPriority();
        }
        drainEvents(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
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
        drainEvents(f.game());
    }

    @Test
    void shouldBuildValidateNullsSerializeAndRegisterJsonSubTypes() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID sourceId = UUID.randomUUID();

        CastVotes minionVotes = CastVotes.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(sourceId)
                .side(VoteSide.FOR)
                .amount(2)
                .build();
        assertThat(minionVotes.gameId()).isEqualTo(gameId);
        assertThat(minionVotes.playerId()).isEqualTo(playerId);
        assertThat(minionVotes.sourceId()).isEqualTo(sourceId);
        assertThat(minionVotes.side()).isEqualTo(VoteSide.FOR);
        assertThat(minionVotes.amount()).isEqualTo(2);
        assertThat(minionVotes.burnEdge()).isFalse();

        CastVotes edgeVote = CastVotes.builder()
                .gameId(gameId)
                .playerId(playerId)
                .side(VoteSide.AGAINST)
                .burnEdge()
                .build();
        assertThat(edgeVote.sourceId()).isNull();
        assertThat(edgeVote.amount()).isEqualTo(1);
        assertThat(edgeVote.burnEdge()).isTrue();
        assertThat(edgeVote.side()).isEqualTo(VoteSide.AGAINST);

        CastBallot ballot = CastBallot.builder()
                .gameId(gameId)
                .playerId(playerId)
                .minionId(sourceId)
                .side(VoteSide.FOR)
                .build();
        assertThat(ballot.minionId()).isEqualTo(sourceId);
        assertThat(ballot.side()).isEqualTo(VoteSide.FOR);

        PassReferendumImpulse pass = PassReferendumImpulse.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertThat(pass.gameId()).isEqualTo(gameId);
        assertThat(pass.playerId()).isEqualTo(playerId);

        assertThatThrownBy(() -> CastVotes.builder().gameId(gameId).playerId(playerId).side(VoteSide.FOR).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("SourceId is required");
        assertThatThrownBy(() -> CastVotes.builder()
                .gameId(gameId).playerId(playerId).side(VoteSide.FOR).sourceId(sourceId).amount(0).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 1");
        assertThatThrownBy(() -> CastVotes.builder()
                .gameId(gameId).playerId(playerId).side(VoteSide.FOR).burnEdge(true).amount(2).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exactly 1");
        assertThatThrownBy(() -> CastBallot.builder().gameId(gameId).playerId(playerId).side(VoteSide.FOR).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("MinionId is null");
        assertThatThrownBy(() -> PassReferendumImpulse.builder().playerId(playerId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("GameId is null");

        JsonSubTypes subTypes = GameMessage.class.getAnnotation(JsonSubTypes.class);
        assertThat(subTypes).isNotNull();
        List<String> typeNames = Arrays.stream(subTypes.value()).map(JsonSubTypes.Type::name).toList();
        assertThat(typeNames).contains("CAST_VOTES", "CAST_BALLOT", "PASS_REFERENDUM_IMPULSE");

        ObjectMapper mapper = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build()
                .objectMapper();
        assertThat(mapper.writeValueAsString(minionVotes)).contains("CAST_VOTES");
        assertThat(mapper.writeValueAsString(ballot)).contains("CAST_BALLOT");
        assertThat(mapper.writeValueAsString(pass)).contains("PASS_REFERENDUM_IMPULSE");
    }

    @Test
    void shouldRejectNullMessagesAndMissingActiveReferendum() {
        Fixture f = createFixture();
        GameMessageHandler handler = new GameMessageHandler(f.game());

        assertThatThrownBy(() -> handler.handleCastVotes(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handleCastBallot(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handlePassReferendumImpulse(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .sourceId(f.alicePrince().id()).side(VoteSide.FOR).amount(1).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active referendum");
        assertThatThrownBy(() -> f.game().input().receive(
                f.bobExtId(),
                CastBallot.builder()
                        .gameId(f.game().id()).playerId(f.bob().id())
                        .minionId(f.bobPriscus().id()).side(VoteSide.FOR).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active referendum");
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                PassReferendumImpulse.builder()
                        .gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active referendum");
    }

    @Test
    void shouldValidateGuardsAndDispatchReferendumMessagesThroughPollingAndPostReferendum() {
        Fixture f = createFixture();
        startPrePollingReferendum(f);

        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        assertThat(ref.state()).isEqualTo(ReferendumState.PRE_POLLING);

        // Voting fails in PRE_POLLING
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .sourceId(f.alicePrince().id()).side(VoteSide.FOR).amount(1).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside POLLING");

        // Non-impulse player cannot pass
        assertThatThrownBy(() -> f.game().input().receive(
                f.bobExtId(),
                PassReferendumImpulse.builder()
                        .gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold referendum impulse");

        // Pass PRE_POLLING around the table
        for (int i = 0; i < 3; i++) {
            UUID holder = ref.impulsePlayerId().orElseThrow();
            f.game().input().receive(
                    externalIdFor(f, holder),
                    PassReferendumImpulse.builder().gameId(f.game().id()).playerId(holder).build());
            drainEvents(f.game());
        }
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        // Open CANCEL_WINDOW blocks referendum impulse passing
        addCard(f.game(), f.alice(), "101896", Region.HAND, 2);
        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                PassReferendumImpulse.builder()
                        .gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window");
        f.game().view().setWindow(GameWindow.REFERENDUM_POLLING);

        // Reject invalid CastVotes & CastBallot calls synchronously
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .sourceId(f.charlesJusticar().id()).side(VoteSide.FOR).amount(1).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not control voting minion");
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .sourceId(f.aliceLibCard().id()).side(VoteSide.FOR).amount(1).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not a minion");
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .sourceId(f.alicePrince().id()).side(VoteSide.FOR).amount(3).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Insufficient available votes");
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .side(VoteSide.FOR).burnEdge().build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cannot burn The Edge");
        assertThatThrownBy(() -> f.game().input().receive(
                f.aliceExtId(),
                CastBallot.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .minionId(f.alicePrince().id()).side(VoteSide.FOR).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("no available Priscus ballot");

        // Alice casts 2 Prince votes FOR + passes
        f.game().input().receive(
                f.aliceExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.alice().id())
                        .sourceId(f.alicePrince().id()).side(VoteSide.FOR).amount(2).build());
        drainEvents(f.game());
        f.game().input().receive(
                f.aliceExtId(),
                PassReferendumImpulse.builder().gameId(f.game().id()).playerId(f.alice().id()).build());
        drainEvents(f.game());

        // Bob casts 1 Priscus ballot FOR (+3 effective block) + passes
        f.game().input().receive(
                f.bobExtId(),
                CastBallot.builder()
                        .gameId(f.game().id()).playerId(f.bob().id())
                        .minionId(f.bobPriscus().id()).side(VoteSide.FOR).build());
        drainEvents(f.game());
        f.game().input().receive(
                f.bobExtId(),
                PassReferendumImpulse.builder().gameId(f.game().id()).playerId(f.bob().id()).build());
        drainEvents(f.game());

        // Charles casts 3 Justicar votes AGAINST and burns The Edge (1 AGAINST) -> 5 FOR vs 4 AGAINST
        f.game().view().setEdgeHolder(f.charles().id());
        f.game().input().receive(
                f.charlesExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.charles().id())
                        .sourceId(f.charlesJusticar().id()).side(VoteSide.AGAINST).amount(3).build());
        drainEvents(f.game());
        f.game().input().receive(
                f.charlesExtId(),
                CastVotes.builder()
                        .gameId(f.game().id()).playerId(f.charles().id())
                        .side(VoteSide.AGAINST).burnEdge().build());
        drainEvents(f.game());
        assertThat(ref.effectiveVotesFor()).isEqualTo(6);
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(4);

        // Charles, Alice, Bob pass -> RESOLVING -> PASSED by 1 -> Alice gains 1 pool -> POST_REFERENDUM
        for (int i = 0; i < 3; i++) {
            UUID holder = ref.impulsePlayerId().orElseThrow();
            f.game().input().receive(
                    externalIdFor(f, holder),
                    PassReferendumImpulse.builder().gameId(f.game().id()).playerId(holder).build());
            drainEvents(f.game());
        }
        assertThat(ref.outcome()).contains(ReferendumOutcome.PASSED);
        assertThat(ref.passedBy()).isEqualTo(2);
        assertThat(f.alice().pool()).isEqualTo(21);
        assertThat(ref.state()).isEqualTo(ReferendumState.POST_REFERENDUM);

        // Pass POST_REFERENDUM around -> resolves parent action and returns to MINION_PHASE_ACTION
        for (int i = 0; i < 3; i++) {
            UUID holder = ref.impulsePlayerId().orElseThrow();
            f.game().input().receive(
                    externalIdFor(f, holder),
                    PassReferendumImpulse.builder().gameId(f.game().id()).playerId(holder).build());
            drainEvents(f.game());
        }
        assertThat(f.game().view().currentReferendum()).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }

    @Test
    void shouldGrantInherentPoliticalStealthAndSupportCastVotesAndBallotGameActions() {
        Fixture f = createFixture();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(TEST_POL_ID).subjectId(f.alicePrince().id()).providerId(f.polCard().id()).build());
        drainEvents(f.game());
        while (f.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            f.game().view().passCancelPriority();
            drainEvents(f.game());
        }

        ActionView politicalAction = f.game().view().currentAction().orElseThrow();
        assertThat(politicalAction.stealth()).isEqualTo(1);

        // Pass through action declaration & block windows -> enters PRE_POLLING -> POLLING
        for (int i = 0; i < 20 && f.game().view().currentReferendum().isEmpty(); i++) {
            UUID holder = politicalAction.impulsePlayerId().orElseThrow();
            f.game().input().receive(externalIdFor(f, holder),
                    PassActionImpulse.builder().gameId(f.game().id()).playerId(holder).build());
            drainEvents(f.game());
        }
        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        for (int i = 0; i < 3; i++) {
            UUID holder = ref.impulsePlayerId().orElseThrow();
            f.game().input().receive(externalIdFor(f, holder),
                    PassReferendumImpulse.builder().gameId(f.game().id()).playerId(holder).build());
            drainEvents(f.game());
        }
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);
        assertThat(ref.impulsePlayerId()).contains(f.alice().id());

        // Alice casts 2 minion votes FOR via standard_cast_votes game action
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CAST_VOTES).subjectId(f.alicePrince().id()).build());
        drainEvents(f.game());
        UUID castVotesGaId = f.game().view().currentGameAction().orElseThrow().id();
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .gameActionId(castVotesGaId).argumentName(Attributes.VOTE_SIDE).value("FOR").build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .gameActionId(castVotesGaId).argumentName(Attributes.AMOUNT).value("2").build());
        drainEvents(f.game());

        assertThat(ref.castVotesFor()).isEqualTo(2);
        assertThat(ref.effectiveVotesFor()).isEqualTo(3);

        // Alice passes to Bob, who casts a Priscus ballot AGAINST via standard_cast_ballot game action
        f.game().input().receive(f.aliceExtId(),
                PassReferendumImpulse.builder().gameId(f.game().id()).playerId(f.alice().id()).build());
        drainEvents(f.game());
        assertThat(ref.impulsePlayerId()).contains(f.bob().id());

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.CAST_BALLOT).subjectId(f.bobPriscus().id()).build());
        drainEvents(f.game());
        UUID castBallotGaId = f.game().view().currentGameAction().orElseThrow().id();
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .gameActionId(castBallotGaId).argumentName(Attributes.VOTE_SIDE).value("AGAINST").build());
        drainEvents(f.game());

        assertThat(ref.ballotsAgainst()).isEqualTo(1);
        assertThat(ref.priscusVotesAgainst()).isEqualTo(3);
    }
}
