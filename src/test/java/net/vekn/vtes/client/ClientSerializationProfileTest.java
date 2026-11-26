package net.vekn.vtes.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Value;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientSerializationProfileTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldProvideStandardProfileDefaultsWithAttachedToAndMinimalZones() {
        ClientSerializationProfile standard = ClientSerializationProfile.standard();

        assertThat(standard.gameAttributes()).containsExactly(
                Attributes.ROUND,
                Attributes.ACTIVE_PLAYER,
                Attributes.PHASE,
                Attributes.GAME_WINDOW,
                Attributes.PRIORITY_PLAYER,
                Attributes.CURRENT_COMBAT);
        assertThat(standard.playerAttributes()).containsExactly(
                Attributes.PLAYER_NAME,
                Attributes.POOL,
                Attributes.PREDATOR,
                Attributes.PREY,
                Attributes.VICTORY_POINTS,
                Attributes.TRANSFERS,
                Attributes.MASTER_ACTIONS,
                Attributes.OUSTED);
        assertThat(standard.playerEvaluatedAttributes()).containsEntry(Attributes.HAND_SIZE, "0");
        assertThat(standard.inPlayAttributes()).containsKey(Attributes.ATTACHED_TO);
        assertThat(standard.inPlayAttributes().get(Attributes.ATTACHED_TO)).isNull();
        assertThat(standard.minionEvaluatedDefaults())
                .containsEntry(Attributes.BLOOD, "0")
                .containsEntry(Attributes.LOCKED, "false")
                .containsEntry(Attributes.BLEED_AMOUNT, "1")
                .containsEntry(Attributes.STEALTH, "0")
                .containsEntry(Attributes.INTERCEPT, "0");
        assertThat(standard.uncontrolledSelfAttributes()).containsExactly(
                Attributes.INDEX, Attributes.BLOOD, Attributes.CAPACITY);
        assertThat(standard.uncontrolledOtherAttributes()).containsExactly(
                Attributes.INDEX, Attributes.BLOOD);
        assertThat(standard.handAttributes()).isEmpty();
        assertThat(standard.ashHeapAttributes()).isEmpty();
        assertThat(standard.removedAttributes()).isEmpty();
    }

    @Test
    void shouldSupportBuilderAndToBuilderCustomizationAndImmutability() {
        Map<String, String> nullableInPlay = new LinkedHashMap<>();
        nullableInPlay.put(Attributes.ATTACHED_TO, null);
        nullableInPlay.put(Attributes.BLEED_AMOUNT, "1");

        ClientSerializationProfile custom = ClientSerializationProfile.standard().toBuilder()
                .gameAttributes(List.of(Attributes.PHASE))
                .gameAttribute("customGameAttr")
                .playerAttributes(List.of(Attributes.PLAYER_NAME))
                .playerAttribute(Attributes.POOL)
                .playerEvaluatedAttributes(Map.of(Attributes.HAND_SIZE, "7"))
                .playerEvaluatedAttribute("customEvalNoDefault")
                .playerEvaluatedAttribute(Attributes.TRANSFERS, "4")
                .inPlayAttributes(nullableInPlay)
                .inPlayAttribute(Attributes.LOCKED)
                .inPlayAttribute(Attributes.STEALTH, "0")
                .minionEvaluatedDefaults(Map.of(Attributes.BLEED_AMOUNT, "2"))
                .minionEvaluatedDefault(Attributes.INTERCEPT, "1")
                .uncontrolledSelfAttributes(List.of(Attributes.BLOOD))
                .uncontrolledSelfAttribute(Attributes.CAPACITY)
                .uncontrolledOtherAttributes(List.of(Attributes.INDEX))
                .uncontrolledOtherAttribute(Attributes.BLOOD)
                .handAttributes(List.of(Attributes.INDEX))
                .handAttribute("customHand")
                .ashHeapAttributes(List.of(Attributes.OWNER))
                .ashHeapAttribute("customAsh")
                .removedAttributes(List.of(Attributes.OWNER))
                .removedAttribute("customRemoved")
                .build();

        assertThat(custom.gameAttributes()).containsExactly(Attributes.PHASE, "customGameAttr");
        assertThat(custom.playerAttributes()).containsExactly(Attributes.PLAYER_NAME, Attributes.POOL);
        assertThat(custom.playerEvaluatedAttributes())
                .containsEntry(Attributes.HAND_SIZE, "7")
                .containsEntry("customEvalNoDefault", null)
                .containsEntry(Attributes.TRANSFERS, "4");
        assertThat(custom.inPlayAttributes())
                .containsEntry(Attributes.ATTACHED_TO, null)
                .containsEntry(Attributes.BLEED_AMOUNT, "1")
                .containsEntry(Attributes.LOCKED, null)
                .containsEntry(Attributes.STEALTH, "0");
        assertThat(custom.minionEvaluatedDefaults())
                .containsEntry(Attributes.BLEED_AMOUNT, "2")
                .containsEntry(Attributes.INTERCEPT, "1");
        assertThat(custom.uncontrolledSelfAttributes()).containsExactly(Attributes.BLOOD, Attributes.CAPACITY);
        assertThat(custom.uncontrolledOtherAttributes()).containsExactly(Attributes.INDEX, Attributes.BLOOD);
        assertThat(custom.handAttributes()).containsExactly(Attributes.INDEX, "customHand");
        assertThat(custom.ashHeapAttributes()).containsExactly(Attributes.OWNER, "customAsh");
        assertThat(custom.removedAttributes()).containsExactly(Attributes.OWNER, "customRemoved");

        assertThatThrownBy(() -> custom.gameAttributes().add("x"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> custom.inPlayAttributes().put("x", "y"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ClientSerializationProfile.builder().gameAttribute(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldConstructImmutableClientDtosAndOmitNullFieldsInJson() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();

        Value<String> viewValue = Value.of("8", "Entity attribute").alter("9", "+1 hand size");
        ClientValue clientValue = ClientValue.from(viewValue);
        assertThat(clientValue.value()).isEqualTo("9");
        assertThat(clientValue.explanations()).containsExactly("Entity attribute", "+1 hand size");

        List<String> mutableList = new ArrayList<>();
        mutableList.add("Base");
        ClientValue copiedValue = new ClientValue("1", mutableList);
        mutableList.add("Mutated");
        assertThat(copiedValue.explanations()).containsExactly("Base");
        assertThat(new ClientValue("0", null).explanations()).isEmpty();

        ClientChooseAction action = new ClientChooseAction("standard_bleed", minionId, null);
        JsonNode actionJson = MAPPER.readTree(MAPPER.writeValueAsString(action));
        assertThat(actionJson.has("actionId")).isTrue();
        assertThat(actionJson.has("subjectId")).isTrue();
        assertThat(actionJson.has("providerId")).isFalse();

        Map<String, String> gameAttrs = new HashMap<>();
        gameAttrs.put(Attributes.PHASE, "MINION");
        ClientGame clientGame = new ClientGame(gameId, gameAttrs);
        gameAttrs.put(Attributes.PHASE, "DISCARD");
        assertThat(clientGame.attributes()).containsExactlyEntriesOf(Map.of(Attributes.PHASE, "MINION"));
        assertThat(new ClientGame(gameId, null).attributes()).isEmpty();

        ClientPlayer otherPlayer = new ClientPlayer(
                playerId,
                Map.of(Attributes.PLAYER_NAME, "Bob"),
                Map.of(Attributes.HAND_SIZE, clientValue),
                8,
                55,
                7,
                null);
        JsonNode otherJson = MAPPER.readTree(MAPPER.writeValueAsString(otherPlayer));
        assertThat(otherJson.has("possibleGameActions")).isFalse();
        assertThat(otherJson.get("cryptCount").asInt()).isEqualTo(8);

        ClientEntity handEntity = new ClientEntity(
                UUID.randomUUID(),
                EntityType.CARD,
                Region.HAND,
                playerId,
                "100845",
                null,
                null,
                null);
        JsonNode handJson = MAPPER.readTree(MAPPER.writeValueAsString(handEntity));
        assertThat(handJson.has("attributes")).isFalse();
        assertThat(handJson.has("evaluatedAttributes")).isFalse();
        assertThat(handJson.has("usableGameActions")).isFalse();

        ClientGameUpdate update = new ClientGameUpdate(
                ClientSerializationMode.ALL,
                clientGame,
                List.of(otherPlayer),
                List.of(handEntity),
                List.of());
        JsonNode updateJson = MAPPER.readTree(MAPPER.writeValueAsString(update));
        assertThat(updateJson.get("mode").asText()).isEqualTo("ALL");
        assertThat(updateJson.has("removedEntityIds")).isFalse();

        assertThatThrownBy(() -> ClientValue.from(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientChooseAction(null, minionId, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientGame(null, Map.of())).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientPlayer(null, null, null, 0, 0, 0, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientEntity(null, EntityType.CARD, Region.HAND, playerId, null, null, null, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientGameUpdate(null, clientGame, null, null, null))
                .isInstanceOf(NullPointerException.class);
    }
}
