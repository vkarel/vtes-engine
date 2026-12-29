package net.vekn.vtes.client;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.*;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying typed context projections ({@link ClientGameAction},
 * {@link ClientAction}, {@link ClientReferendum}, {@link ClientCombat}), public
 * {@link Region#AS_IS_PLAYED} card visibility, and viewer-scoped {@link ClientPrompts} across
 * all interactive VTES windows.
 */
class ClientContextAndPromptsProjectionTest {

    private record Table(
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private static Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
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

        return new Table(
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private static View addMinion(Game game, PlayerView controller, String cardId, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        controller.reconcile();
        return game.getView(e.id());
    }

    private static View addHandCard(Game game, PlayerView controller, String cardId, int index) {
        Entity e = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(e);
        controller.reconcile();
        return game.getView(e.id());
    }

    private static void drain(Game game) {
        while (game.handleEvent()) {
            // drain queue
        }
    }

    private static void passAllCancelPriority(Game game) {
        drain(game);
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayerId));
            drain(game);
        }
    }

    @Test
    void shouldProjectGameActionActionContextAndPromptsThroughBlockAttemptAndResolution() {
        Table t = createTable();
        View actor = addMinion(t.game(), t.alice(), "201557", 5);
        View blocker = addMinion(t.game(), t.bob(), "201529", 6);
        Entity uncVamp = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "200010")
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.BLOOD, 0)
                .build();
        t.game().registerEntity(uncVamp);
        View publicTrust = addHandCard(t.game(), t.alice(), "101513", 0);
        View conditioning = addHandCard(t.game(), t.alice(), "100401", 1); // +1 stealth/bleed mod
        t.game().clearDirty();

        ClientStateSerializer serializer = ClientStateSerializer.create();

        // 1. Alice initiates Public Trust superior (requires targetCard argument, auto-targets prey)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101513_2")
                .subjectId(actor.id())
                .providerId(publicTrust.id())
                .build());
        drain(t.game());

        ClientGameUpdate aliceGather = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        ClientGameUpdate bobGather = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        ClientGameUpdate specGather = serializer.project(t.game(), (UUID) null, ClientSerializationMode.ALL);

        assertThat(aliceGather.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceGather.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobGather.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobGather.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(specGather.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(specGather.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceGather.gameAction()).isNotNull();
        assertThat(aliceGather.gameAction().gameActionId()).isEqualTo("101513_2");
        assertThat(aliceGather.gameAction().state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
        assertThat(aliceGather.gameAction().currentArgumentName()).isEqualTo(Attributes.TARGET_CARD);
        assertThat(aliceGather.prompts().argumentPrompt()).isNotNull();
        assertThat(aliceGather.prompts().argumentPrompt().argumentName()).isEqualTo(Attributes.TARGET_CARD);
        assertThat(bobGather.prompts().argumentPrompt()).isNull();
        assertThat(specGather.prompts()).isNull();
        // Card played from hand stays hidden from opponents while still gathering arguments
        assertThat(bobGather.entities()).noneMatch(e -> e.id().equals(publicTrust.id()));

        // Provide argument -> enters CANCEL_WINDOW with Bob holding priority/impulse while Alice remains active
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .gameActionId(aliceGather.gameAction().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(uncVamp.id().toString())
                .build());
        drain(t.game());
        ClientGameUpdate cancelWindow = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(cancelWindow.entities())
                .anySatisfy(e -> {
                    assertThat(e.id()).isEqualTo(publicTrust.id());
                    assertThat(e.region()).isEqualTo(Region.AS_IS_PLAYED);
                });
        assertThat(cancelWindow.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(cancelWindow.game().impulsePlayerId()).isEqualTo(t.bob().id());

        // Resolve cancel window into ongoing ClientAction (AS_THE_ACTION_IS_ANNOUNCED)
        passAllCancelPriority(t.game());
        t.game().clearDirty();

        ClientGameUpdate aliceSelect = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(aliceSelect.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceSelect.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceSelect.action()).isNotNull();
        assertThat(aliceSelect.action().actionKind()).isEqualTo(ActionKind.BLEED);
        assertThat(aliceSelect.action().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(aliceSelect.action().actingMinionId()).isEqualTo(actor.id());
        assertThat(aliceSelect.action().targetPlayerId()).isEqualTo(t.bob().id());
        assertThat(aliceSelect.action().bleedAmount()).isEqualTo(3);
        assertThat(aliceSelect.prompts().actionPrompt()).isNotNull();
        assertThat(aliceSelect.prompts().actionPrompt().canPassImpulse()).isTrue();
        assertThat(aliceSelect.prompts().actionPrompt().eligibleBlockerIds()).isEmpty();

        // Alice passes impulse -> DIRTY delta refreshes ClientGame.impulsePlayerId to Bob while Alice remains active
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());

        ClientGameUpdate bobSelectDelta = serializer.project(t.game(), t.bob(), ClientSerializationMode.DIRTY);
        assertThat(bobSelectDelta.game()).isNotNull();
        assertThat(bobSelectDelta.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobSelectDelta.game().impulsePlayerId()).isEqualTo(t.bob().id());
        assertThat(bobSelectDelta.prompts().actionPrompt()).isNotNull();
        assertThat(bobSelectDelta.prompts().actionPrompt().eligibleBlockerIds()).containsExactly(blocker.id());
        assertThat(bobSelectDelta.prompts().actionPrompt().canDeclineBlocks()).isTrue();
        assertThat(bobSelectDelta.prompts().actionPrompt().canCeaseBlock()).isFalse();
        t.game().clearDirty();

        // Bob declares block -> BLOCK_ATTEMPT
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .minionId(blocker.id())
                .build());
        drain(t.game());

        ClientGameUpdate bobAttempt = serializer.project(t.game(), t.bob(), ClientSerializationMode.DIRTY);
        assertThat(bobAttempt.action().state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(bobAttempt.action().blockingMinionId()).isEqualTo(blocker.id());
        // At 0 intercept >= 0 stealth, blocking player cannot cease or decline, but may pass impulse
        assertThat(bobAttempt.prompts().actionPrompt().canPassImpulse()).isTrue();
        assertThat(bobAttempt.prompts().actionPrompt().canCeaseBlock()).isFalse();
        assertThat(bobAttempt.prompts().actionPrompt().canDeclineBlocks()).isFalse();
        assertThat(bobAttempt.prompts().actionPrompt().canDeclareBlocked()).isFalse();
        t.game().clearDirty();

        // Bob passes -> Alice gets BLOCK_ATTEMPT with canDeclareBlocked == true and canPassImpulse == false (0 intercept >= 0 stealth)
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        ClientGameUpdate aliceAttempt = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(aliceAttempt.prompts().actionPrompt().canDeclareBlocked()).isTrue();
        assertThat(aliceAttempt.prompts().actionPrompt().canPassImpulse()).isFalse();

        // Alice plays Conditioning (+2 bleed at sup / limited bleed mod? Conditioning is 100401)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100401")
                .subjectId(actor.id())
                .providerId(conditioning.id())
                .build());
        passAllCancelPriority(t.game());
        t.game().clearDirty();

        ClientGameUpdate withMod = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(withMod.action().effects()).hasSize(1);
        assertThat(withMod.action().effects().getFirst().effectKind()).isEqualTo(GameActionType.MODIFIER);
        assertThat(withMod.action().bleedAmount()).isGreaterThan(3);

        // Raise stealth above intercept so Alice can pass impulse -> Bob must add intercept or cease/decline (cannot pass)
        t.game().view().currentAction().orElseThrow().set(Attributes.STEALTH, 1);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());

        ClientGameUpdate bobLosingAttempt = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobLosingAttempt.prompts().actionPrompt().canPassImpulse()).isFalse();
        assertThat(bobLosingAttempt.prompts().actionPrompt().canCeaseBlock()).isTrue();
        assertThat(bobLosingAttempt.prompts().actionPrompt().canDeclineBlocks()).isTrue();

        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        // Final impulse pass in BLOCKS_DECLINED resolves the action
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        ClientGameUpdate afterResolve = serializer.project(t.game(), t.alice(), ClientSerializationMode.DIRTY);
        assertThat(afterResolve.action()).isNull();
        assertThat(afterResolve.prompts().isEmpty()).isTrue();
    }

    @Test
    void shouldProjectReferendumContextAndVotingAndBallotPrompts() {
        Table t = createTable();
        // Prince Alexa Draper (2 votes) for Alice; Priscus Khin Aye (1 ballot) for Bob
        View prince = addMinion(t.game(), t.alice(), "201529", 6);
        View priscus = addMinion(t.game(), t.bob(), "201760", 6);
        View political = addHandCard(t.game(), t.alice(), "100065", 0); // Ancilla Empowerment
        t.game().view().setEdgeHolder(t.alice().id());
        t.alice().set(Attributes.VOTES, 1);

        // Initiate Political Action -> pass blocks -> enters Referendum PRE_POLLING
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100065")
                .subjectId(prince.id())
                .providerId(political.id())
                .build());
        passAllCancelPriority(t.game());

        // Pass SELECT_BLOCKERS: Alice passes, Bob must decide to block or decline (cannot pass impulse)
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate bobSelectBlockers = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobSelectBlockers.prompts()).isNotNull();
        assertThat(bobSelectBlockers.prompts().actionPrompt()).isNotNull();
        assertThat(bobSelectBlockers.prompts().actionPrompt().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bobSelectBlockers.prompts().actionPrompt().canPassImpulse()).isFalse();
        assertThat(bobSelectBlockers.prompts().actionPrompt().canDeclineBlocks()).isTrue();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        ClientGameUpdate prePolling = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(prePolling.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(prePolling.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(prePolling.referendum()).isNotNull();
        assertThat(prePolling.referendum().state()).isEqualTo(ReferendumState.PRE_POLLING);
        assertThat(prePolling.prompts().referendumPrompt()).isNotNull();
        assertThat(prePolling.prompts().referendumPrompt().canPassImpulse()).isTrue();
        assertThat(prePolling.prompts().referendumPrompt().availablePlayerVotes()).isZero();
        assertThat(prePolling.prompts().referendumPrompt().availableMinionVotes()).isEmpty();

        // Advance PRE_POLLING -> POLLING
        t.game().input().receive(t.aliceExt(), PassReferendumImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassReferendumImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        ClientGameUpdate alicePolling = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(alicePolling.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(alicePolling.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(alicePolling.referendum().state()).isEqualTo(ReferendumState.POLLING);
        assertThat(alicePolling.prompts().referendumPrompt().canBurnEdge()).isTrue();
        assertThat(alicePolling.prompts().referendumPrompt().availablePlayerVotes()).isEqualTo(1);
        assertThat(alicePolling.prompts().referendumPrompt().availableMinionVotes())
                .containsExactly(new ClientVoteSource(prince.id(), 2));
        assertThat(alicePolling.prompts().referendumPrompt().availableBallotMinionIds()).isEmpty();

        // Alice casts Prince's 2 votes FOR and passes to Bob
        t.game().input().receive(t.aliceExt(), CastVotes.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .sourceId(prince.id())
                .side(VoteSide.FOR)
                .amount(2)
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassReferendumImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());

        ClientGameUpdate bobPolling = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobPolling.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobPolling.game().impulsePlayerId()).isEqualTo(t.bob().id());
        assertThat(bobPolling.prompts().referendumPrompt().canBurnEdge()).isFalse();
        assertThat(bobPolling.prompts().referendumPrompt().availableBallotMinionIds())
                .containsExactly(priscus.id());
        assertThat(bobPolling.referendum().castVotes())
                .containsExactly(new ClientCastVote("MINION", prince.id(), t.alice().id(), VoteSide.FOR, 2));

        // Bob casts Priscus ballot AGAINST
        t.game().input().receive(t.bobExt(), CastBallot.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .minionId(priscus.id())
                .side(VoteSide.AGAINST)
                .build());
        drain(t.game());

        ClientGameUpdate spectator = serializer.project(t.game(), (UUID) null, ClientSerializationMode.ALL);
        assertThat(spectator.prompts()).isNull();
        assertThat(spectator.referendum().castVotes()).hasSize(1);
        assertThat(spectator.referendum().castBallots())
                .containsExactly(new ClientCastBallot(priscus.id(), t.bob().id(), VoteSide.AGAINST));
        assertThat(spectator.referendum().priscusVotesAgainst()).isEqualTo(3);
        assertThat(spectator.referendum().effectiveVotesFor()).isEqualTo(3);
        assertThat(spectator.referendum().effectiveVotesAgainst()).isEqualTo(3);
    }

    @Test
    void shouldProjectCombatStepsStrikesPreventionAndPressPrompts() {
        Table t = createTable();
        View actor = addMinion(t.game(), t.alice(), "201760", 6);
        View defender = addMinion(t.game(), t.bob(), "201529", 6);
        View bumsRush = addHandCard(t.game(), t.alice(), "100266", 0);
        View tornSignpost = addHandCard(t.game(), t.alice(), "101993", 1);
        View boxedIn = addHandCard(t.game(), t.alice(), "100244", 2);
        View magnum = addHandCard(t.game(), t.bob(), "100001", 0);
        View skinOfSteel = addHandCard(t.game(), t.bob(), "101792", 1);

        // Give Bob an equipped .44 Magnum weapon card directly in play attached to defender
        Entity magnumEquip = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.bob().id())
                .attribute(Attributes.CONTROLLER, t.bob().id())
                .attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build();
        t.game().registerEntity(magnumEquip);
        defender.attachView(t.game().getView(magnumEquip.id()));
        magnum.moveTo(Region.ASH_HEAP);
        t.bob().reconcile();

        // Alice plays Bum's Rush targeting defender -> unblockable/pass -> BEFORE_RANGE combat
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100266")
                .subjectId(actor.id())
                .providerId(bumsRush.id())
                .build());
        drain(t.game());
        UUID gaId = t.game().view().currentGameAction().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .gameActionId(gaId)
                .argumentName(Attributes.TARGET_MINION)
                .value(defender.id().toString())
                .build());
        passAllCancelPriority(t.game());

        // Decline blocks -> BLOCKS_DECLINED -> resolve Bum's Rush into Combat BEFORE_RANGE
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        // Alice plays Torn Signpost [POT] (strength = 3) before range, then advance BEFORE_RANGE -> DETERMINE_RANGE
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101993_2")
                .subjectId(actor.id())
                .providerId(tornSignpost.id())
                .build());
        passAllCancelPriority(t.game());
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());

        // In DETERMINE_RANGE: Alice passes -> Bob gets optional Magnum maneuver to LONG
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate bobRange = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobRange.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobRange.game().impulsePlayerId()).isEqualTo(t.bob().id());
        assertThat(bobRange.combat().step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        assertThat(bobRange.prompts().combatPrompt().maneuverOptions())
                .anySatisfy(opt -> {
                    assertThat(opt.sourceId()).isEqualTo(magnumEquip.id());
                    assertThat(opt.targetRange()).isEqualTo(CombatRange.LONG);
                    assertThat(opt.mandatory()).isFalse();
                });

        // Bob skips maneuver (keeps CLOSE so Torn Signpost hand strike hits) -> BEFORE_STRIKES -> CHOOSE_STRIKES
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        ClientGameUpdate aliceChoose = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(aliceChoose.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceChoose.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceChoose.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(aliceChoose.combat().actingStrength()).isEqualTo(3);
        assertThat(aliceChoose.combat().combatLog())
                .anySatisfy(entry -> {
                    assertThat(entry.kind()).isEqualTo("CARD");
                    assertThat(entry.actorMinionId()).isEqualTo(actor.id());
                    assertThat(entry.message()).contains("Torn Signpost");
                    assertThat(entry.message()).contains("[POT]");
                });
        assertThat(aliceChoose.prompts().combatPrompt().canPassImpulse()).isFalse();
        assertThat(aliceChoose.prompts().combatPrompt().strikeOptions())
                .extracting(ClientStrikeOption::kind)
                .contains(StrikeKind.HAND_STRIKE);

        // Alice declares HAND_STRIKE -> Bob sees WEAPON_STRIKE (.44 Magnum) + actingDeclaredStrike
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .kind(StrikeKind.HAND_STRIKE)
                .build());
        drain(t.game());

        ClientGameUpdate bobChoose = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobChoose.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobChoose.game().impulsePlayerId()).isEqualTo(t.bob().id());
        assertThat(bobChoose.combat().actingDeclaredStrike().kind()).isEqualTo(StrikeKind.HAND_STRIKE);
        assertThat(bobChoose.prompts().combatPrompt().strikeOptions())
                .anySatisfy(opt -> {
                    assertThat(opt.kind()).isEqualTo(StrikeKind.WEAPON_STRIKE);
                    assertThat(opt.weaponCardId()).isEqualTo(magnumEquip.id());
                });

        // Bob declares HAND_STRIKE -> enters DAMAGE_RESOLUTION; Bob plays Skin of Steel (101792) -> preventionOptions
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE)
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("101792")
                .subjectId(defender.id())
                .providerId(skinOfSteel.id())
                .build());
        passAllCancelPriority(t.game());
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());

        ClientGameUpdate bobDamage = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobDamage.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(bobDamage.combat().pendingDamagePackets()).hasSize(2);
        ClientDamagePacket defenderPacket = bobDamage.combat().pendingDamagePackets().stream()
                .filter(p -> p.targetMinionId().equals(defender.id()))
                .findFirst()
                .orElseThrow();
        assertThat(defenderPacket.remaining()).isEqualTo(3);
        assertThat(bobDamage.prompts().combatPrompt().preventionOptions()).isNotEmpty();
        ClientPreventionOption prevOpt = bobDamage.prompts().combatPrompt().preventionOptions().getFirst();
        assertThat(prevOpt.targetPacketIds())
                .containsExactly(defenderPacket.packetId());

        // Prevent 2 damage -> resolve remaining passes through GAIN_ADDITIONAL_STRIKE -> PRESS
        t.game().input().receive(t.bobExt(), PreventDamage.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .sourceId(prevOpt.sourceId())
                .grantId(prevOpt.grantId())
                .packetId(prevOpt.targetPacketIds().getFirst())
                .amount(2)
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        // Pass GAIN_ADDITIONAL_STRIKE -> PRESS
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        // In PRESS step, Alice plays Boxed In -> immediately presses to CONTINUE and passes impulse to Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100244")
                .subjectId(actor.id())
                .providerId(boxedIn.id())
                .build());
        passAllCancelPriority(t.game());

        ClientGameUpdate pressAfter = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(pressAfter.combat().step()).isEqualTo(CombatStep.PRESS);
        assertThat(pressAfter.combat().pressContinues()).isTrue();
        assertThat(pressAfter.combat().impulsePlayerId()).isEqualTo(t.bob().id());
    }

    @Test
    void shouldProjectCancelMasterStackAndClearResolvedMasterCard() {
        Table t = createTable();
        View vampire = addMinion(t.game(), t.alice(), "201557", 5);
        View auspexCard = addHandCard(t.game(), t.alice(), "100114", 0);
        View suddenCard = addHandCard(t.game(), t.bob(), "101896", 0);

        t.game().view().setActivePlayer(t.alice().id());
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.game().clearDirty();

        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Alice plays Auspex Master card and selects target vampire -> opens CANCEL_WINDOW for Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100114")
                .subjectId(auspexCard.id())
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .gameActionId(t.game().view().currentGameAction().orElseThrow().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(vampire.id().toString())
                .build());
        drain(t.game());

        assertThat(auspexCard.region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t.game().clearDirty();

        // Bob plays Sudden Reversal on top of Auspex -> gameActionStack has [Auspex, Sudden Reversal]
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("101896")
                .subjectId(suddenCard.id())
                .build());
        drain(t.game());

        ClientGameUpdate stackUpdate = serializer.project(t.game(), t.alice(), ClientSerializationMode.DIRTY);
        assertThat(stackUpdate.contextUpdated()).isTrue();
        assertThat(stackUpdate.gameAction()).isNotNull();
        assertThat(stackUpdate.gameAction().gameActionId()).isEqualTo("101896");
        assertThat(stackUpdate.gameActionStack())
                .extracting(ClientGameAction::gameActionId)
                .containsExactly("100114", "101896");
        assertThat(suddenCard.region()).isEqualTo(Region.AS_IS_PLAYED);
        t.game().clearDirty();

        // Pass cancel priority so Sudden Reversal cancels Auspex and both cards move to ASH_HEAP
        passAllCancelPriority(t.game());

        ClientGameUpdate resolvedUpdate = serializer.project(t.game(), t.alice(), ClientSerializationMode.DIRTY);
        assertThat(resolvedUpdate.contextUpdated()).isTrue();
        assertThat(resolvedUpdate.gameAction()).isNull();
        assertThat(resolvedUpdate.gameActionStack()).isNull();
        assertThat(auspexCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(suddenCard.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void cardModeProjectedThroughCancelWindowAndOngoingAction() {
        Table t = createTable();
        View actor = addMinion(t.game(), t.alice(), "201557", 6);
        View blocker = addMinion(t.game(), t.bob(), "201529", 6);
        View governCard = addHandCard(t.game(), t.alice(), "100845", 0);
        View conditioningCard = addHandCard(t.game(), t.alice(), "100401", 1);
        t.game().clearDirty();

        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Alice chooses inferior Govern the Unaligned ([dom]) -> opens CANCEL_WINDOW
        ClientGameUpdate initial = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        ClientEntity actorDto = initial.entities().stream()
                .filter(e -> actor.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        ClientChooseAction governInf = actorDto.usableGameActions().stream()
                .filter(a -> governCard.id().equals(a.providerId()) && "inferior".equals(a.effectLevel()))
                .findFirst()
                .orElseThrow();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(governInf.actionId())
                .subjectId(actor.id())
                .providerId(governCard.id())
                .build());
        drain(t.game());

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        // Both Alice and Bob see inferior mode + [dom] on ClientGameAction during CANCEL_WINDOW
        ClientGameUpdate bobCancelSnap = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(bobCancelSnap.gameAction()).isNotNull();
        assertThat(bobCancelSnap.gameAction().effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(bobCancelSnap.gameAction().disciplines()).containsExactly("dom");
        assertThat(bobCancelSnap.gameActionStack()).hasSize(1);
        assertThat(bobCancelSnap.gameActionStack().get(0).effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(bobCancelSnap.gameActionStack().get(0).disciplines()).containsExactly("dom");

        // Close cancel window -> ongoing ActionView inherits inferior effectLevel
        passAllCancelPriority(t.game());
        assertThat(t.game().view().currentAction()).isPresent();

        ClientGameUpdate actionSnap = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(actionSnap.action()).isNotNull();
        assertThat(actionSnap.action().effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(actionSnap.action().disciplines()).containsExactly("dom");
        assertThat(blocker.id()).isNotNull();

        // Pass AS_THE_ACTION_IS_ANNOUNCED impulse to reach SELECT_BLOCKERS, then Bob declines blocks
        while (t.game().view().currentAction().map(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED)
                .orElse(false)) {
            UUID imp = t.game().view().currentAction().orElseThrow().impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(t.game().id())
                    .playerId(imp)
                    .build());
            drain(t.game());
        }

        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        ClientGameUpdate aliceActionSnap = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        ClientEntity actorDuringAction = aliceActionSnap.entities().stream()
                .filter(e -> actor.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        ClientChooseAction condSup = actorDuringAction.usableGameActions().stream()
                .filter(a -> conditioningCard.id().equals(a.providerId()) && "superior".equals(a.effectLevel()))
                .findFirst()
                .orElseThrow();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(condSup.actionId())
                .subjectId(actor.id())
                .providerId(conditioningCard.id())
                .build());
        drain(t.game());

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        ClientGameUpdate modCancelSnap = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(modCancelSnap.gameAction()).isNotNull();
        assertThat(modCancelSnap.gameAction().effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(modCancelSnap.gameAction().disciplines()).containsExactly("DOM");
        assertThat(modCancelSnap.action()).isNotNull();
        assertThat(modCancelSnap.action().effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);

        // Close cancel window -> attached ActionEffect inherits superior effectLevel
        passAllCancelPriority(t.game());
        ClientGameUpdate afterModSnap = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        assertThat(afterModSnap.action()).isNotNull();
        assertThat(afterModSnap.action().effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(afterModSnap.action().disciplines()).containsExactly("dom");
        assertThat(afterModSnap.action().effects()).hasSize(1);
        assertThat(afterModSnap.action().effects().get(0).effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(afterModSnap.action().effects().get(0).disciplines()).containsExactly("DOM");
        assertThat(afterModSnap.action().bleedAmount()).isEqualTo(6); // 1 base + 2 Govern [dom] + 3 Conditioning [DOM]
        assertThat(afterModSnap.action().bleedAmountExplanations())
                .isNotNull()
                .anyMatch(e -> e.contains("Base bleed: 1"))
                .anyMatch(e -> e.contains("Govern") || e.contains("+2"))
                .anyMatch(e -> e.contains("Conditioning"));
    }

    @Test
    void shouldProjectCommittedStrikeAndPreviewDamageForMagnumAndMeiaLua() {
        Table t = createTable();
        View actor = addMinion(t.game(), t.alice(), "201557", 6);
        actor.set(net.vekn.vtes.cards.Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        actor.set(net.vekn.vtes.cards.Disciplines.POTENCE, DisciplineLevel.SUPERIOR);
        actor.set(Attributes.STRENGTH, 3);
        View defender = addMinion(t.game(), t.bob(), "200012", 6);

        // 1. .44 Magnum maneuver -> CHOOSE_STRIKES projects strikeCommitted=true with sole WEAPON_STRIKE
        Entity magnumE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build();
        t.game().registerEntity(magnumE);
        View magnum = t.game().getView(magnumE.id());
        actor.attachView(magnum);
        t.alice().reconcile();
        CombatView combat1 = CombatView.createStandalone(t.game(), actor.id(), defender.id());
        t.game().reconcile();
        // Advance BEFORE_RANGE -> DETERMINE_RANGE
        while (combat1.step() != CombatStep.DETERMINE_RANGE) {
            combat1.passImpulse(combat1.impulsePlayerId().orElseThrow());
        }
        combat1.declareManeuver(t.alice().id(), magnum.id(), "100001:maneuver", CombatRange.LONG);
        while (combat1.step() != CombatStep.CHOOSE_STRIKES) {
            combat1.passImpulse(combat1.impulsePlayerId().orElseThrow());
        }

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate magnumPromptUpdate = serializer.project(
                t.game(), t.alice(), ClientSerializationMode.ALL);
        ClientCombatPrompt magnumPrompt = magnumPromptUpdate.prompts().combatPrompt();
        assertThat(magnumPrompt.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(magnumPrompt.strikeCommitted()).isTrue();
        assertThat(magnumPrompt.strikeOptions()).hasSize(1);
        assertThat(magnumPrompt.strikeOptions().get(0).kind()).isEqualTo(StrikeKind.WEAPON_STRIKE);
        assertThat(magnumPrompt.strikeOptions().get(0).weaponCardId()).isEqualTo(magnum.id());

        // End combat1 cleanly and detach magnum
        combat1.enterEndOfCombat();
        combat1.passImpulse(t.alice().id());
        combat1.passImpulse(t.bob().id());
        drain(t.game());
        actor.detachView(magnum);
        magnum.moveTo(Region.ASH_HEAP);

        // 2. Meia Lua [CEL][POT] -> additional strike pass projects strikeCommitted=true & hand strike damage=5 (3+2)
        View meiaLua = addHandCard(t.game(), t.alice(), "102385", 0);
        Entity libE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "100199")
                .attribute(Attributes.REGION, Region.LIBRARY)
                .attribute(Attributes.INDEX, 0)
                .build();
        t.game().registerEntity(libE);
        t.alice().reconcile();
        CombatView combat2 = CombatView.createStandalone(t.game(), actor.id(), defender.id());
        t.game().reconcile();
        combat2.passImpulse(t.alice().id());
        combat2.passImpulse(t.bob().id()); // -> DETERMINE_RANGE
        combat2.passImpulse(t.alice().id());
        combat2.passImpulse(t.bob().id()); // -> BEFORE_STRIKES
        combat2.passImpulse(t.alice().id());
        combat2.passImpulse(t.bob().id()); // -> CHOOSE_STRIKES

        // Alice plays Meia Lua [CEL][POT] (index 2 -> 102385_3)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102385_3")
                .subjectId(actor.id())
                .providerId(meiaLua.id())
                .build());
        passAllCancelPriority(t.game());

        // Bob chooses plain hand strike -> pass 0 resolves (dodged) -> GAIN_ADDITIONAL_STRIKE
        combat2.chooseStrike(t.bob().id(), StrikeKind.HAND_STRIKE, null, null, null, false, false);
        assertThat(combat2.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(combat2.additionalStrikes(actor.id())).isEqualTo(1);

        // Pass GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES pass 1
        combat2.passImpulse(t.alice().id());
        combat2.passImpulse(t.bob().id());
        assertThat(combat2.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat2.strikePass()).isEqualTo(1);

        ClientGameUpdate meiaLuaPromptUpdate = serializer.project(
                t.game(), t.alice(), ClientSerializationMode.ALL);
        ClientCombatPrompt meiaLuaPrompt = meiaLuaPromptUpdate.prompts().combatPrompt();
        assertThat(meiaLuaPrompt.strikeCommitted()).isTrue();
        assertThat(meiaLuaPrompt.strikeOptions()).hasSize(1);
        assertThat(meiaLuaPrompt.strikeOptions().get(0).kind()).isEqualTo(StrikeKind.HAND_STRIKE);
        assertThat(meiaLuaPrompt.strikeOptions().get(0).damage()).isEqualTo(5);
    }

    @Test
    void shouldProjectNormalizedClanInDirtyDeltasWhenClanImpersonationAttachesAndBurns() {
        Table t = createTable();
        View actor = addMinion(t.game(), t.alice(), "200135", 6); // Arika (Ventrue)
        View ci = addHandCard(t.game(), t.alice(), "100353", 0);   // Clan Impersonation
        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Baseline: Ventrue
        ClientGameUpdate initial = serializer.project(t.game(), t.bob(), ClientSerializationMode.ALL);
        ClientEntity initialActor = initial.entities().stream()
                .filter(e -> actor.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(initialActor.evaluatedAttributes().get(Attributes.CLAN).value()).isEqualTo("Ventrue");
        t.game().clearDirty();

        // Play Clan Impersonation choosing enum constant "DAUGHTER_OF_CACOPHONY"
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100353")
                .subjectId(actor.id())
                .providerId(ci.id())
                .build());
        drain(t.game());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.CLAN)
                .value("DAUGHTER_OF_CACOPHONY")
                .build());
        passAllCancelPriority(t.game());
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());
        t.game().clearDirty();

        // Pass BLOCKS_DECLINED -> resolves Clan Impersonation and attaches to actor
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        drain(t.game());
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .build());
        drain(t.game());

        assertThat(ci.attachedToId()).contains(actor.id());

        // DIRTY projection for opponent Bob includes actor with normalized canonical display clan name
        ClientGameUpdate bobDirty = serializer.project(t.game(), t.bob(), ClientSerializationMode.DIRTY);
        ClientEntity bobActor = bobDirty.entities().stream()
                .filter(e -> actor.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(bobActor.evaluatedAttributes().get(Attributes.CLAN).value())
                .isEqualTo("Daughter of Cacophony");
        assertThat(bobActor.evaluatedAttributes().get(Attributes.CLAN).explanations())
                .anyMatch(exp -> exp.contains("Clan Impersonation (Daughter of Cacophony)"));

        // In-place mutation of attached Clan Impersonation refreshes host vampire in DIRTY delta too
        t.game().clearDirty();
        ci.set(Attributes.CLAN, "VENTRUE_ANTITRIBU");
        ClientGameUpdate bobMutated = serializer.project(t.game(), t.bob(), ClientSerializationMode.DIRTY);
        ClientEntity bobMutatedActor = bobMutated.entities().stream()
                .filter(e -> actor.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(bobMutatedActor.evaluatedAttributes().get(Attributes.CLAN).value())
                .isEqualTo("Ventrue antitribu");

        // Burning Clan Impersonation restores Ventrue in DIRTY delta
        t.game().clearDirty();
        net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(t.game(), ci);
        ClientGameUpdate bobAfterBurn = serializer.project(t.game(), t.bob(), ClientSerializationMode.DIRTY);
        ClientEntity bobRestoredActor = bobAfterBurn.entities().stream()
                .filter(e -> actor.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(bobRestoredActor.evaluatedAttributes().get(Attributes.CLAN).value())
                .isEqualTo("Ventrue");
    }

    @Test
    void shouldProjectMinionVoteAndBallotModifiersOnEvaluatedAttributes() {
        Table t = createTable();
        // Anastasz di Zagreb (200078, Tremere Justicar; -1 vote if another Justicar is ready)
        // + Madame Guil (200896, Toreador Justicar)
        Entity anastaszE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "200078")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 8)
                .attribute(Attributes.PERMANENT_VOTE_BONUS, 2)
                .build();
        t.game().registerEntity(anastaszE);
        addMinion(t.game(), t.bob(), "200896", 10);
        // Aziz (200155): +1 vote per status counter
        View aziz = addMinion(t.game(), t.alice(), "200155", 10);
        aziz.set(net.vekn.vtes.cards.crypt.CryptCardsAmToAz.AZIZ_STATUS_COUNTERS, 2);
        // Gratiano (200534, Sabbat Priscus): +1 additional Priscus ballot from card text
        View gratiano = addMinion(t.game(), t.alice(), "200534", 8);
        t.game().reconcile();

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate snap = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);

        ClientEntity anastaszProj = snap.entities().stream()
                .filter(e -> anastaszE.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(anastaszProj.evaluatedAttributes().get(Attributes.VOTES)).isNotNull();
        // +2 permanent votes - 1 Anastasz other-Justicar penalty = +1
        assertThat(anastaszProj.evaluatedAttributes().get(Attributes.VOTES).value()).isEqualTo("1");
        assertThat(anastaszProj.evaluatedAttributes().get(Attributes.VOTES).explanations())
                .anyMatch(e -> e.contains("permanent votes"))
                .anyMatch(e -> e.contains("-1 vote from Anastasz"));

        ClientEntity azizProj = snap.entities().stream()
                .filter(e -> aziz.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(azizProj.evaluatedAttributes().get(Attributes.VOTES)).isNotNull();
        assertThat(azizProj.evaluatedAttributes().get(Attributes.VOTES).value()).isEqualTo("2");
        assertThat(azizProj.evaluatedAttributes().get(Attributes.VOTES).explanations())
                .anyMatch(e -> e.contains("+2 votes from Aziz"));

        ClientEntity gratianoProj = snap.entities().stream()
                .filter(e -> gratiano.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(gratianoProj.evaluatedAttributes().get("ballots")).isNotNull();
        assertThat(gratianoProj.evaluatedAttributes().get("ballots").value()).isEqualTo("1");
        assertThat(gratianoProj.evaluatedAttributes().get("ballots").explanations())
                .anyMatch(e -> e.contains("+1 ballot from Gratiano"));
    }
}
