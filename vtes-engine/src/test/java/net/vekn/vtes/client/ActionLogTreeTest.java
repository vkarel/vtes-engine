package net.vekn.vtes.client;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class ActionLogTreeTest {

    @Test
    void shouldRecordMasterAndCancelWindowAsTreeAndPersistAcrossJsonRoundTrip() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceEntity = EntityUtils.player("Alice", gameId);
        Entity bobEntity = EntityUtils.player("Bob", gameId);
        aliceEntity.set(Attributes.PREY, bobEntity.id().toString());
        aliceEntity.set(Attributes.PREDATOR, bobEntity.id().toString());
        bobEntity.set(Attributes.PREY, aliceEntity.id().toString());
        bobEntity.set(Attributes.PREDATOR, aliceEntity.id().toString());
        Entity masterCard = EntityUtils.card("100845", Region.HAND, aliceEntity.id());
        Entity cancelCard = EntityUtils.card("101894", Region.HAND, bobEntity.id());

        GameActionDefinition masterDef = GameActionDefinitionBuilder.create("100845")
                .name("Golconda: Inner Peace")
                .master()
                .assignable((g, s) -> s != null && s.type() == EntityType.CARD)
                .usable(CardRequirements.allOf(
                        CardRequirements.inPhase(Phase.MASTER),
                        CardRequirements.isActivePlayer(),
                        CardRequirements.inRegion(Region.HAND)))
                .evaluate((g, ga) -> {
                })
                .build();
        GameActionDefinition cancelDef = GameActionDefinitionBuilder.create("101894")
                .name("Sudden Reversal")
                .masterOutOfTurn()
                .assignable((g, s) -> s != null && s.type() == EntityType.CARD)
                .usable(CardRequirements.allOf(
                        CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                        CardRequirements.inRegion(Region.HAND)))
                .evaluate((g, ga) -> ga.cancelParent())
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        masterDef, cancelDef, StandardGameActions.passCancelPriority())))
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceEntity)
                .entity(bobEntity)
                .entity(masterCard)
                .entity(cancelCard)
                .build();
        game.reconcile();
        GameView gameView = game.view();
        gameView.setActivePlayer(aliceEntity.id());
        gameView.setPhase(Phase.MASTER);
        game.handleAllEvents();
        game.clearDirty();

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        bob.set(Attributes.MASTER_ACTIONS, 1);
        game.clearDirty();

        game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId("100845")
                .providerId(masterCard.id())
                .build());
        game.handleAllEvents();

        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        ClientGameUpdate dirtyAfterMaster = env.clientStateSerializer()
                .project(game, alice.id(), ClientSerializationMode.DIRTY);
        assertThat(dirtyAfterMaster.actionLog()).hasSize(1);
        ClientActionLogEntry masterEntry = dirtyAfterMaster.actionLog().getFirst();
        assertThat(masterEntry.parentId()).isNull();
        assertThat(masterEntry.playerName()).isEqualTo("Alice");
        assertThat(masterEntry.minionName()).isNull();
        assertThat(masterEntry.actionType()).isEqualTo(GameActionType.MASTER);
        assertThat(masterEntry.cancelled()).isFalse();
        game.clearDirty();

        if (gameView.priorityPlayerId().map(alice.id()::equals).orElse(false)) {
            game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                    .gameId(gameId)
                    .playerId(alice.id())
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .build());
            game.handleAllEvents();
        }

        game.input().receive(bob.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(bob.id())
                .actionId("101894")
                .providerId(cancelCard.id())
                .build());
        game.handleAllEvents();

        for (int i = 0; i < 4 && gameView.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID priorityPlayerId = gameView.priorityPlayerId().orElseThrow();
            PlayerView priorityPlayer = game.getView(priorityPlayerId, PlayerView.class);
            game.input().receive(priorityPlayer.playerExternalId(), ChooseGameAction.builder()
                    .gameId(gameId)
                    .playerId(priorityPlayer.id())
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .build());
            game.handleAllEvents();
        }

        ClientGameUpdate fullUpdate = env.clientStateSerializer().project(game, alice.id(), ClientSerializationMode.ALL);
        assertThat(fullUpdate.actionLog()).hasSize(2);
        ClientActionLogEntry root = fullUpdate.actionLog().get(0);
        ClientActionLogEntry child = fullUpdate.actionLog().get(1);
        assertThat(root.id()).isEqualTo(masterEntry.id());
        assertThat(root.cancelled()).isTrue();
        assertThat(child.parentId()).isEqualTo(root.id());
        assertThat(child.playerName()).isEqualTo("Bob");
        assertThat(child.actionType()).isEqualTo(GameActionType.MASTER);

        Game reloaded = new Game.Builder()
                .environment(env)
                .id(gameId)
                .fromJson(game.toJson())
                .build();
        ClientGameUpdate reloadedUpdate = env.clientStateSerializer()
                .project(reloaded, alice.id(), ClientSerializationMode.ALL);
        assertThat(reloadedUpdate.actionLog()).hasSize(2);
        assertThat(reloadedUpdate.actionLog().get(1).parentId()).isEqualTo(root.id());
    }

    @Test
    void shouldNestModifiersAndReactionsUnderDeclaredActionRoot() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceEntity = EntityUtils.player("Alice", gameId);
        Entity bobEntity = EntityUtils.player("Bob", gameId);
        aliceEntity.set(Attributes.PREY, bobEntity.id().toString());
        aliceEntity.set(Attributes.PREDATOR, bobEntity.id().toString());
        bobEntity.set(Attributes.PREY, aliceEntity.id().toString());
        bobEntity.set(Attributes.PREDATOR, aliceEntity.id().toString());
        Entity actingVamp = EntityUtils.card("200016", Region.READY, aliceEntity.id());
        Entity blockerVamp = EntityUtils.card("200001", Region.READY, bobEntity.id());
        Entity modCard = EntityUtils.card("100397", Region.HAND, aliceEntity.id());
        Entity reactCard = EntityUtils.card("102137", Region.HAND, bobEntity.id());

        GameActionDefinition modDef = GameActionDefinitionBuilder.create("100397")
                .name("Conditioning")
                .modifier()
                .assignable(CardRequirements.isMinion())
                .usable((g, s) -> true)
                .evaluate((g, ga) -> {
                })
                .build();
        GameActionDefinition reactDef = GameActionDefinitionBuilder.create("102137")
                .name("Wake with Evening's Freshness")
                .reaction()
                .assignable(CardRequirements.isMinion())
                .usable((g, s) -> true)
                .evaluate((g, ga) -> {
                })
                .build();

        GameActionDefinitions baseDefs = StandardGameActions.create(StandardCards.create());
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        baseDefs.byId(StandardGameActions.BLEED),
                        StandardGameActions.passCancelPriority(),
                        modDef,
                        reactDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(
                        ActionEffectDefinition.builder("100397").modifier().build(),
                        ActionEffectDefinition.builder("102137").reaction().build())))
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceEntity)
                .entity(bobEntity)
                .entity(actingVamp)
                .entity(blockerVamp)
                .entity(modCard)
                .entity(reactCard)
                .build();
        game.reconcile();
        GameView gameView = game.view();
        gameView.setActivePlayer(aliceEntity.id());
        gameView.setPhase(Phase.MINION);
        game.handleAllEvents();

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        bob.set(Attributes.MASTER_ACTIONS, 1);
        game.clearDirty();

        // 1. Alice declares bleed with Adrianne and passes cancel window so ActionView starts
        game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actingVamp.id())
                .build());
        game.handleAllEvents();
        for (int i = 0; i < 4 && gameView.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID priorityPlayerId = gameView.priorityPlayerId().orElseThrow();
            PlayerView priorityPlayer = game.getView(priorityPlayerId, PlayerView.class);
            game.input().receive(priorityPlayer.playerExternalId(), ChooseGameAction.builder()
                    .gameId(gameId)
                    .playerId(priorityPlayer.id())
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .build());
            game.handleAllEvents();
        }

        // 2. Alice plays modifier
        game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId("100397")
                .subjectId(actingVamp.id())
                .providerId(modCard.id())
                .build());
        game.handleAllEvents();
        for (int i = 0; i < 4 && gameView.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID priorityPlayerId = gameView.priorityPlayerId().orElseThrow();
            PlayerView priorityPlayer = game.getView(priorityPlayerId, PlayerView.class);
            game.input().receive(priorityPlayer.playerExternalId(), ChooseGameAction.builder()
                    .gameId(gameId)
                    .playerId(priorityPlayer.id())
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .build());
            game.handleAllEvents();
        }

        // 3. Alice passes impulse -> Bob gets impulse and plays reaction
        game.input().receive(alice.playerExternalId(), PassActionImpulse.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .build());
        game.handleAllEvents();

        game.input().receive(bob.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(bob.id())
                .actionId("102137")
                .subjectId(blockerVamp.id())
                .providerId(reactCard.id())
                .build());
        game.handleAllEvents();
        for (int i = 0; i < 4 && gameView.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID priorityPlayerId = gameView.priorityPlayerId().orElseThrow();
            PlayerView priorityPlayer = game.getView(priorityPlayerId, PlayerView.class);
            game.input().receive(priorityPlayer.playerExternalId(), ChooseGameAction.builder()
                    .gameId(gameId)
                    .playerId(priorityPlayer.id())
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .build());
            game.handleAllEvents();
        }

        ClientGameUpdate update = env.clientStateSerializer().project(game, alice.id(), ClientSerializationMode.ALL);
        assertThat(update.actionLog()).hasSize(3);

        ClientActionLogEntry actionRoot = update.actionLog().get(0);
        ClientActionLogEntry modChild = update.actionLog().get(1);
        ClientActionLogEntry reactChild = update.actionLog().get(2);

        assertThat(actionRoot.parentId()).isNull();
        assertThat(actionRoot.playerName()).isEqualTo("Alice");
        assertThat(actionRoot.minionName()).isEqualTo("Adrianne (G1)");
        assertThat(actionRoot.actionType()).isEqualTo(GameActionType.ACTION);

        assertThat(modChild.parentId()).isEqualTo(actionRoot.id());
        assertThat(modChild.playerName()).isEqualTo("Alice");
        assertThat(modChild.minionName()).isEqualTo("Adrianne (G1)");
        assertThat(modChild.actionType()).isEqualTo(GameActionType.MODIFIER);

        assertThat(reactChild.parentId()).isEqualTo(actionRoot.id());
        assertThat(reactChild.playerName()).isEqualTo("Bob");
        assertThat(reactChild.minionName()).isEqualTo("Aabbt Kindred (G2)");
        assertThat(reactChild.actionType()).isEqualTo(GameActionType.REACTION);
    }

    @Test
    void shouldNotRevealUncontrolledVampireNameWhenLoggingTransfers() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceEntity = EntityUtils.player("Alice", gameId);
        Entity bobEntity = EntityUtils.player("Bob", gameId);
        aliceEntity.set(Attributes.POOL, "20");
        aliceEntity.set(Attributes.TRANSFERS, "4");
        Entity uncontrolledVamp = EntityUtils.card("200016", Region.UNCONTROLLED, aliceEntity.id());
        uncontrolledVamp.set(Attributes.BLOOD, "0");

        GameActionDefinitions baseDefs = StandardGameActions.create(StandardCards.create());
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        baseDefs.byId(StandardGameActions.INFLUENCE_TO))))
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceEntity)
                .entity(bobEntity)
                .entity(uncontrolledVamp)
                .build();
        game.reconcile();
        GameView gameView = game.view();
        gameView.setActivePlayer(aliceEntity.id());
        gameView.setPhase(Phase.INFLUENCE);
        game.handleAllEvents();

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        alice.set(Attributes.TRANSFERS, 4);
        game.clearDirty();

        game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId(StandardGameActions.INFLUENCE_TO)
                .subjectId(uncontrolledVamp.id())
                .build());
        game.handleAllEvents();

        GameActionView transferGa = gameView.currentGameAction().orElseThrow();
        game.input().receive(alice.playerExternalId(), ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .gameActionId(transferGa.id())
                .argumentName(Attributes.AMOUNT)
                .argumentValue(new ArgumentValue.NumberValue(2))
                .build());
        game.handleAllEvents();

        ClientGameUpdate update = env.clientStateSerializer().project(game, bobEntity.id(), ClientSerializationMode.ALL);
        assertThat(update.actionLog()).hasSize(1);
        ClientActionLogEntry entry = update.actionLog().getFirst();
        assertThat(entry.playerName()).isEqualTo("Alice");
        assertThat(entry.label()).isEqualTo("Influence To");
        assertThat(entry.minionName()).isNull();
        assertThat(entry.minionId()).isNull();
        assertThat(entry.cardId()).isNull();
    }

    @Test
    void shouldRecordLostPoolAmountWhenBleedActionSucceeds() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceEntity = EntityUtils.player("Alice", gameId);
        Entity bobEntity = EntityUtils.player("Bob", gameId);
        aliceEntity.set(Attributes.PREY, bobEntity.id().toString());
        aliceEntity.set(Attributes.PREDATOR, bobEntity.id().toString());
        bobEntity.set(Attributes.PREY, aliceEntity.id().toString());
        bobEntity.set(Attributes.PREDATOR, aliceEntity.id().toString());
        bobEntity.set(Attributes.POOL, "20");
        Entity actingVamp = EntityUtils.card("200016", Region.READY, aliceEntity.id());
        Entity blockerVamp = EntityUtils.card("200001", Region.READY, bobEntity.id());

        GameActionDefinitions baseDefs = StandardGameActions.create(StandardCards.create());
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        baseDefs.byId(StandardGameActions.BLEED),
                        StandardGameActions.passCancelPriority())))
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceEntity)
                .entity(bobEntity)
                .entity(actingVamp)
                .entity(blockerVamp)
                .build();
        game.reconcile();
        GameView gameView = game.view();
        gameView.setActivePlayer(aliceEntity.id());
        gameView.setPhase(Phase.MINION);
        game.handleAllEvents();

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);

        game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actingVamp.id())
                .build());
        game.handleAllEvents();
        for (int i = 0; i < 4 && gameView.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID priorityPlayerId = gameView.priorityPlayerId().orElseThrow();
            PlayerView priorityPlayer = game.getView(priorityPlayerId, PlayerView.class);
            game.input().receive(priorityPlayer.playerExternalId(), ChooseGameAction.builder()
                    .gameId(gameId)
                    .playerId(priorityPlayer.id())
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .build());
            game.handleAllEvents();
        }

        // Alice passes announcement window -> Bob declines blocks -> both pass BLOCKS_DECLINED -> resolves bleed
        game.input().receive(alice.playerExternalId(), PassActionImpulse.builder()
                .gameId(gameId).playerId(alice.id()).build());
        game.handleAllEvents();
        game.input().receive(bob.playerExternalId(), DeclineBlocks.builder()
                .gameId(gameId).playerId(bob.id()).build());
        game.handleAllEvents();
        game.input().receive(alice.playerExternalId(), PassActionImpulse.builder()
                .gameId(gameId).playerId(alice.id()).build());
        game.handleAllEvents();
        game.input().receive(bob.playerExternalId(), PassActionImpulse.builder()
                .gameId(gameId).playerId(bob.id()).build());
        game.handleAllEvents();

        assertThat(bob.pool()).isEqualTo(18);
        ClientGameUpdate update = env.clientStateSerializer().project(game, alice.id(), ClientSerializationMode.ALL);
        assertThat(update.actionLog()).hasSize(2);
        ClientActionLogEntry entry = update.actionLog().getFirst();
        assertThat(entry.label()).isEqualTo("Bleed");
        assertThat(entry.detail()).isEqualTo("Bob lost 2 pool (bleed)");
        ClientActionLogEntry blockDecline = update.actionLog().get(1);
        assertThat(blockDecline.parentId()).isEqualTo(entry.id());
        assertThat(blockDecline.label()).isEqualTo("Blocks declined");
    }

    @Test
    void shouldRecordReferendumOutcomeAndPoolLossesInActionLogForKineResourcesContested() {
        var cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());

        Entity alicePrince = EntityUtils.card("200427", Region.READY, aliceE.id()); // Epikasta (Prince)
        alicePrince.set(Attributes.BLOOD, "8");
        Entity krcCard = EntityUtils.card("101056", Region.HAND, aliceE.id());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(alicePrince)
                .entity(krcCard)
                .build();
        game.reconcile();
        GameView gameView = game.view();
        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);
        gameView.setActivePlayer(alice.id());
        gameView.setPhase(Phase.MINION);
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Alice plays Kine Resources Contested with Epikasta
        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(gameId).playerId(alice.id())
                .actionId("101056").subjectId(alicePrince.id()).providerId(krcCard.id()).build());
        game.handleAllEvents();
        if (gameView.currentWindow() == GameWindow.CANCEL_WINDOW) {
            gameView.passCancelPriority();
            game.handleAllEvents();
        }
        game.input().receive(aliceExt, PassActionImpulse.builder().gameId(gameId).playerId(alice.id()).build());
        game.handleAllEvents();
        game.input().receive(bobExt, DeclineBlocks.builder().gameId(gameId).playerId(bob.id()).build());
        game.handleAllEvents();
        while (gameView.currentWindow() != GameWindow.REFERENDUM_TERMS) {
            UUID imp = gameView.currentAction().orElseThrow().impulsePlayerId().orElseThrow();
            UUID impExt = imp.equals(alice.id()) ? aliceExt : bobExt;
            game.input().receive(impExt, PassActionImpulse.builder().gameId(gameId).playerId(imp).build());
            game.handleAllEvents();
        }

        // Terms: allocate 2 pool burn to Alice and 2 pool burn to Bob
        game.input().receive(aliceExt, ProvideGameActionArgument.builder()
                .gameId(gameId).playerId(alice.id())
                .argumentName(Attributes.ALLOCATIONS).value(alice.id() + "=2," + bob.id() + "=2").build());
        game.handleAllEvents();

        // PRE_POLLING -> POLLING
        game.input().receive(aliceExt, net.vekn.vtes.messages.PassReferendumImpulse.builder()
                .gameId(gameId).playerId(alice.id()).build());
        game.handleAllEvents();
        game.input().receive(bobExt, net.vekn.vtes.messages.PassReferendumImpulse.builder()
                .gameId(gameId).playerId(bob.id()).build());
        game.handleAllEvents();

        // POLLING: Alice casts Epikasta's 2 votes FOR, then both pass
        game.input().receive(aliceExt, net.vekn.vtes.messages.CastVotes.builder()
                .gameId(gameId).playerId(alice.id())
                .sourceId(alicePrince.id()).side(net.vekn.vtes.enums.VoteSide.FOR).amount(2).build());
        game.handleAllEvents();
        game.input().receive(aliceExt, net.vekn.vtes.messages.PassReferendumImpulse.builder()
                .gameId(gameId).playerId(alice.id()).build());
        game.handleAllEvents();
        game.input().receive(bobExt, net.vekn.vtes.messages.PassReferendumImpulse.builder()
                .gameId(gameId).playerId(bob.id()).build());
        game.handleAllEvents();

        assertThat(alice.pool()).isEqualTo(18);
        assertThat(bob.pool()).isEqualTo(18);
        ClientGameUpdate update = env.clientStateSerializer().project(game, alice.id(), ClientSerializationMode.ALL);
        assertThat(update.actionLog()).hasSize(4);
        ClientActionLogEntry entry = update.actionLog().getFirst();
        assertThat(entry.label()).isEqualTo("Kine Resources Contested");
        assertThat(entry.detail()).isEqualTo("Referendum passed (3 for, 0 against) · Alice lost 2 pool, Bob lost 2 pool");
        assertThat(update.actionLog().get(1).parentId()).isEqualTo(entry.id());
        assertThat(update.actionLog().get(1).label()).isEqualTo("Blocks declined");
        ClientActionLogEntry termsEntry = update.actionLog().get(2);
        assertThat(termsEntry.parentId()).isEqualTo(entry.id());
        assertThat(termsEntry.detail()).contains("Alice: 2").contains("Bob: 2");
        ClientActionLogEntry voteEntry = update.actionLog().get(3);
        assertThat(voteEntry.parentId()).isEqualTo(entry.id());
        assertThat(voteEntry.label()).isEqualTo("Cast votes");
        assertThat(voteEntry.detail()).contains("2 votes FOR (3 for, 0 against)");
    }

    @Test
    void shouldProjectForcedVoteReasonsAndCombatLogEntries() {
        var cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");

        Entity v1 = EntityUtils.card("200018", Region.READY, aliceE.id(), aliceE.id());
        Entity v2 = EntityUtils.card("200018", Region.READY, bobE.id(), bobE.id());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(v1)
                .entity(v2)
                .build();

        net.vekn.vtes.views.ReferendumView ref = net.vekn.vtes.views.ReferendumView.builder()
                .game(game)
                .referendumDefinitionId("101056")
                .callingPlayerId(aliceE.id())
                .callingMinionId(v1.id())
                .build();
        game.view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        ref.forceAbstain(v2.id(), "Kateline Nadasdy");
        ref.setForcedVoteController(v1.id(), bobE.id(), "Mustafa, The Heir");

        net.vekn.vtes.views.CombatView combat = net.vekn.vtes.views.CombatView.builder()
                .game(game)
                .actingMinionId(v1.id())
                .defendingMinionId(v2.id())
                .actingPlayerId(aliceE.id())
                .defendingPlayerId(bobE.id())
                .build();
        game.view().set(Attributes.CURRENT_COMBAT, combat.id());
        combat.recordCombatLog("STRIKE", v1.id(), "Hand strike");
        combat.recordCombatLog("DAMAGE", v1.id(), "Deals 1 normal damage");

        ClientGameUpdate update = env.clientStateSerializer().project(game, aliceE.id(), ClientSerializationMode.ALL);
        assertThat(update.referendum().abstainingMinionIds()).containsExactly(v2.id());
        assertThat(update.referendum().forcedVoteReasons())
                .containsEntry(v2.id(), "Kateline Nadasdy")
                .containsEntry(v1.id(), "Mustafa, The Heir");
        assertThat(update.combat().combatLog()).hasSize(2);
        assertThat(update.combat().combatLog().get(0).kind()).isEqualTo("STRIKE");
        assertThat(update.combat().combatLog().get(1).kind()).isEqualTo("DAMAGE");
    }
}
