package net.vekn.vtes.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineSerializationException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClientStateSerializerTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private static Table createTable() {
        var cards = StandardCards.create();
        GameActionDefinitions defs = StandardGameActions.create(cards);
        return createTableWithCustomDefs(cards, defs);
    }

    private static Table createTableWithCustomDefs(net.vekn.vtes.cards.Cards cards, GameActionDefinitions defs) {
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(defs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "18");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        aliceE.set(Attributes.TRANSFERS, "4");
        bobE.set(Attributes.TRANSFERS, "4");
        aliceE.set(Attributes.OUSTED, "false");
        bobE.set(Attributes.OUSTED, "false");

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
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private static View addCard(Game game, PlayerView controller, String cardId, Region region, int index) {
        Entity e = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(e);
        controller.reconcile();
        return game.getView(e.id());
    }

    private static View addMinion(Game game, PlayerView controller, String cardId, Region region, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        controller.reconcile();
        return game.getView(e.id());
    }

    private static void passAllCancelPriority(Game game) {
        while (game.handleEvent()) {
            // drain
        }
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayerId));
            while (game.handleEvent()) {
                // drain
            }
        }
    }

    @Test
    void shouldProjectFullStateWithVisibilityRedactionsEvaluatedAttributesAndActions() {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Populate all zones across both players
        View aliceLib = addCard(t.game(), t.alice(), "100104", Region.LIBRARY, 0);
        View aliceCrypt = addCard(t.game(), t.alice(), "200077", Region.CRYPT, 0);
        View aliceHandMaster = addCard(t.game(), t.alice(), "100104", Region.HAND, 0); // Ascendance
        View aliceHandGovern = addCard(t.game(), t.alice(), "100845", Region.HAND, 1); // Govern
        View aliceAsh = addCard(t.game(), t.alice(), "100104", Region.ASH_HEAP, 0);
        View aliceRemoved = addCard(t.game(), t.alice(), "100616", Region.REMOVED, 0);
        View aliceAsPlayed = addCard(t.game(), t.alice(), "100104", Region.AS_IS_PLAYED, 0);
        View aliceUncontrolled = addCard(t.game(), t.alice(), "200077", Region.UNCONTROLLED, 0);
        aliceUncontrolled.set(Attributes.BLOOD, 2);

        View bobLib = addCard(t.game(), t.bob(), "100104", Region.LIBRARY, 0);
        View bobCrypt = addCard(t.game(), t.bob(), "200012", Region.CRYPT, 0);
        View bobHand = addCard(t.game(), t.bob(), "100845", Region.HAND, 0);
        View bobAsh = addCard(t.game(), t.bob(), "100616", Region.ASH_HEAP, 0);
        View bobRemoved = addCard(t.game(), t.bob(), "100104", Region.REMOVED, 0);
        View bobUncontrolled = addCard(t.game(), t.bob(), "200012", Region.UNCONTROLLED, 0);
        bobUncontrolled.set(Attributes.BLOOD, 3);

        // Minions (both EntityType.MINION and influenced-out EntityType.CARD in READY) + equipment + Elder Library
        View madison = addMinion(t.game(), t.alice(), "201557", Region.READY, 5);
        View anastasiaReadyCard = addCard(t.game(), t.alice(), "200077", Region.READY, 0);
        anastasiaReadyCard.set(Attributes.BLOOD, 3);
        View laptop = addCard(t.game(), t.alice(), "101073", Region.IN_PLAY, 0);
        madison.attachView(laptop);

        View elderLib = addCard(t.game(), t.alice(), "100620", Region.IN_PLAY, 1);
        t.alice().attachView(elderLib);

        View bobVampContested = addMinion(t.game(), t.bob(), "200012", Region.CONTESTED, 4);
        View aliceTorporVamp = addMinion(t.game(), t.alice(), "200012", Region.TORPOR, 1);

        // Project ALL for Alice
        ClientGameUpdate aliceUpdate = serializer.project(t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(aliceUpdate.mode()).isEqualTo(ClientSerializationMode.ALL);
        assertThat(aliceUpdate.removedEntityIds()).isNull();
        assertThat(aliceUpdate.game().id()).isEqualTo(t.game().id());
        assertThat(aliceUpdate.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(aliceUpdate.game().impulsePlayerId()).isEqualTo(t.alice().id());
        assertThat(t.game().view().impulsePlayerId()).contains(t.alice().id());
        assertThat(t.game().view().impulsePlayer()).contains(t.alice());
        assertThat(aliceUpdate.game().attributes())
                .containsEntry(Attributes.PHASE, "MINION")
                .containsEntry(Attributes.ACTIVE_PLAYER, t.alice().id().toString());

        assertThat(aliceUpdate.players()).hasSize(2);
        ClientPlayer aliceSelf = playerById(aliceUpdate.players(), t.alice().id());
        ClientPlayer bobOther = playerById(aliceUpdate.players(), t.bob().id());
        assertThat(aliceSelf.id()).isEqualTo(t.alice().id());
        assertThat(aliceSelf.cryptCount()).isEqualTo(1);
        assertThat(aliceSelf.libraryCount()).isEqualTo(1);
        assertThat(aliceSelf.handCount()).isEqualTo(2);
        assertThat(aliceSelf.evaluatedAttributes().get(Attributes.HAND_SIZE).value()).isEqualTo("8");
        assertThat(aliceSelf.evaluatedAttributes().get(Attributes.HAND_SIZE).explanations())
                .containsExactly("Entity attribute", "+1 handSize from Elder Library");
        assertThat(aliceSelf.possibleGameActions())
                .isNotNull()
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.DRAW_CARD, StandardGameActions.DISCARD_CARD);

        assertThat(bobOther.id()).isEqualTo(t.bob().id());
        assertThat(bobOther.cryptCount()).isEqualTo(1);
        assertThat(bobOther.libraryCount()).isEqualTo(1);
        assertThat(bobOther.handCount()).isEqualTo(1);
        assertThat(bobOther.evaluatedAttributes().get(Attributes.HAND_SIZE).value()).isEqualTo("7");
        assertThat(bobOther.possibleGameActions()).isNull();

        Map<UUID, ClientEntity> aliceEntities = mapById(aliceUpdate.entities());
        // Never leak hidden zones; AS_IS_PLAYED IS publicly visible to all
        assertThat(aliceEntities.keySet()).doesNotContain(
                aliceLib.id(), aliceCrypt.id(),
                bobLib.id(), bobCrypt.id(), bobHand.id());
        assertThat(aliceEntities.get(aliceAsPlayed.id()).region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(aliceEntities.get(aliceAsPlayed.id()).cardId()).isEqualTo("100104");

        // HAND, REMOVED, AS_IS_PLAYED have no extra attributes or evaluatedAttributes or usable actions
        for (UUID minimalId : List.of(
                aliceHandMaster.id(), aliceHandGovern.id(), aliceRemoved.id(),
                aliceAsPlayed.id(), bobRemoved.id())) {
            ClientEntity ce = aliceEntities.get(minimalId);
            assertThat(ce).isNotNull();
            assertThat(ce.cardId()).isNotBlank();
            assertThat(ce.attributes()).isNull();
            assertThat(ce.evaluatedAttributes()).isNull();
            assertThat(ce.usableGameActions()).isNull();
        }

        // ASH_HEAP entities include insertion-order INDEX attribute only
        for (UUID ashId : List.of(aliceAsh.id(), bobAsh.id())) {
            ClientEntity ashEntity = aliceEntities.get(ashId);
            assertThat(ashEntity).isNotNull();
            assertThat(ashEntity.cardId()).isNotBlank();
            assertThat(ashEntity.attributes()).containsEntry(Attributes.INDEX, "0");
            assertThat(ashEntity.evaluatedAttributes()).isNull();
            assertThat(ashEntity.usableGameActions()).isNull();
        }

        // Alice sees her own UNCONTROLLED full attributes + cardId; Bob's UNCONTROLLED is redacted
        ClientEntity aliceUncDto = aliceEntities.get(aliceUncontrolled.id());
        assertThat(aliceUncDto.cardId()).isEqualTo("200077");
        assertThat(aliceUncDto.attributes())
                .containsEntry(Attributes.INDEX, "0")
                .containsEntry(Attributes.BLOOD, "2")
                .containsEntry(Attributes.CAPACITY, "3");
        assertThat(aliceUncDto.usableGameActions()).isEmpty(); // not in INFLUENCE phase

        ClientEntity bobUncDto = aliceEntities.get(bobUncontrolled.id());
        assertThat(bobUncDto.cardId()).isNull();
        assertThat(bobUncDto.attributes())
                .containsEntry(Attributes.INDEX, "0")
                .containsEntry(Attributes.BLOOD, "3")
                .doesNotContainKey(Attributes.CAPACITY);
        assertThat(bobUncDto.usableGameActions()).isNull();

        // In-play minion evaluated attributes with explanations, plus attached equipment with attachedTo
        ClientEntity madisonDto = aliceEntities.get(madison.id());
        assertThat(madisonDto.evaluatedAttributes().get(Attributes.BLEED_AMOUNT).value()).isEqualTo("2");
        assertThat(madisonDto.evaluatedAttributes().get(Attributes.BLEED_AMOUNT).explanations())
                .containsExactly("Default value", "+1 bleedAmount from Laptop Computer");
        assertThat(madisonDto.evaluatedAttributes().get(Attributes.STRENGTH).value()).isEqualTo("1");
        assertThat(madisonDto.evaluatedAttributes().get(Attributes.HUNT_AMOUNT).value()).isEqualTo("1");
        assertThat(madisonDto.evaluatedAttributes()).containsKey("Dominate");
        assertThat(madisonDto.usableGameActions())
                .contains(
                        new ClientChooseAction(StandardGameActions.BLEED, madison.id(), madison.id()),
                        new ClientChooseAction("100845", madison.id(), aliceHandGovern.id()),
                        new ClientChooseAction("100845_2", madison.id(), aliceHandGovern.id()));

        // Influenced-out crypt CARD in READY is also treated as a minion with usable actions
        ClientEntity anastasiaDto = aliceEntities.get(anastasiaReadyCard.id());
        assertThat(anastasiaDto.type()).isEqualTo(EntityType.CARD);
        assertThat(anastasiaDto.region()).isEqualTo(Region.READY);
        assertThat(anastasiaDto.usableGameActions())
                .contains(new ClientChooseAction(StandardGameActions.BLEED, anastasiaReadyCard.id(), anastasiaReadyCard.id()));

        // Attached in-play permanents include attachedTo and do NOT expose minion defaults or usable actions
        ClientEntity laptopDto = aliceEntities.get(laptop.id());
        assertThat(laptopDto.evaluatedAttributes().get(Attributes.ATTACHED_TO).value())
                .isEqualTo(madison.id().toString());
        assertThat(laptopDto.evaluatedAttributes()).doesNotContainKey(Attributes.BLEED_AMOUNT);
        assertThat(laptopDto.usableGameActions()).isNull();

        ClientEntity elderLibDto = aliceEntities.get(elderLib.id());
        assertThat(elderLibDto.evaluatedAttributes().get(Attributes.ATTACHED_TO).value())
                .isEqualTo(t.alice().id().toString());
        assertThat(elderLibDto.usableGameActions()).isNull();

        // Contested entity has no usable actions even if inspected by controller; TORPOR minion evaluates attributes
        assertThat(aliceEntities.get(bobVampContested.id()).usableGameActions()).isNull();
        ClientEntity torporDto = aliceEntities.get(aliceTorporVamp.id());
        assertThat(torporDto.region()).isEqualTo(Region.TORPOR);
        assertThat(torporDto.evaluatedAttributes().get(Attributes.BLOOD).value()).isEqualTo("1");
        assertThat(torporDto.usableGameActions()).isEmpty();

        // Bob [to others] cannot see Alice's minions' usable actions, Alice's hand, or Alice's uncontrolled cardId,
        // but DOES see AS_IS_PLAYED public cards
        ClientGameUpdate bobUpdate = serializer.project(t.game(), t.bob().id());
        assertThat(bobUpdate.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(bobUpdate.game().impulsePlayerId()).isEqualTo(t.alice().id());
        Map<UUID, ClientEntity> bobEntities = mapById(bobUpdate.entities());
        assertThat(bobEntities.keySet()).doesNotContain(aliceHandMaster.id(), aliceHandGovern.id());
        assertThat(bobEntities.get(aliceAsPlayed.id()).region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(bobEntities.get(aliceAsPlayed.id()).cardId()).isEqualTo("100104");
        assertThat(bobEntities.get(aliceUncontrolled.id()).cardId()).isNull();
        assertThat(bobEntities.get(aliceUncontrolled.id()).attributes()).doesNotContainKey(Attributes.CAPACITY);
        assertThat(bobEntities.get(madison.id()).usableGameActions()).isNull();
        assertThat(bobEntities.get(madison.id()).evaluatedAttributes().get(Attributes.BLEED_AMOUNT).value()).isEqualTo("2");
        assertThat(bobUpdate.players().stream()
                .filter(p -> p.id().equals(t.alice().id())).findFirst().orElseThrow()
                .possibleGameActions()).isNull();

        // Spectator (viewerPlayerId == null) receives public board & counts only, no private cards or actions
        ClientGameUpdate spectatorUpdate = serializer.project(t.game(), (UUID) null);
        assertThat(spectatorUpdate.game().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(spectatorUpdate.game().impulsePlayerId()).isEqualTo(t.alice().id());
        Map<UUID, ClientEntity> spectatorEntities = mapById(spectatorUpdate.entities());
        assertThat(spectatorEntities.keySet()).doesNotContain(aliceHandMaster.id(), bobHand.id());
        assertThat(spectatorEntities.get(aliceUncontrolled.id()).cardId()).isNull();
        assertThat(spectatorEntities.get(bobUncontrolled.id()).cardId()).isNull();
        assertThat(spectatorUpdate.players()).allSatisfy(p -> assertThat(p.possibleGameActions()).isNull());
        assertThat(spectatorUpdate.entities()).allSatisfy(e -> assertThat(e.usableGameActions()).isNull());
    }

    @Test
    void shouldIncludeProvidedActionsIncludeUncontrolledActionsAndSuppressActionsWhenOngoingActionExists() {
        Cards baseCards = StandardCards.create();
        GameActionDefinition providedMinionAbility = GameActionDefinitionBuilder.create("custom_provided_ability")
                .use()
                .assignable(v -> v.type() == EntityType.MINION)
                .usable((g, v) -> true)
                .build();
        Card providerCard = CardBuilder.create("999001")
                .name("Test Provided Rifle")
                .type("Equipment")
                .providedGameAction(providedMinionAbility)
                .build();
        List<GameActionDefinition> combinedDefs = new java.util.ArrayList<>(baseCards.gameActionDefinitions());
        combinedDefs.add(providedMinionAbility);
        Cards cards = new Cards() {
            @Override
            public Card byId(String id) {
                return "999001".equals(id) ? providerCard : baseCards.byId(id);
            }

            @Override
            public List<GameActionDefinition> gameActionDefinitions() {
                return combinedDefs;
            }

            @Override
            public List<ActionDefinition> actionDefinitions() {
                return baseCards.actionDefinitions();
            }

            @Override
            public List<ActionEffectDefinition> actionEffectDefinitions() {
                return baseCards.actionEffectDefinitions();
            }
        };
        GameActionDefinitions defs = StandardGameActions.create(cards);
        Table t = createTableWithCustomDefs(cards, defs);

        View madison = addMinion(t.game(), t.alice(), "201557", Region.READY, 4);
        View otherVamp = addMinion(t.game(), t.alice(), "200012", Region.READY, 3);
        View aliceUncontrolled = addCard(t.game(), t.alice(), "200077", Region.UNCONTROLLED, 0);
        aliceUncontrolled.set(Attributes.BLOOD, 3); // == capacity 3 -> INFLUENCE_OUT usable!
        View equipProvider = addCard(t.game(), t.alice(), "999001", Region.IN_PLAY, 0);
        madison.attachView(equipProvider);

        // Verify provided ability preserves providerId == equipProvider.id() while in MINION phase
        ClientGameUpdate minionUpdate = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientEntity madisonDto = mapById(minionUpdate.entities()).get(madison.id());
        assertThat(madisonDto.usableGameActions())
                .contains(new ClientChooseAction("custom_provided_ability", madison.id(), equipProvider.id()));

        // Verify uncontrolled influence actions in INFLUENCE phase
        t.game().view().setPhase(Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 2);

        ClientGameUpdate inflUpdate = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientEntity uncDto = mapById(inflUpdate.entities()).get(aliceUncontrolled.id());
        assertThat(uncDto.usableGameActions()).containsExactlyInAnyOrder(
                new ClientChooseAction(StandardGameActions.INFLUENCE_TO, aliceUncontrolled.id(), aliceUncontrolled.id()),
                new ClientChooseAction(StandardGameActions.INFLUENCE_FROM, aliceUncontrolled.id(), aliceUncontrolled.id()),
                new ClientChooseAction(StandardGameActions.INFLUENCE_OUT, aliceUncontrolled.id(), aliceUncontrolled.id()));

        // Switch back to MINION phase and verify GameActionType.ACTION suppression while CURRENT_ACTION is active
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        ClientEntity readyOtherBefore = mapById(ClientStateSerializer.create()
                .project(t.game(), t.alice().id()).entities()).get(otherVamp.id());
        assertThat(readyOtherBefore.usableGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.BLEED, StandardGameActions.HUNT);

        ActionView ongoing = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(madison.id())
                .actingPlayerId(t.alice().id())
                .build();
        t.game().view().set(Attributes.CURRENT_ACTION, ongoing.id());
        ActionEffectView ongoingEffect = ActionEffectView.builder(t.game())
                .actionId(ongoing.id())
                .actionEffectDefinitionId("100401")
                .effectPlayerId(t.alice().id())
                .index(0)
                .build();
        Entity gameActionEntity = Entity.builder()
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.GAME_ACTION_ID, StandardGameActions.DRAW_CARD)
                .build();
        t.game().registerEntity(gameActionEntity);

        ClientGameUpdate duringUpdate = ClientStateSerializer.create().project(t.game(), t.alice().id());
        Map<UUID, ClientEntity> duringEntities = mapById(duringUpdate.entities());
        assertThat(duringEntities).doesNotContainKeys(ongoing.id(), ongoingEffect.id(), gameActionEntity.id());
        assertThat(duringUpdate.action()).isNotNull();
        assertThat(duringUpdate.action().id()).isEqualTo(ongoing.id());
        assertThat(duringUpdate.action().effects()).hasSize(1);
        assertThat(duringUpdate.action().effects().getFirst().id()).isEqualTo(ongoingEffect.id());
        ClientEntity readyOtherDuring = duringEntities.get(otherVamp.id());
        assertThat(readyOtherDuring.usableGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.BLEED, StandardGameActions.HUNT);
    }

    @Test
    void shouldRoundTripClientChooseActionsIntoEngineExecution() {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        // 1. Round-trip Master card from ClientPlayer.possibleGameActions
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        addCard(t.game(), t.alice(), "100104", Region.HAND, 0); // Ascendance (+1 pool)

        ClientGameUpdate masterSnapshot = serializer.project(t.game(), t.alice().id());
        ClientPlayer aliceSelf = playerById(masterSnapshot.players(), t.alice().id());
        ClientChooseAction ascendanceAction = aliceSelf.possibleGameActions().stream()
                .filter(a -> "100104".equals(a.actionId()))
                .findFirst()
                .orElseThrow();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(masterSnapshot.game().id())
                .playerId(t.alice().id())
                .actionId(ascendanceAction.actionId())
                .subjectId(ascendanceAction.subjectId())
                .providerId(ascendanceAction.providerId())
                .build());
        passAllCancelPriority(t.game());
        assertThat(t.alice().pool()).isEqualTo(21);

        // 2. Round-trip built-in minion BLEED and hand-card Govern from ClientEntity.usableGameActions
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        View madison = addMinion(t.game(), t.alice(), "201557", Region.READY, 4);
        View govern = addCard(t.game(), t.alice(), "100845", Region.HAND, 0);

        ClientGameUpdate minionSnapshot = serializer.project(t.game(), t.alice().id());
        ClientEntity madisonDto = mapById(minionSnapshot.entities()).get(madison.id());
        ClientChooseAction bleedAction = madisonDto.usableGameActions().stream()
                .filter(a -> StandardGameActions.BLEED.equals(a.actionId()))
                .findFirst()
                .orElseThrow();
        ClientChooseAction governAction = madisonDto.usableGameActions().stream()
                .filter(a -> "100845".equals(a.actionId()))
                .findFirst()
                .orElseThrow();
        assertThat(madisonDto.usableGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain("100845_2");
        assertThat(governAction.providerId()).isEqualTo(govern.id());
        assertThat(governAction.subjectId()).isEqualTo(madison.id());

        // Initiate Govern (prey-only bleed) via reconstructed ChooseGameAction -> opens CANCEL_WINDOW immediately
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(minionSnapshot.game().id())
                .playerId(t.alice().id())
                .actionId(governAction.actionId())
                .subjectId(governAction.subjectId())
                .providerId(governAction.providerId())
                .build());
        passAllCancelPriority(t.game());
        assertThat(t.game().view().currentAction()).isPresent();
        assertThat(bleedAction.actionId()).isEqualTo(StandardGameActions.BLEED);
    }

    @Test
    void shouldProjectDirtyDeltasReadOnlyWithLeakFreeRemovalsAndHostUpdates() throws Exception {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        View aliceLib = addCard(t.game(), t.alice(), "100104", Region.LIBRARY, 0);
        View bobLib0 = addCard(t.game(), t.bob(), "100104", Region.LIBRARY, 0);
        View bobLib1 = addCard(t.game(), t.bob(), "100104", Region.LIBRARY, 1);
        View aliceHandCard = addCard(t.game(), t.alice(), "100845", Region.HAND, 0);
        View bobHandCard = addCard(t.game(), t.bob(), "100104", Region.HAND, 0);
        View aliceAsh = addCard(t.game(), t.alice(), "100104", Region.ASH_HEAP, 0);
        View madison = addMinion(t.game(), t.alice(), "201557", Region.READY, 4);
        View bobVamp = addMinion(t.game(), t.bob(), "200012", Region.READY, 4);
        View laptop = addCard(t.game(), t.alice(), "101073", Region.IN_PLAY, 0);

        t.game().clearDirty();

        // Empty dirty cycle produces clean empty delta
        ClientGameUpdate emptyDelta = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.DIRTY);
        assertThat(emptyDelta.mode()).isEqualTo(ClientSerializationMode.DIRTY);
        assertThat(emptyDelta.game()).isNull();
        assertThat(emptyDelta.players()).isEmpty();
        assertThat(emptyDelta.entities()).isEmpty();
        assertThat(emptyDelta.removedEntityIds()).isNull();

        // Scenario 1: Alice draws from LIBRARY -> HAND; Bob shuffles his LIBRARY (zero hidden UUID leaks!)
        View drawn = t.alice().drawCard().orElseThrow();
        assertThat(drawn.id()).isEqualTo(aliceLib.id());
        bobLib0.set(Attributes.INDEX, 1);
        bobLib1.set(Attributes.INDEX, 0);

        ClientGameUpdate aliceDrawDelta = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.DIRTY);
        ClientGameUpdate bobDrawDelta = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        // Projecting DIRTY never clears game.hasDirtyEntities()
        assertThat(t.game().hasDirtyEntities()).isTrue();

        assertThat(mapById(aliceDrawDelta.entities())).containsKey(drawn.id());
        assertThat(aliceDrawDelta.entities()).extracting(ClientEntity::id).doesNotContain(bobLib0.id(), bobLib1.id());
        assertThat(bobDrawDelta.entities()).extracting(ClientEntity::id)
                .doesNotContain(drawn.id(), aliceLib.id(), bobLib0.id(), bobLib1.id());
        assertThat(bobDrawDelta.removedEntityIds()).isNull();
        ClientPlayer aliceCountsSeenByBob = bobDrawDelta.players().stream()
                .filter(p -> p.id().equals(t.alice().id())).findFirst().orElseThrow();
        assertThat(aliceCountsSeenByBob.libraryCount()).isZero();
        assertThat(aliceCountsSeenByBob.handCount()).isEqualTo(2);

        t.game().clearDirty();

        // Scenario 2: Alice plays HAND -> AS_IS_PLAYED (revealed publicly); and moves another hidden card HAND -> LIBRARY
        View aliceToLib = addCard(t.game(), t.alice(), "100104", Region.HAND, 1);
        t.game().clearDirty();
        aliceHandCard.moveTo(Region.AS_IS_PLAYED);
        aliceToLib.moveTo(Region.LIBRARY);
        t.alice().reconcile();

        ClientGameUpdate alicePlayDelta = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.DIRTY);
        ClientGameUpdate bobPlayDelta = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        assertThat(mapById(alicePlayDelta.entities()).get(aliceHandCard.id()).region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(mapById(bobPlayDelta.entities()).get(aliceHandCard.id()).region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(alicePlayDelta.removedEntityIds()).containsExactly(aliceToLib.id());
        assertThat(bobPlayDelta.removedEntityIds()).isNull();
        t.game().clearDirty();

        // Scenario 3: Attaching/detaching equipment & Elder Library updates host/player evaluatedAttributes in DIRTY
        madison.attachView(laptop);
        ClientGameUpdate attachDelta = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        ClientEntity madisonAttachDto = mapById(attachDelta.entities()).get(madison.id());
        assertThat(madisonAttachDto).isNotNull();
        assertThat(madisonAttachDto.evaluatedAttributes().get(Attributes.BLEED_AMOUNT).value()).isEqualTo("2");
        assertThat(mapById(attachDelta.entities()).get(laptop.id()).evaluatedAttributes()
                .get(Attributes.ATTACHED_TO).value()).isEqualTo(madison.id().toString());
        assertThat(mapById(attachDelta.entities())).doesNotContainKey(aliceAsh.id());
        t.game().clearDirty();

        madison.detachView(laptop);
        View elderLib = addCard(t.game(), t.alice(), "100620", Region.IN_PLAY, 0);
        t.alice().attachView(elderLib);
        ClientGameUpdate detachAndElderDelta = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        assertThat(mapById(detachAndElderDelta.entities()).get(madison.id())
                .evaluatedAttributes().get(Attributes.BLEED_AMOUNT).value()).isEqualTo("1");
        ClientPlayer aliceWithElder = playerById(detachAndElderDelta.players(), t.alice().id());
        assertThat(aliceWithElder.evaluatedAttributes().get(Attributes.HAND_SIZE).value()).isEqualTo("8");
        t.game().clearDirty();

        // Scenario 3b: Player reconnect using ALL returns full snapshot cleanly even with empty dirtyEntities
        ClientGameUpdate reconnectFull = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        assertThat(reconnectFull.game()).isNotNull();
        assertThat(reconnectFull.removedEntityIds()).isNull();
        assertThat(mapById(reconnectFull.entities())).containsKeys(madison.id(), bobVamp.id(), elderLib.id());

        // Scenario 4: Deleting visible ASH_HEAP vs hidden Bob HAND produces removedEntityIds strictly per visibility
        t.game().removeEntity(aliceAsh.id());
        t.game().removeEntity(bobHandCard.id());

        ClientGameUpdate removeAliceView = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.DIRTY);
        ClientGameUpdate removeBobView = serializer.project(t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        assertThat(removeAliceView.removedEntityIds()).containsExactly(aliceAsh.id());
        assertThat(removeBobView.removedEntityIds()).containsExactlyInAnyOrder(aliceAsh.id(), bobHandCard.id());
        t.game().clearDirty();

        // Scenario 5: Phase change refreshes Alice's controlled minion actions without resending Bob's unrelated board
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        ClientGameUpdate phaseDeltaAlice = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.DIRTY);
        assertThat(phaseDeltaAlice.game()).isNotNull();
        assertThat(mapById(phaseDeltaAlice.entities())).containsKey(madison.id());
        assertThat(mapById(phaseDeltaAlice.entities())).doesNotContainKeys(bobVamp.id(), laptop.id());
        t.game().clearDirty();

        // Scenario 6: JSON serialization and error handling
        String json = serializer.toJson(t.game(), t.alice().id());
        JsonNode root = t.game().objectMapper().readTree(json);
        assertThat(root.get("mode").asText()).isEqualTo("ALL");
        assertThat(root.has("removedEntityIds")).isFalse();

        ObjectMapper failingMapper = mock(ObjectMapper.class);
        when(failingMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("boom") {
        });
        ClientStateSerializer failingSerializer = ClientStateSerializer.builder()
                .objectMapper(failingMapper)
                .build();
        assertThat(failingSerializer.objectMapper()).containsSame(failingMapper);
        assertThat(failingSerializer.profile()).isSameAs(ClientSerializationProfile.standard());
        assertThatThrownBy(() -> failingSerializer.toJson(t.game(), t.alice(), ClientSerializationMode.ALL))
                .isInstanceOf(EngineSerializationException.class);
    }

    @Test
    void shouldHandleOustedPlayersWithZeroCountsAndEmptyActions() {
        Table t = createTable();
        addCard(t.game(), t.bob(), "100104", Region.HAND, 0);
        addCard(t.game(), t.bob(), "200012", Region.CRYPT, 0);
        addCard(t.game(), t.bob(), "100104", Region.LIBRARY, 0);
        t.bob().set(Attributes.OUSTED, true);

        ClientGameUpdate update = ClientStateSerializer.create().project(t.game(), t.bob(), ClientSerializationMode.ALL);
        ClientPlayer bobSelf = update.players().stream()
                .filter(p -> p.id().equals(t.bob().id()))
                .findFirst()
                .orElseThrow();
        assertThat(bobSelf.cryptCount()).isZero();
        assertThat(bobSelf.libraryCount()).isZero();
        assertThat(bobSelf.handCount()).isZero();
        assertThat(bobSelf.possibleGameActions()).isEmpty();
    }

    @Test
    void shouldProjectEndPhaseForActivePlayerOnlyAndFilterToMandatoryActionsInMinionPhase() {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Active player sees END_PHASE; non-active player does not
        ClientGameUpdate aliceUnlock = serializer.project(t.game(), t.alice().id());
        ClientGameUpdate bobUnlock = serializer.project(t.game(), t.bob().id());
        assertThat(playerById(aliceUnlock.players(), t.alice().id()).possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.END_PHASE);
        assertThat(playerById(bobUnlock.players(), t.bob().id()).possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.END_PHASE);

        // In MINION phase: 0-blood vampire forces mandatory-only action projection for Alice
        t.game().view().setPhase(Phase.MINION);
        View emptyVamp = addMinion(t.game(), t.alice(), "200012", Region.READY, 0);
        View richVamp = addMinion(t.game(), t.alice(), "201557", Region.READY, 4);
        View bobEmptyVamp = addMinion(t.game(), t.bob(), "200012", Region.READY, 0);
        addCard(t.game(), t.alice(), "100845", Region.HAND, 0);
        t.game().clearDirty();

        ClientGameUpdate minionRestricted = serializer.project(t.game(), t.alice().id());
        ClientPlayer aliceRestricted = playerById(minionRestricted.players(), t.alice().id());
        assertThat(aliceRestricted.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.END_PHASE, StandardGameActions.DRAW_CARD);

        Map<UUID, ClientEntity> restrictedEntities = mapById(minionRestricted.entities());
        assertThat(restrictedEntities.get(emptyVamp.id()).usableGameActions())
                .extracting(ClientChooseAction::actionId)
                .containsExactly(StandardGameActions.HUNT);
        assertThat(restrictedEntities.get(richVamp.id()).usableGameActions()).isEmpty();
        assertThat(restrictedEntities.get(bobEmptyVamp.id()).usableGameActions()).isNull();

        // Satisfying mandatory blood restores END_PHASE and optional actions in DIRTY delta
        emptyVamp.set(Attributes.BLOOD, 1);
        ClientGameUpdate restoredDelta = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.DIRTY);
        ClientPlayer aliceRestored = playerById(restoredDelta.players(), t.alice().id());
        assertThat(aliceRestored.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.END_PHASE);
        assertThat(mapById(restoredDelta.entities()).get(richVamp.id()).usableGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.BLEED, "100845");

        // Entering DISCARD phase projects DISCARD_CARD for Alice while discard action remains, then hides it once spent
        t.game().view().setPhase(Phase.DISCARD);
        t.game().handleAllEvents();
        ClientPlayer aliceDiscard = playerById(
                serializer.project(t.game(), t.alice().id()).players(),
                t.alice().id());
        ClientPlayer bobDiscard = playerById(
                serializer.project(t.game(), t.bob().id()).players(),
                t.bob().id());
        assertThat(aliceDiscard.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.DISCARD_CARD);
        assertThat(bobDiscard.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.DISCARD_CARD);

        t.alice().set(Attributes.DISCARD_ACTIONS, 0);
        ClientPlayer aliceAfterDiscard = playerById(
                serializer.project(t.game(), t.alice().id()).players(),
                t.alice().id());
        assertThat(aliceAfterDiscard.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.DISCARD_CARD);
    }

    @Test
    void shouldProjectPassCancelPriorityOnlyToPriorityHolderDuringCancelWindow() {
        var cards = StandardCards.create();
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
        UUID charlieExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlieE = EntityUtils.player("Charlie", gameId, charlieExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlieE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlieE.id().toString());
        charlieE.set(Attributes.PREDATOR, bobE.id().toString());
        charlieE.set(Attributes.PREY, aliceE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlieE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlieE)
                .build();
        game.reconcile();
        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);
        PlayerView charlie = game.getView(charlieE.id(), PlayerView.class);
        View ascendance = addCard(game, alice, "100104", Region.HAND, 0);

        game.view().setActivePlayer(alice.id());
        game.view().setPhase(Phase.MASTER);
        game.handleAllEvents();
        game.clearDirty();

        // Alice plays Ascendance -> CANCEL_WINDOW opens with priority on Bob
        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId("100104")
                .subjectId(ascendance.id())
                .providerId(ascendance.id())
                .build());
        game.handleAllEvents();

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientPlayer aliceOpen = playerById(serializer.project(game, alice.id()).players(), alice.id());
        ClientPlayer bobOpen = playerById(serializer.project(game, bob.id()).players(), bob.id());
        ClientPlayer charlieOpen = playerById(serializer.project(game, charlie.id()).players(), charlie.id());

        assertThat(bobOpen.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.PASS_CANCEL_PRIORITY);
        assertThat(aliceOpen.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.PASS_CANCEL_PRIORITY);
        assertThat(charlieOpen.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.PASS_CANCEL_PRIORITY);

        // Bob chooses PASS_CANCEL_PRIORITY -> DIRTY update shows action on Charlie and cleared from Bob
        game.clearDirty();
        ClientChooseAction bobPass = bobOpen.possibleGameActions().stream()
                .filter(a -> StandardGameActions.PASS_CANCEL_PRIORITY.equals(a.actionId()))
                .findFirst()
                .orElseThrow();
        game.input().receive(bobExt, ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(bob.id())
                .actionId(bobPass.actionId())
                .subjectId(bobPass.subjectId())
                .providerId(bobPass.providerId())
                .build());
        game.handleAllEvents();

        ClientPlayer bobAfterPass = playerById(
                serializer.project(game, bob.id(), ClientSerializationMode.DIRTY).players(),
                bob.id());
        ClientPlayer charlieAfterPass = playerById(
                serializer.project(game, charlie.id(), ClientSerializationMode.DIRTY).players(),
                charlie.id());
        assertThat(bobAfterPass.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.PASS_CANCEL_PRIORITY);
        assertThat(charlieAfterPass.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.PASS_CANCEL_PRIORITY);

        // Charlie passes -> cancel window closes, Ascendance resolves (+1 pool), no player has PASS_CANCEL_PRIORITY
        game.clearDirty();
        game.input().receive(charlieExt, ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(charlie.id())
                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                .build());
        game.handleAllEvents();

        ClientPlayer charlieClosed = playerById(
                serializer.project(game, charlie.id(), ClientSerializationMode.DIRTY).players(),
                charlie.id());
        assertThat(charlieClosed.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.PASS_CANCEL_PRIORITY);
        assertThat(alice.pool()).isEqualTo(21);
    }

    @Test
    void shouldAssignMonotonicIndexWhenMovingCardsAndMinionsToAshHeap() {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        View firstCard = addCard(t.game(), t.alice(), "100104", Region.HAND, 2);
        View secondCard = addCard(t.game(), t.alice(), "100845", Region.AS_IS_PLAYED, 0);
        View thirdMinion = addMinion(t.game(), t.alice(), "201557", Region.READY, 3);
        View bobCard = addCard(t.game(), t.bob(), "100616", Region.HAND, 1);

        firstCard.moveTo(Region.ASH_HEAP);
        secondCard.moveTo(Region.ASH_HEAP);
        thirdMinion.moveTo(Region.ASH_HEAP);
        bobCard.moveTo(Region.ASH_HEAP);

        assertThat(firstCard.optionalInteger(Attributes.INDEX, -1)).isEqualTo(0);
        assertThat(secondCard.optionalInteger(Attributes.INDEX, -1)).isEqualTo(1);
        assertThat(thirdMinion.optionalInteger(Attributes.INDEX, -1)).isEqualTo(2);
        assertThat(bobCard.optionalInteger(Attributes.INDEX, -1)).isEqualTo(0);

        // Moving an already-in-ASH_HEAP card again must not alter its index
        firstCard.moveTo(Region.ASH_HEAP);
        assertThat(firstCard.optionalInteger(Attributes.INDEX, -1)).isEqualTo(0);

        Map<UUID, ClientEntity> projected = mapById(
                serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL).entities());
        assertThat(projected.get(firstCard.id()).attributes()).containsEntry(Attributes.INDEX, "0");
        assertThat(projected.get(secondCard.id()).attributes()).containsEntry(Attributes.INDEX, "1");
        assertThat(projected.get(thirdMinion.id()).attributes()).containsEntry(Attributes.INDEX, "2");
        assertThat(projected.get(bobCard.id()).attributes()).containsEntry(Attributes.INDEX, "0");
    }

    @Test
    void shouldProjectInfluenceDrawCryptInPossibleGameActionsWhenActivePlayerHasFourTransfers() {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        View cryptCard = addCard(t.game(), t.alice(), "200077", Region.CRYPT, 0);
        t.alice().set(Attributes.POOL, 10);
        t.game().view().setActivePlayer(t.alice().id());
        t.game().view().setPhase(Phase.INFLUENCE);
        t.game().handleAllEvents();

        // With 3 transfers, standard_influence_draw_crypt is not offered
        t.alice().set(Attributes.TRANSFERS, 3);
        ClientPlayer aliceWithThree = playerById(
                serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL).players(),
                t.alice().id());
        assertThat(aliceWithThree.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .doesNotContain(StandardGameActions.INFLUENCE_DRAW_CRYPT);

        // With 4 transfers and >= 1 pool, standard_influence_draw_crypt IS offered
        t.alice().set(Attributes.TRANSFERS, 4);
        ClientPlayer aliceWithFour = playerById(
                serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL).players(),
                t.alice().id());
        assertThat(aliceWithFour.possibleGameActions())
                .extracting(ClientChooseAction::actionId)
                .contains(StandardGameActions.INFLUENCE_DRAW_CRYPT);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.INFLUENCE_DRAW_CRYPT)
                .build());
        t.game().handleAllEvents();

        assertThat(t.alice().transfers()).isZero();
        assertThat(t.alice().pool()).isEqualTo(9);
        assertThat(t.alice().uncontrolled()).extracting(View::id).contains(cryptCard.id());
    }

    @Test
    void omitsHuntAmountFromAlliesWhileRetainingItForVampires() {
        Table t = createTable();
        // Carlton Van Wyk (100298): ready Ally with attached Aaron's Feeding Razor (+1 huntAmount)
        Entity allyE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "100298")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.LIFE, 4)
                .build();
        t.game().registerEntity(allyE);
        CardView ally = t.game().getView(allyE.id(), CardView.class);

        Entity razorE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "100003")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, 0)
                .build();
        t.game().registerEntity(razorE);
        CardView razor = t.game().getView(razorE.id(), CardView.class);
        ally.attachView(razor);

        Entity vampE = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "200894")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 6)
                .build();
        t.game().registerEntity(vampE);
        MinionView vampire = t.game().getView(vampE.id(), MinionView.class);
        t.game().reconcile();

        ClientStateSerializer serializer = ClientStateSerializer.create();
        Map<UUID, ClientEntity> entities = mapById(
                serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL).entities());

        ClientEntity allyDto = entities.get(ally.id());
        assertThat(allyDto.evaluatedAttributes()).doesNotContainKey(Attributes.HUNT_AMOUNT);
        assertThat(allyDto.evaluatedAttributes().get(Attributes.LIFE).value()).isEqualTo("4");

        ClientEntity vampireDto = entities.get(vampire.id());
        assertThat(vampireDto.evaluatedAttributes().get(Attributes.HUNT_AMOUNT).value()).isEqualTo("1");

        // Uncontrolled face-up ally exposes its recruited effectLevel to both controller and opponents
        Entity uncAllyE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, t.alice().id())
                .attribute(Attributes.CONTROLLER, t.alice().id())
                .attribute(Attributes.CARD_ID, "101519") // Puppeteer
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.LIFE, 1)
                .attribute(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)
                .build();
        t.game().registerEntity(uncAllyE);
        t.game().reconcile();

        Map<UUID, ClientEntity> aliceAll = mapById(
                serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL).entities());
        Map<UUID, ClientEntity> bobAll = mapById(
                serializer.project(t.game(), t.bob().id(), ClientSerializationMode.ALL).entities());
        assertThat(aliceAll.get(uncAllyE.id()).attributes())
                .containsEntry(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(bobAll.get(uncAllyE.id()).attributes())
                .containsEntry(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
    }

    @Test
    void shouldProjectExplanationsForPlayerHandSizeMasterActionsTransfersAndDiscardActions() {
        Table t = createTable();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Delayed replacements (card-backed + fallback) + temporary hand-size bonus reflected on effective handSize explanations
        t.alice().addDelayedReplacement(
                Phase.UNLOCK,
                net.vekn.vtes.effects.DrawContext.cardPlayReplacement(null, "102137", null, null, false));
        t.alice().addDelayedActionReplacement(
                net.vekn.vtes.effects.DrawContext.cardPlayReplacement(null, "100617", null, null, true));
        t.alice().addDelayedReplacement(Phase.DISCARD);
        t.alice().set(Attributes.TEMP_HAND_SIZE_EOT, 1);

        // Information Highway (100984) grants +2 influence transfers
        addCard(t.game(), t.alice(), "100984", Region.IN_PLAY, 0);
        // Nana Buruku (201035) has TWO_BASE_MASTER_PHASE_ACTIONS
        addMinion(t.game(), t.alice(), "201035", Region.READY, 8);
        // Set discardActions and extra discard-phase action via Sargon / Barrens or attribute effect
        t.alice().set(Attributes.DISCARD_ACTIONS, 2);
        t.alice().set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 1);

        ClientGameUpdate update = serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        ClientPlayer aliceDto = playerById(update.players(), t.alice().id());

        ClientValue handSizeVal = aliceDto.evaluatedAttributes().get(Attributes.HAND_SIZE);
        assertThat(handSizeVal.value()).isEqualTo("6"); // 7 + 1 (Nana Buruku) + 1 (EOT) - 3 (delayed)
        assertThat(handSizeVal.explanations())
                .anyMatch(e -> e.contains("+1 hand size until end of turn"))
                .contains("-1 hand size from Wake with Evening's Freshness (delayed replacement until next unlock phase)")
                .contains("-1 hand size from Elder Impersonation (delayed replacement until end of action)")
                .contains("-1 hand size from delayed replacement (until discard phase)");

        ClientValue masterVal = aliceDto.evaluatedAttributes().get(Attributes.MASTER_ACTIONS);
        assertThat(masterVal.value()).isEqualTo("1");
        assertThat(masterVal.explanations())
                .anyMatch(e -> e.contains("base master phase action"))
                .anyMatch(e -> e.contains("+1 bonus next master phase"));

        ClientValue transferVal = aliceDto.evaluatedAttributes().get(Attributes.TRANSFERS);
        assertThat(transferVal.value()).isEqualTo("4");
        assertThat(transferVal.explanations())
                .anyMatch(e -> e.contains("Information Highway"));

        ClientValue discardVal = aliceDto.evaluatedAttributes().get(Attributes.DISCARD_ACTIONS);
        assertThat(discardVal.value()).isEqualTo("2");
        assertThat(aliceDto.attributes()).containsEntry(Attributes.DISCARD_ACTIONS, "2");
    }

    @Test
    void shouldProjectCorruptionCountersOnInPlayMinions() {
        Table t = createTable();
        View vampire = addMinion(t.game(), t.bob(), "200881", Region.READY, 4);
        String expected = t.alice().id() + ":2," + t.bob().id() + ":1";
        vampire.set(Attributes.CORRUPTION_COUNTERS, expected);

        ClientStateSerializer serializer = ClientStateSerializer.create();
        Map<UUID, ClientEntity> entities = mapById(
                serializer.project(t.game(), t.alice().id(), ClientSerializationMode.ALL).entities());

        ClientEntity vampireDto = entities.get(vampire.id());
        assertThat(vampireDto.evaluatedAttributes())
                .containsKey(Attributes.CORRUPTION_COUNTERS);
        assertThat(vampireDto.evaluatedAttributes().get(Attributes.CORRUPTION_COUNTERS).value())
                .isEqualTo(expected);
    }

    @Test
    void shouldProjectActionPromptAndCloseActionInPostActionWindowWithFreakDrive() {
        Table t = createTable();
        View vampire = addMinion(t.game(), t.alice(), "200881", Region.READY, 4);
        vampire.set(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR);
        View freakDrive = addCard(t.game(), t.alice(), "100788", Region.HAND, 0);
        // Add a library card so Freak Drive replaces cleanly
        addCard(t.game(), t.alice(), "100199", Region.LIBRARY, 0);
        t.game().reconcile();

        // Declare bleed and advance through block decline into POST_ACTION
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(vampire.id())
                .build());
        passAllCancelPriority(t.game());

        ActionView action = t.game().view().currentAction().orElseThrow();
        while (action.state() != ActionState.POST_ACTION) {
            UUID imp = action.impulsePlayerId().orElseThrow();
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            if (action.state() == ActionState.SELECT_BLOCKERS && action.canPlayerDeclineBlocks(imp)) {
                t.game().input().receive(impExt, DeclineBlocks.builder()
                        .gameId(t.game().id())
                        .playerId(imp)
                        .build());
            } else {
                t.game().input().receive(impExt, PassActionImpulse.builder()
                        .gameId(t.game().id())
                        .playerId(imp)
                        .build());
            }
            passAllCancelPriority(t.game());
            action = t.game().view().currentAction().orElseThrow();
        }

        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate postActionUpdate = serializer.project(
                t.game(), t.alice().id(), ClientSerializationMode.ALL);
        assertThat(postActionUpdate.prompts()).isNotNull();
        assertThat(postActionUpdate.prompts().actionPrompt()).isNotNull();
        assertThat(postActionUpdate.prompts().actionPrompt().state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(postActionUpdate.prompts().actionPrompt().canPassImpulse()).isTrue();

        Map<UUID, ClientEntity> entities = mapById(postActionUpdate.entities());
        assertThat(entities.get(vampire.id()).usableGameActions())
                .anyMatch(a -> "100788".equals(a.actionId())
                        && vampire.id().equals(a.subjectId())
                        && freakDrive.id().equals(a.providerId()));

        // Play Freak Drive in POST_ACTION -> vampire unlocks, action stays in POST_ACTION with prompt
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100788")
                .subjectId(vampire.id())
                .providerId(freakDrive.id())
                .build());
        passAllCancelPriority(t.game());
        assertThat(vampire.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().currentAction()).isPresent();
        assertThat(t.game().view().currentAction().orElseThrow().state()).isEqualTo(ActionState.POST_ACTION);

        ClientGameUpdate afterFreakDrive = serializer.project(
                t.game(), t.alice().id(), ClientSerializationMode.ALL);
        assertThat(afterFreakDrive.prompts()).isNotNull();
        assertThat(afterFreakDrive.prompts().actionPrompt()).isNotNull();
        assertThat(afterFreakDrive.prompts().actionPrompt().state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(afterFreakDrive.prompts().actionPrompt().canPassImpulse()).isTrue();

        // Passing impulse in POST_ACTION cleanly closes the action
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        passAllCancelPriority(t.game());
        assertThat(t.game().view().currentAction()).isEmpty();

        ClientGameUpdate closedUpdate = serializer.project(
                t.game(), t.alice().id(), ClientSerializationMode.ALL);
        assertThat(closedUpdate.action()).isNull();
        assertThat(closedUpdate.prompts() == null ? null : closedUpdate.prompts().actionPrompt()).isNull();
    }

    @Test
    void shouldRefreshInPlayMinionStrengthInDirtyDeltaWhenGlobalEffectCardEntersAndLeavesPlay() {
        Table t = createTable();
        View aliceVamp = addMinion(t.game(), t.alice(), "200881", Region.READY, 4);
        View bobVamp = addMinion(t.game(), t.bob(), "200012", Region.READY, 4);
        View esprit = addCard(t.game(), t.alice(), "100663", Region.HAND, 0);
        t.game().reconcile();
        t.game().clearDirty();

        ClientStateSerializer serializer = ClientStateSerializer.create();

        // Moving Esprit de Corps into play (without touching aliceVamp directly) refreshes aliceVamp in DIRTY delta
        esprit.moveTo(Region.IN_PLAY);
        t.alice().reconcile();

        ClientGameUpdate enterDeltaForBob = serializer.project(
                t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        ClientEntity aliceDtoOnEnter = mapById(enterDeltaForBob.entities()).get(aliceVamp.id());
        assertThat(aliceDtoOnEnter).isNotNull();
        assertThat(aliceDtoOnEnter.evaluatedAttributes().get(Attributes.STRENGTH).value()).isEqualTo("2");
        assertThat(aliceDtoOnEnter.evaluatedAttributes().get(Attributes.STRENGTH).explanations())
                .contains("+1 strength from Esprit de Corps");
        ClientEntity bobDtoOnEnter = mapById(enterDeltaForBob.entities()).get(bobVamp.id());
        assertThat(bobDtoOnEnter).isNotNull();
        assertThat(bobDtoOnEnter.evaluatedAttributes().get(Attributes.STRENGTH).value()).isEqualTo("1");

        t.game().clearDirty();

        // Burning Esprit de Corps to ASH_HEAP refreshes aliceVamp back to 1 in DIRTY delta
        esprit.moveTo(Region.ASH_HEAP);
        t.alice().reconcile();

        ClientGameUpdate leaveDeltaForBob = serializer.project(
                t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        ClientEntity aliceDtoOnLeave = mapById(leaveDeltaForBob.entities()).get(aliceVamp.id());
        assertThat(aliceDtoOnLeave).isNotNull();
        assertThat(aliceDtoOnLeave.evaluatedAttributes().get(Attributes.STRENGTH).value()).isEqualTo("1");
        assertThat(aliceDtoOnLeave.evaluatedAttributes().get(Attributes.STRENGTH).explanations())
                .doesNotContain("+1 strength from Esprit de Corps");
    }

    private static Map<UUID, ClientEntity> mapById(List<ClientEntity> entities) {
        return entities.stream().collect(java.util.stream.Collectors.toMap(ClientEntity::id, e -> e));
    }

    private static ClientPlayer playerById(List<ClientPlayer> players, UUID playerId) {
        return players.stream()
                .filter(p -> p.id().equals(playerId))
                .findFirst()
                .orElseThrow();
    }
}
