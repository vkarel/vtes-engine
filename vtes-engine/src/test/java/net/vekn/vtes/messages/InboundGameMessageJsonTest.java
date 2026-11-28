package net.vekn.vtes.messages;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.node.ObjectNode;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InboundGameMessageJsonTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void allInboundMessagesRoundTripPolymorphicallyViaGameMessageAndInboundGameMessage() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID entityId = UUID.randomUUID();
        UUID otherEntityId = UUID.randomUUID();

        ChooseGameAction chooseGameActionFull = ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(playerId)
                .actionId("bleed")
                .subjectId(entityId)
                .providerId(otherEntityId)
                .build();
        assertPolymorphicRoundTrip(chooseGameActionFull, "CHOOSE_GAME_ACTION", ChooseGameAction.class, msg -> {
            assertThat(msg.gameId()).isEqualTo(gameId);
            assertThat(msg.playerId()).isEqualTo(playerId);
            assertThat(msg.actionId()).isEqualTo("bleed");
            assertThat(msg.subjectId()).isEqualTo(entityId);
            assertThat(msg.providerId()).isEqualTo(otherEntityId);
        });

        ChooseGameAction chooseGameActionMinimal = ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(playerId)
                .actionId("unlock")
                .build();
        String minimalJson = OBJECT_MAPPER.writeValueAsString(chooseGameActionMinimal);
        JsonNode minimalTree = OBJECT_MAPPER.readTree(minimalJson);
        assertThat(minimalTree.has("subjectId")).isFalse();
        assertThat(minimalTree.has("providerId")).isFalse();
        assertPolymorphicRoundTrip(chooseGameActionMinimal, "CHOOSE_GAME_ACTION", ChooseGameAction.class, msg -> {
            assertThat(msg.actionId()).isEqualTo("unlock");
            assertThat(msg.subjectId()).isNull();
            assertThat(msg.providerId()).isNull();
        });

        ProvideGameActionArgument provideArg = ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(playerId)
                .gameActionId(entityId)
                .argumentName("target")
                .value(otherEntityId.toString())
                .build();
        assertPolymorphicRoundTrip(provideArg, "PROVIDE_GAME_ACTION_ARGUMENT", ProvideGameActionArgument.class, msg -> {
            assertThat(msg.gameActionId()).isEqualTo(entityId);
            assertThat(msg.argumentName()).isEqualTo("target");
            assertThat(msg.value()).isEqualTo(otherEntityId.toString());
        });

        DeclareBlock declareBlock = DeclareBlock.builder()
                .gameId(gameId)
                .playerId(playerId)
                .minionId(entityId)
                .build();
        assertPolymorphicRoundTrip(declareBlock, "DECLARE_BLOCK", DeclareBlock.class,
                msg -> assertThat(msg.minionId()).isEqualTo(entityId));

        CeaseBlock ceaseBlock = CeaseBlock.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertPolymorphicRoundTrip(ceaseBlock, "CEASE_BLOCK", CeaseBlock.class,
                msg -> assertThat(msg.playerId()).isEqualTo(playerId));

        DeclineBlocks declineBlocks = DeclineBlocks.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertPolymorphicRoundTrip(declineBlocks, "DECLINE_BLOCKS", DeclineBlocks.class,
                msg -> assertThat(msg.playerId()).isEqualTo(playerId));

        DeclareBlocked declareBlocked = DeclareBlocked.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertPolymorphicRoundTrip(declareBlocked, "DECLARE_BLOCKED", DeclareBlocked.class,
                msg -> assertThat(msg.playerId()).isEqualTo(playerId));

        PassActionImpulse passActionImpulse = PassActionImpulse.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertPolymorphicRoundTrip(passActionImpulse, "PASS_ACTION_IMPULSE", PassActionImpulse.class,
                msg -> assertThat(msg.playerId()).isEqualTo(playerId));

        CastVotes castVotesSource = CastVotes.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(entityId)
                .side(VoteSide.FOR)
                .amount(3)
                .build();
        assertPolymorphicRoundTrip(castVotesSource, "CAST_VOTES", CastVotes.class, msg -> {
            assertThat(msg.sourceId()).isEqualTo(entityId);
            assertThat(msg.side()).isEqualTo(VoteSide.FOR);
            assertThat(msg.amount()).isEqualTo(3);
            assertThat(msg.burnEdge()).isFalse();
        });

        CastVotes castVotesEdge = CastVotes.builder()
                .gameId(gameId)
                .playerId(playerId)
                .side(VoteSide.AGAINST)
                .burnEdge()
                .build();
        assertPolymorphicRoundTrip(castVotesEdge, "CAST_VOTES", CastVotes.class, msg -> {
            assertThat(msg.sourceId()).isNull();
            assertThat(msg.side()).isEqualTo(VoteSide.AGAINST);
            assertThat(msg.amount()).isEqualTo(1);
            assertThat(msg.burnEdge()).isTrue();
        });

        CastBallot castBallot = CastBallot.builder()
                .gameId(gameId)
                .playerId(playerId)
                .minionId(entityId)
                .side(VoteSide.FOR)
                .build();
        assertPolymorphicRoundTrip(castBallot, "CAST_BALLOT", CastBallot.class, msg -> {
            assertThat(msg.minionId()).isEqualTo(entityId);
            assertThat(msg.side()).isEqualTo(VoteSide.FOR);
        });

        PassReferendumImpulse passReferendumImpulse = PassReferendumImpulse.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertPolymorphicRoundTrip(passReferendumImpulse, "PASS_REFERENDUM_IMPULSE", PassReferendumImpulse.class,
                msg -> assertThat(msg.playerId()).isEqualTo(playerId));

        DeclareManeuver declareManeuver = DeclareManeuver.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(entityId)
                .grantId("maneuver-1")
                .targetRange(CombatRange.LONG)
                .build();
        assertPolymorphicRoundTrip(declareManeuver, "DECLARE_MANEUVER", DeclareManeuver.class, msg -> {
            assertThat(msg.sourceId()).isEqualTo(entityId);
            assertThat(msg.grantId()).isEqualTo("maneuver-1");
            assertThat(msg.targetRange()).isEqualTo(CombatRange.LONG);
        });

        ChooseStrike weaponStrike = ChooseStrike.builder()
                .gameId(gameId)
                .playerId(playerId)
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(entityId)
                .sourceCardId(otherEntityId)
                .strikeDefinitionId("saturday-night-special")
                .firstStrike(true)
                .build();
        assertPolymorphicRoundTrip(weaponStrike, "CHOOSE_STRIKE", ChooseStrike.class, msg -> {
            assertThat(msg.kind()).isEqualTo(StrikeKind.WEAPON_STRIKE);
            assertThat(msg.weaponCardId()).isEqualTo(entityId);
            assertThat(msg.sourceCardId()).isEqualTo(otherEntityId);
            assertThat(msg.strikeDefinitionId()).isEqualTo("saturday-night-special");
            assertThat(msg.firstStrike()).isTrue();
            assertThat(msg.continueActionAfterCombat()).isFalse();
        });

        ChooseStrike combatEnds = ChooseStrike.builder()
                .gameId(gameId)
                .playerId(playerId)
                .kind(StrikeKind.COMBAT_ENDS)
                .sourceCardId(otherEntityId)
                .continueActionAfterCombat(true)
                .build();
        assertPolymorphicRoundTrip(combatEnds, "CHOOSE_STRIKE", ChooseStrike.class, msg -> {
            assertThat(msg.kind()).isEqualTo(StrikeKind.COMBAT_ENDS);
            assertThat(msg.weaponCardId()).isNull();
            assertThat(msg.sourceCardId()).isEqualTo(otherEntityId);
            assertThat(msg.continueActionAfterCombat()).isTrue();
        });

        PreventDamage preventDamage = PreventDamage.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(entityId)
                .grantId("prevent-1")
                .packetId(2)
                .amount(3)
                .build();
        assertPolymorphicRoundTrip(preventDamage, "PREVENT_DAMAGE", PreventDamage.class, msg -> {
            assertThat(msg.sourceId()).isEqualTo(entityId);
            assertThat(msg.grantId()).isEqualTo("prevent-1");
            assertThat(msg.packetId()).isEqualTo(2);
            assertThat(msg.amount()).isEqualTo(3);
        });

        DeclarePress declarePress = DeclarePress.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(entityId)
                .grantId("press-1")
                .direction(PressDirection.CONTINUE)
                .build();
        assertPolymorphicRoundTrip(declarePress, "DECLARE_PRESS", DeclarePress.class, msg -> {
            assertThat(msg.sourceId()).isEqualTo(entityId);
            assertThat(msg.grantId()).isEqualTo("press-1");
            assertThat(msg.direction()).isEqualTo(PressDirection.CONTINUE);
        });

        PassCombatImpulse passCombatImpulse = PassCombatImpulse.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertPolymorphicRoundTrip(passCombatImpulse, "PASS_COMBAT_IMPULSE", PassCombatImpulse.class,
                msg -> assertThat(msg.playerId()).isEqualTo(playerId));
    }

    @Test
    void unknownGameplayPropertiesStillFailDeserialization() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        String withUnknownField = String.format(
                "{\"type\":\"PASS_ACTION_IMPULSE\",\"gameId\":\"%s\",\"playerId\":\"%s\","
                        + "\"correlationId\":\"0123456789abcdef0123456789abcdef\",\"unexpectedField\":\"boom\"}",
                gameId,
                playerId);

        assertThatThrownBy(() -> OBJECT_MAPPER.readValue(withUnknownField, InboundGameMessage.class))
                .isInstanceOf(UnrecognizedPropertyException.class)
                .hasMessageContaining("unexpectedField");
    }

    private <T extends InboundGameMessage> void assertPolymorphicRoundTrip(
            T original,
            String expectedType,
            Class<T> expectedClass,
            java.util.function.Consumer<T> assertions) throws Exception {
        String json = OBJECT_MAPPER.writeValueAsString(original);
        JsonNode tree = OBJECT_MAPPER.readTree(json);
        assertThat(tree.get("type").asText()).isEqualTo(expectedType);

        GameMessage asGameMessage = OBJECT_MAPPER.readValue(json, GameMessage.class);
        assertThat(asGameMessage).isInstanceOf(expectedClass);

        InboundGameMessage asInbound = OBJECT_MAPPER.readValue(json, InboundGameMessage.class);
        assertThat(asInbound).isInstanceOf(expectedClass);

        T typed = expectedClass.cast(asInbound);
        assertThat(typed.gameId()).isEqualTo(original.gameId());
        assertThat(typed.playerId()).isEqualTo(original.playerId());
        assertions.accept(typed);

        ObjectNode withCorrelation = ((ObjectNode) tree.deepCopy())
                .put("correlationId", "0123456789abcdef0123456789abcdef");
        String withCorrelationJson = OBJECT_MAPPER.writeValueAsString(withCorrelation);
        GameMessage correlatedGameMessage = OBJECT_MAPPER.readValue(withCorrelationJson, GameMessage.class);
        assertThat(correlatedGameMessage).isInstanceOf(expectedClass);
        InboundGameMessage correlatedInbound = OBJECT_MAPPER.readValue(withCorrelationJson, InboundGameMessage.class);
        assertThat(correlatedInbound).isInstanceOf(expectedClass);
    }
}
