package net.vekn.vtes.messages;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientActionLogEntry;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.Views;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InGameChatTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldRoundTripSendChatMessageAndRejectBlankOrOverlongMessages() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        SendChatMessage msg = SendChatMessage.builder()
                .gameId(gameId)
                .playerId(playerId)
                .message("  Deal? No bleed next turn!\r\nPlease.  ")
                .build();
        assertThat(msg.message()).isEqualTo("Deal? No bleed next turn!\nPlease.");

        String json = MAPPER.writeValueAsString(msg);
        assertThat(json).contains("\"type\":\"SEND_CHAT_MESSAGE\"");
        GameMessage parsed = MAPPER.readValue(json, GameMessage.class);
        assertThat(parsed).isInstanceOf(SendChatMessage.class);
        assertThat(((SendChatMessage) parsed).message()).isEqualTo("Deal? No bleed next turn!\nPlease.");

        assertThatThrownBy(() -> SendChatMessage.builder().gameId(gameId).playerId(playerId).message("   ").build())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SendChatMessage.builder()
                .gameId(gameId)
                .playerId(playerId)
                .message("x".repeat(SendChatMessage.MAX_MESSAGE_LENGTH + 1))
                .build())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldPersistChatHistoryInGameJsonAndBroadcastToPlayersAndSpectators() {
        List<OutboundGameMessage> sent = new ArrayList<>();
        Environment env = new Environment.Builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .triggerDefinitions(StandardTriggers.create())
                .output((recipientExternalId, message) -> sent.add(message))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceId = UUID.randomUUID();
        UUID bobId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID spectatorExt = UUID.randomUUID();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .attribute(Attributes.ROUND, 2)
                        .attribute(Attributes.PHASE, Phase.MINION)
                        .attribute(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION)
                        .attribute(Attributes.ACTIVE_PLAYER, aliceId)
                        .build())
                .entity(Entity.builder()
                        .id(aliceId)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, aliceId)
                        .attribute(Attributes.CONTROLLER, aliceId)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, aliceExt)
                        .attribute(Attributes.PLAYER_NAME, "Alice")
                        .attribute(Attributes.PREDATOR, bobId)
                        .attribute(Attributes.PREY, bobId)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(bobId)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, bobId)
                        .attribute(Attributes.CONTROLLER, bobId)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, bobExt)
                        .attribute(Attributes.PLAYER_NAME, "Bob")
                        .attribute(Attributes.PREDATOR, aliceId)
                        .attribute(Attributes.PREY, aliceId)
                        .attribute(Attributes.POOL, 28)
                        .build())
                .build();
        game.clearDirty();

        // Bob (non-active player) can chat at any time without holding impulse
        game.input().receive(bobExt, SendChatMessage.builder()
                .gameId(gameId)
                .playerId(bobId)
                .message("Good luck everyone!")
                .build());
        game.sendGameState(ClientSerializationMode.DIRTY, Set.of(spectatorExt));

        assertThat(sent).hasSize(3);
        for (OutboundGameMessage msg : sent) {
            GameStateMessage stateMsg = (GameStateMessage) msg;
            assertThat(stateMsg.state().actionLog()).hasSize(1);
            ClientActionLogEntry entry = stateMsg.state().actionLog().getFirst();
            assertThat(entry.gameActionId()).isEqualTo(GameView.CHAT_LOG_ACTION_ID);
            assertThat(entry.playerId()).isEqualTo(bobId);
            assertThat(entry.playerName()).isEqualTo("Bob");
            assertThat(entry.label()).isEqualTo("Good luck everyone!");
            assertThat(entry.round()).isEqualTo(2);
            assertThat(entry.phase()).isEqualTo(Phase.MINION);
            assertThat(entry.detail()).isNotBlank();
        }

        // Persisting to JSON and reconstituting preserves the full chat history
        String snapshotJson = game.toJson();
        sent.clear();
        Game reloaded = new Game.Builder()
                .environment(env)
                .id(gameId)
                .fromJson(snapshotJson)
                .build();
        reloaded.reconcile();
        reloaded.sendGameState(reloaded.getView(aliceId, net.vekn.vtes.views.PlayerView.class),
                ClientSerializationMode.ALL);

        assertThat(sent).hasSize(1);
        GameStateMessage reloadedAll = (GameStateMessage) sent.getFirst();
        assertThat(reloadedAll.state().actionLog())
                .extracting(ClientActionLogEntry::gameActionId, ClientActionLogEntry::label, ClientActionLogEntry::playerName)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(
                        GameView.CHAT_LOG_ACTION_ID, "Good luck everyone!", "Bob"));
    }
}
