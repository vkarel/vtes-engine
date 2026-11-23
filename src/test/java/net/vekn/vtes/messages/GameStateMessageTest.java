package net.vekn.vtes.messages;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientEntity;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientPlayer;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientSerializationProfile;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameStateMessageTest {

    private record SentMessage(UUID externalPlayerId, GameMessage message) {
    }

    private record Table(
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            List<SentMessage> sent) {

        Map<UUID, GameStateMessage> latestByPlayerId() {
            Map<UUID, GameStateMessage> result = new LinkedHashMap<>();
            for (SentMessage entry : sent) {
                if (entry.message() instanceof GameStateMessage gsm) {
                    result.put(gsm.playerId(), gsm);
                }
            }
            return result;
        }
    }

    private static Table createTable() {
        return createTable(ClientStateSerializer.create());
    }

    private static Table createTable(ClientStateSerializer serializer) {
        var cards = StandardCards.create();
        GameActionDefinitions defs = StandardGameActions.create(cards);
        List<SentMessage> sent = new ArrayList<>();
        GameOutput output = (playerExtId, msg) -> sent.add(new SentMessage(playerExtId, msg));

        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(defs)
                .output(output)
                .clientStateSerializer(serializer)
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
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");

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
                bobExt,
                sent);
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

    @Test
    void shouldSerializeAndDeserializeGameStateMessagePolymorphicallyAndValidateNulls() throws Exception {
        Table t = createTable();
        addCard(t.game(), t.alice(), "100104", Region.HAND, 0);
        ClientGameUpdate payload = t.game().clientStateSerializer().project(t.game(), t.alice(), ClientSerializationMode.ALL);

        GameStateMessage msg = GameStateMessage.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .state(payload)
                .build();

        String json = t.game().objectMapper().writeValueAsString(msg);
        JsonNode root = t.game().objectMapper().readTree(json);
        assertThat(root.get("type").asText()).isEqualTo("GAME_STATE");
        assertThat(root.get("gameId").asText()).isEqualTo(t.game().id().toString());
        assertThat(root.get("playerId").asText()).isEqualTo(t.alice().id().toString());
        assertThat(root.get("state").get("mode").asText()).isEqualTo("ALL");
        assertThat(root.get("state").has("removedEntityIds")).isFalse();

        GameMessage deserialized = t.game().objectMapper().readValue(json, GameMessage.class);
        assertThat(deserialized).isInstanceOf(GameStateMessage.class);
        GameStateMessage parsed = (GameStateMessage) deserialized;
        assertThat(parsed.gameId()).isEqualTo(msg.gameId());
        assertThat(parsed.playerId()).isEqualTo(msg.playerId());
        assertThat(parsed.state()).isEqualTo(msg.state());

        assertThatThrownBy(() -> GameStateMessage.builder().playerId(t.alice().id()).state(payload).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("GameId is null");
        assertThatThrownBy(() -> GameStateMessage.builder().gameId(t.game().id()).state(payload).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> GameStateMessage.builder().gameId(t.game().id()).playerId(t.alice().id()).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("State is null");
        assertThatThrownBy(() -> GameStateMessage.builder().state(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("State is null");
    }

    @Test
    void shouldRejectGameStateMessageAsInboundInput() {
        Table t = createTable();
        ClientGameUpdate payload = t.game().clientStateSerializer().project(t.game(), t.alice(), ClientSerializationMode.ALL);
        GameStateMessage outbound = GameStateMessage.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .state(payload)
                .build();

        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), outbound))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outbound message");

        GameMessageHandler handler = new GameMessageHandler(t.game());
        assertThatThrownBy(() -> handler.handleGameStateMessage(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
    }

    @Test
    void shouldBroadcastFullSnapshotPerPlayerViaOutputAndClearDirty() {
        Table t = createTable();
        View aliceHand = addCard(t.game(), t.alice(), "100104", Region.HAND, 0);
        View aliceUnc = addCard(t.game(), t.alice(), "200077", Region.UNCONTROLLED, 0);
        View bobHand = addCard(t.game(), t.bob(), "100845", Region.HAND, 0);
        View bobUnc = addCard(t.game(), t.bob(), "200012", Region.UNCONTROLLED, 0);

        assertThat(t.game().hasDirtyEntities()).isTrue();
        t.game().sendGameState(ClientSerializationMode.ALL);
        assertThat(t.game().hasDirtyEntities()).isFalse();

        assertThat(t.sent()).hasSize(2);
        assertThat(t.sent().get(0).externalPlayerId()).isEqualTo(t.aliceExt());
        assertThat(t.sent().get(1).externalPlayerId()).isEqualTo(t.bobExt());

        Map<UUID, GameStateMessage> byPlayer = t.latestByPlayerId();
        GameStateMessage toAlice = byPlayer.get(t.alice().id());
        GameStateMessage toBob = byPlayer.get(t.bob().id());

        assertThat(toAlice.gameId()).isEqualTo(t.game().id());
        assertThat(toAlice.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        Map<UUID, ClientEntity> aliceEntities = mapEntities(toAlice.state());
        assertThat(aliceEntities).containsKeys(aliceHand.id(), aliceUnc.id(), bobUnc.id());
        assertThat(aliceEntities).doesNotContainKey(bobHand.id());
        assertThat(aliceEntities.get(aliceUnc.id()).cardId()).isEqualTo("200077");
        assertThat(aliceEntities.get(bobUnc.id()).cardId()).isNull();
        assertThat(playerById(toAlice.state(), t.alice().id()).possibleGameActions()).isNotNull();
        assertThat(playerById(toAlice.state(), t.bob().id()).possibleGameActions()).isNull();

        assertThat(toBob.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        Map<UUID, ClientEntity> bobEntities = mapEntities(toBob.state());
        assertThat(bobEntities).containsKeys(bobHand.id(), bobUnc.id(), aliceUnc.id());
        assertThat(bobEntities).doesNotContainKey(aliceHand.id());
        assertThat(bobEntities.get(bobUnc.id()).cardId()).isEqualTo("200012");
        assertThat(bobEntities.get(aliceUnc.id()).cardId()).isNull();
        assertThat(playerById(toBob.state(), t.bob().id()).possibleGameActions()).isNotNull();
        assertThat(playerById(toBob.state(), t.alice().id()).possibleGameActions()).isNull();
    }

    @Test
    void shouldBroadcastDirtyDeltasSkipEmptyUpdatesAndIncludeOustedPlayers() {
        Table t = createTable();
        View aliceHand = addCard(t.game(), t.alice(), "100104", Region.HAND, 0);
        t.game().clearDirty();

        // Clean state sends nothing in DIRTY mode
        t.game().sendGameState();
        assertThat(t.sent()).isEmpty();

        // Mutate state: Alice plays hand card -> AS_IS_PLAYED and Bob is ousted
        aliceHand.moveTo(Region.AS_IS_PLAYED);
        t.alice().set(Attributes.POOL, 19);
        t.bob().set(Attributes.OUSTED, true);

        t.game().sendGameState();
        assertThat(t.game().hasDirtyEntities()).isFalse();
        assertThat(t.sent()).hasSize(2);

        Map<UUID, GameStateMessage> byPlayer = t.latestByPlayerId();
        GameStateMessage aliceDelta = byPlayer.get(t.alice().id());
        GameStateMessage bobDelta = byPlayer.get(t.bob().id());

        assertThat(aliceDelta.state().mode()).isEqualTo(ClientSerializationMode.DIRTY);
        assertThat(aliceDelta.state().removedEntityIds()).containsExactly(aliceHand.id());
        assertThat(playerById(aliceDelta.state(), t.alice().id()).attributes())
                .containsEntry(Attributes.POOL, "19");

        // Bob must NOT receive Alice's played hidden hand UUID, but still receives ousted status
        assertThat(bobDelta.state().mode()).isEqualTo(ClientSerializationMode.DIRTY);
        assertThat(bobDelta.state().removedEntityIds()).isNull();
        assertThat(playerById(bobDelta.state(), t.bob().id()).attributes())
                .containsEntry(Attributes.OUSTED, "true");

        // Second consecutive DIRTY send emits nothing
        t.sent().clear();
        t.game().sendGameState(ClientSerializationMode.DIRTY);
        assertThat(t.sent()).isEmpty();
    }

    @Test
    void shouldSendSinglePlayerSnapshotWithoutClearingDirtyStateAndValidateArguments() {
        ClientSerializationProfile customProfile = ClientSerializationProfile.standard().toBuilder()
                .handAttribute(Attributes.INDEX)
                .build();
        ClientStateSerializer customSerializer = ClientStateSerializer.builder()
                .profile(customProfile)
                .build();
        Table t = createTable(customSerializer);
        View bobHand = addCard(t.game(), t.bob(), "100104", Region.HAND, 0);

        assertThat(t.game().output()).isNotNull();
        assertThat(t.game().clientStateSerializer()).isSameAs(customSerializer);

        // Initial clean baseline
        t.game().clearDirty();
        // Sending DIRTY to Bob when nothing is dirty skips sending
        t.game().sendGameState(t.bob().id(), ClientSerializationMode.DIRTY);
        assertThat(t.sent()).isEmpty();

        // Pending mutation before reconnect
        t.alice().set(Attributes.POOL, 15);
        assertThat(t.game().hasDirtyEntities()).isTrue();

        // Reconnect Bob with ALL: sends to Bob only and preserves dirtyEntities for upcoming broadcast
        t.game().sendGameState(t.bob(), ClientSerializationMode.ALL);
        assertThat(t.sent()).hasSize(1);
        assertThat(t.sent().get(0).externalPlayerId()).isEqualTo(t.bobExt());
        GameStateMessage bobReconnect = (GameStateMessage) t.sent().get(0).message();
        assertThat(bobReconnect.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        // Custom profile applied
        assertThat(mapEntities(bobReconnect.state()).get(bobHand.id()).attributes())
                .containsEntry(Attributes.INDEX, "0");
        assertThat(t.game().hasDirtyEntities()).isTrue();

        // Subsequent DIRTY broadcast still delivers Alice's pool change to both players, then clears dirty
        t.sent().clear();
        t.game().sendGameState();
        assertThat(t.sent()).hasSize(2);
        assertThat(t.game().hasDirtyEntities()).isFalse();

        // Argument validation checks
        assertThatThrownBy(() -> t.game().sendGameState(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().sendGameState((UUID) null, ClientSerializationMode.ALL))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().sendGameState(t.alice().id(), null))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().sendGameState((PlayerView) null, ClientSerializationMode.ALL))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().sendGameState(t.alice(), null))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().sendGameState(bobHand.id(), ClientSerializationMode.ALL))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThatThrownBy(() -> t.game().sendGameState(UUID.randomUUID(), ClientSerializationMode.ALL))
                .isInstanceOf(EngineNoSuchElementException.class);
    }

    private static Map<UUID, ClientEntity> mapEntities(ClientGameUpdate update) {
        return update.entities().stream().collect(java.util.stream.Collectors.toMap(ClientEntity::id, e -> e));
    }

    private static ClientPlayer playerById(ClientGameUpdate update, UUID playerId) {
        return update.players().stream()
                .filter(p -> p.id().equals(playerId))
                .findFirst()
                .orElseThrow();
    }
}
