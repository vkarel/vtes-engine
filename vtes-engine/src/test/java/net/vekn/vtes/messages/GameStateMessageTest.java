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
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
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

        private record SentMessage(UUID externalPlayerId, OutboundGameMessage message) {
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
        void shouldSerializeAndDeserializeGameStateMessagePolymorphicallyAndValidateFields() throws Exception {
                Table t = createTable();
                addCard(t.game(), t.alice(), "100104", Region.HAND, 0);
                ClientGameUpdate payload = t.game().clientStateSerializer().project(t.game(), t.alice(),
                                ClientSerializationMode.ALL);

                GameStateMessage msg = GameStateMessage.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .sequence(5L)
                                .state(payload)
                                .build();
                assertThat(msg.isSpectator()).isFalse();

                String json = t.game().objectMapper().writeValueAsString(msg);
                JsonNode root = t.game().objectMapper().readTree(json);
                assertThat(root.get("type").asText()).isEqualTo("GAME_STATE");
                assertThat(root.get("gameId").asText()).isEqualTo(t.game().id().toString());
                assertThat(root.get("playerId").asText()).isEqualTo(t.alice().id().toString());
                assertThat(root.get("sequence").asLong()).isEqualTo(5L);
                assertThat(root.has("spectator")).isFalse();
                assertThat(root.get("state").get("mode").asText()).isEqualTo("ALL");
                assertThat(root.get("state").has("removedEntityIds")).isFalse();

                GameMessage asBase = t.game().objectMapper().readValue(json, GameMessage.class);
                assertThat(asBase).isInstanceOf(GameStateMessage.class);
                OutboundGameMessage asOutbound = t.game().objectMapper().readValue(json, OutboundGameMessage.class);
                assertThat(asOutbound).isInstanceOf(GameStateMessage.class);
                GameStateMessage parsed = (GameStateMessage) asOutbound;
                assertThat(parsed.gameId()).isEqualTo(msg.gameId());
                assertThat(parsed.playerId()).isEqualTo(msg.playerId());
                assertThat(parsed.sequence()).isEqualTo(5L);
                assertThat(parsed.isSpectator()).isFalse();
                assertThat(parsed.state()).isEqualTo(msg.state());

                // Spectator update (playerId == null)
                ClientGameUpdate spectatorPayload = t.game().clientStateSerializer().project(
                                t.game(), (UUID) null, ClientSerializationMode.ALL);
                GameStateMessage spectatorMsg = GameStateMessage.builder()
                                .gameId(t.game().id())
                                .playerId(null)
                                .sequence(6L)
                                .state(spectatorPayload)
                                .build();
                assertThat(spectatorMsg.playerId()).isNull();
                assertThat(spectatorMsg.isSpectator()).isTrue();
                assertThat(spectatorMsg.sequence()).isEqualTo(6L);

                String spectatorJson = t.game().objectMapper().writeValueAsString(spectatorMsg);
                JsonNode spectatorRoot = t.game().objectMapper().readTree(spectatorJson);
                assertThat(spectatorRoot.get("type").asText()).isEqualTo("GAME_STATE");
                assertThat(spectatorRoot.has("playerId")).isFalse();
                assertThat(spectatorRoot.has("spectator")).isFalse();
                assertThat(spectatorRoot.get("sequence").asLong()).isEqualTo(6L);

                OutboundGameMessage parsedSpectatorOutbound = t.game().objectMapper().readValue(spectatorJson,
                                OutboundGameMessage.class);
                assertThat(parsedSpectatorOutbound).isInstanceOf(GameStateMessage.class);
                GameStateMessage parsedSpectator = (GameStateMessage) parsedSpectatorOutbound;
                assertThat(parsedSpectator.playerId()).isNull();
                assertThat(parsedSpectator.isSpectator()).isTrue();
                assertThat(parsedSpectator.sequence()).isEqualTo(6L);
                assertThat(parsedSpectator.state()).isEqualTo(spectatorPayload);

                assertThatThrownBy(() -> GameStateMessage.builder().playerId(t.alice().id()).state(payload).build())
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("GameId is null");
                assertThatThrownBy(
                                () -> GameStateMessage.builder().gameId(t.game().id()).playerId(t.alice().id()).build())
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("State is null");
                assertThatThrownBy(() -> GameStateMessage.builder().state(null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("State is null");
                assertThatThrownBy(() -> GameStateMessage.builder().sequence(-1L))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("Sequence must be non-negative");
        }

        @Test
        void shouldEnforceInboundVsOutboundTypeSeparation() {
                Table t = createTable();
                ClientGameUpdate payload = t.game().clientStateSerializer().project(t.game(), t.alice(),
                                ClientSerializationMode.ALL);
                GameStateMessage outbound = GameStateMessage.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .state(payload)
                                .build();
                ChooseGameAction inbound = ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId("draw_card")
                                .build();

                assertThat(outbound).isInstanceOf(OutboundGameMessage.class);
                assertThat(outbound).isInstanceOf(GameMessage.class);
                assertThat(outbound).isNotInstanceOf(InboundGameMessage.class);

                assertThat(inbound).isInstanceOf(InboundGameMessage.class);
                assertThat(inbound).isInstanceOf(GameMessage.class);
                assertThat(inbound).isNotInstanceOf(OutboundGameMessage.class);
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

                assertThat(t.sent()).extracting(SentMessage::externalPlayerId)
                                .containsExactlyInAnyOrder(t.aliceExt(), t.bobExt());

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

                // Mutate state: Alice returns a secret hand card -> LIBRARY, plays another ->
                // AS_IS_PLAYED, and Bob is ousted
                View aliceAsPlayed = addCard(t.game(), t.alice(), "100845", Region.HAND, 1);
                t.game().clearDirty();

                aliceHand.moveTo(Region.LIBRARY);
                aliceAsPlayed.moveTo(Region.AS_IS_PLAYED);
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
                assertThat(mapEntities(aliceDelta.state()).get(aliceAsPlayed.id()).region())
                                .isEqualTo(Region.AS_IS_PLAYED);
                assertThat(playerById(aliceDelta.state(), t.alice().id()).attributes())
                                .containsEntry(Attributes.POOL, "19");

                // Bob must NOT receive Alice's hidden hand->library UUID, DOES see revealed
                // AS_IS_PLAYED card and ousted status
                assertThat(bobDelta.state().mode()).isEqualTo(ClientSerializationMode.DIRTY);
                assertThat(bobDelta.state().removedEntityIds()).isNull();
                assertThat(mapEntities(bobDelta.state()).get(aliceAsPlayed.id()).region())
                                .isEqualTo(Region.AS_IS_PLAYED);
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

                // Reconnect Bob with ALL: sends to Bob only and preserves dirtyEntities for
                // upcoming broadcast
                t.game().sendGameState(t.bob(), ClientSerializationMode.ALL);
                assertThat(t.sent()).hasSize(1);
                assertThat(t.sent().get(0).externalPlayerId()).isEqualTo(t.bobExt());
                GameStateMessage bobReconnect = (GameStateMessage) t.sent().get(0).message();
                assertThat(bobReconnect.state().mode()).isEqualTo(ClientSerializationMode.ALL);
                // Custom profile applied
                assertThat(mapEntities(bobReconnect.state()).get(bobHand.id()).attributes())
                                .containsEntry(Attributes.INDEX, "0");
                assertThat(t.game().hasDirtyEntities()).isTrue();

                // Subsequent DIRTY broadcast still delivers Alice's pool change to both
                // players, then clears dirty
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

        @Test
        void shouldAdvanceMonotonicSequenceAcrossBroadcastsAndPersistAcrossReload() {
                Table t = createTable();
                addCard(t.game(), t.alice(), "100104", Region.HAND, 0);
                assertThat(t.game().view().messageSequence()).isZero();

                // First ALL broadcast advances sequence to 1 and does NOT dirty GameView
                t.game().sendGameState(ClientSerializationMode.ALL);
                assertThat(t.game().view().messageSequence()).isEqualTo(1L);
                assertThat(t.game().hasDirtyEntities()).isFalse();
                assertThat(t.sent()).extracting(s -> s.message().sequence()).containsExactly(1L, 1L);

                // Empty DIRTY broadcast does NOT advance sequence or emit messages
                t.sent().clear();
                t.game().sendGameState(ClientSerializationMode.DIRTY);
                assertThat(t.sent()).isEmpty();
                assertThat(t.game().view().messageSequence()).isEqualTo(1L);

                // Save and reload via JSON; sequence persists without triggering spurious DIRTY
                // delta
                String savedJson = t.game().toJson();
                List<SentMessage> reloadedSent = new ArrayList<>();
                Environment reloadEnv = Environment.builder()
                                .cards(t.game().cards())
                                .views(Views.instance())
                                .gameActionDefinitions(t.game().gameActionDefinitions())
                                .output((extId, msg) -> reloadedSent.add(new SentMessage(extId, msg)))
                                .clientStateSerializer(t.game().clientStateSerializer())
                                .build();
                Game reloaded = new Game.Builder()
                                .environment(reloadEnv)
                                .fromJson(savedJson)
                                .build();
                reloaded.reconcile();
                reloaded.clearDirty();

                assertThat(reloaded.view().messageSequence()).isEqualTo(1L);
                reloaded.sendGameState(ClientSerializationMode.DIRTY);
                assertThat(reloadedSent).isEmpty();
                assertThat(reloaded.view().messageSequence()).isEqualTo(1L);

                // Mutating reloaded game advances sequence from 1 -> 2
                reloaded.getView(t.alice().id(), PlayerView.class).set(Attributes.POOL, 18);
                reloaded.sendGameState(ClientSerializationMode.DIRTY);
                assertThat(reloaded.view().messageSequence()).isEqualTo(2L);
                assertThat(reloadedSent).extracting(s -> s.message().sequence()).containsOnly(2L);
        }

        @Test
        void shouldDispatchSpectatorSnapshotsAndBroadcastsWithRedactionAndDeduplication() {
                Table t = createTable();
                View aliceHand = addCard(t.game(), t.alice(), "100104", Region.HAND, 0);
                View aliceUnc = addCard(t.game(), t.alice(), "200077", Region.UNCONTROLLED, 0);
                View bobUnc = addCard(t.game(), t.bob(), "200012", Region.UNCONTROLLED, 0);
                View bobReady = addCard(t.game(), t.bob(), "101073", Region.IN_PLAY, 0);

                UUID spec1 = UUID.randomUUID();
                UUID spec2 = UUID.randomUUID();

                // Single spectator snapshot preserves dirtyEntities and uses current sequence
                // (0)
                assertThat(t.game().hasDirtyEntities()).isTrue();
                t.game().sendGameStateToSpectator(spec1, ClientSerializationMode.ALL);
                assertThat(t.game().hasDirtyEntities()).isTrue();
                assertThat(t.sent()).hasSize(1);
                SentMessage singleSpec = t.sent().getFirst();
                assertThat(singleSpec.externalPlayerId()).isEqualTo(spec1);
                assertThat(singleSpec.message().isSpectator()).isTrue();
                assertThat(singleSpec.message().playerId()).isNull();
                assertThat(singleSpec.message().sequence()).isZero();
                GameStateMessage specMsg = (GameStateMessage) singleSpec.message();
                Map<UUID, ClientEntity> specEntities = mapEntities(specMsg.state());
                assertThat(specEntities).containsKeys(aliceUnc.id(), bobUnc.id(), bobReady.id());
                assertThat(specEntities).doesNotContainKey(aliceHand.id());
                assertThat(specEntities.get(aliceUnc.id()).cardId()).isNull();
                assertThat(specEntities.get(bobUnc.id()).cardId()).isNull();
                assertThat(playerById(specMsg.state(), t.alice().id()).possibleGameActions()).isNull();

                // Broadcast ALL to players + deduplicated spectators advances sequence to 1 and
                // clears dirty
                t.sent().clear();
                t.game().sendGameState(ClientSerializationMode.ALL, List.of(spec1, spec2, spec1));
                assertThat(t.game().hasDirtyEntities()).isFalse();
                assertThat(t.sent()).hasSize(4); // Alice, Bob, spec1, spec2
                assertThat(t.sent()).extracting(SentMessage::externalPlayerId)
                                .containsExactlyInAnyOrder(t.aliceExt(), t.bobExt(), spec1, spec2);
                assertThat(t.sent().subList(2, 4)).extracting(SentMessage::externalPlayerId)
                                .containsExactly(spec1, spec2);
                assertThat(t.sent()).extracting(s -> s.message().sequence()).containsOnly(1L);
                assertThat(t.sent().get(2).message().isSpectator()).isTrue();
                assertThat(t.sent().get(3).message().isSpectator()).isTrue();

                // Empty DIRTY skipped for both single spectator and broadcast
                t.sent().clear();
                t.game().sendGameStateToSpectator(spec1, ClientSerializationMode.DIRTY);
                t.game().sendGameState(ClientSerializationMode.DIRTY, List.of(spec1, spec2));
                assertThat(t.sent()).isEmpty();
                assertThat(t.game().view().messageSequence()).isEqualTo(1L);

                // Validation checks
                assertThatThrownBy(() -> t.game().sendGameStateToSpectator(null, ClientSerializationMode.ALL))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> t.game().sendGameStateToSpectator(spec1, null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> t.game().sendGameState(null, List.of(spec1)))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> t.game().sendGameState(ClientSerializationMode.ALL, null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                List<UUID> withNull = new ArrayList<>();
                withNull.add(spec1);
                withNull.add(null);
                assertThatThrownBy(() -> t.game().sendGameState(ClientSerializationMode.ALL, withNull))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldRoundTripGameStateMessageWithOngoingActionAndPrompts() throws Exception {
                Table t = createTable();
                Entity vampE = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, t.alice().id())
                                .attribute(Attributes.CONTROLLER, t.alice().id())
                                .attribute(Attributes.CARD_ID, "200122")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, "5")
                                .build();
                Entity kindredCardE = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, t.alice().id())
                                .attribute(Attributes.CONTROLLER, t.alice().id())
                                .attribute(Attributes.CARD_ID, "101055")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                t.game().registerEntity(vampE);
                t.game().registerEntity(kindredCardE);
                t.alice().reconcile();

                t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                                .gameId(t.game().id())
                                .playerId(t.alice().id())
                                .actionId("101055")
                                .subjectId(vampE.id())
                                .providerId(kindredCardE.id())
                                .build());
                while (t.game().handleEvent()) {
                        // drain
                }
                t.sent().clear();
                t.game().sendGameState(ClientSerializationMode.ALL);

                GameStateMessage toAlice = t.latestByPlayerId().get(t.alice().id());
                assertThat(toAlice.state().gameAction()).isNotNull();
                assertThat(toAlice.state().prompts().argumentPrompt()).isNotNull();
                assertThat(toAlice.state().prompts().argumentPrompt().argumentName())
                                .isEqualTo(Attributes.TARGET_PLAYER);

                String json = t.game().objectMapper().writeValueAsString(toAlice);
                OutboundGameMessage decoded = t.game().objectMapper().readValue(json, OutboundGameMessage.class);
                assertThat(decoded).isInstanceOf(GameStateMessage.class);
                GameStateMessage parsed = (GameStateMessage) decoded;
                assertThat(parsed.state().gameAction().gameActionId()).isEqualTo("101055");
                assertThat(parsed.state().prompts().argumentPrompt().argumentName())
                                .isEqualTo(Attributes.TARGET_PLAYER);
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
