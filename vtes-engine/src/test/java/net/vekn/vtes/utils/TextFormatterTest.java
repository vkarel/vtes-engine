package net.vekn.vtes.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TextFormatterTest {

    private Entity createEntity(UUID id, EntityType type, Map<String, String> attributes) {
        return Entity.builder()
                .id(id)
                .type(type)
                .attributes(attributes)
                .build();
    }

    @Test
    void shouldFormatDirectEntityAttribute() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of(
                "name", "Dracula",
                "pool", "30"
        ));

        TextFormatter formatter = TextFormatter.builder().build();
        String result = formatter.format("Player ${name} has ${pool} pool.", player);

        assertThat(result).isEqualTo("Player Dracula has 30 pool.");
    }

    @Test
    void shouldPrioritizeSpecialFunctionOverEntityAttribute() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of(
                "name", "dracula",
                "pool", "30"
        ));

        TextFormatter formatter = TextFormatter.builder()
                .special(EntityType.PLAYER, "name", e -> e.get("name").toUpperCase())
                .build();

        String result = formatter.format("Player: ${name}", player);
        assertThat(result).isEqualTo("Player: DRACULA");
    }

    @Test
    void shouldFallbackToEntityAttributeWhenSpecialFunctionReturnsEmptyOrNull() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of(
                "name", "Dracula"
        ));

        TextFormatter formatter = TextFormatter.builder()
                .special(EntityType.PLAYER, "name", e -> null)
                .build();

        String result = formatter.format("Player: ${name}", player);
        assertThat(result).isEqualTo("Player: Dracula");
    }

    @Test
    void shouldFallbackToConfiguredFallbackWhenBothSpecialFunctionAndAttributeAreMissing() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of());

        TextFormatter formatter = TextFormatter.builder()
                .fallback("UNKNOWN")
                .build();

        String result = formatter.format("Player: ${name}", player);
        assertThat(result).isEqualTo("Player: UNKNOWN");
    }

    @Test
    void shouldSupportEntityTypeSpecificFormattingFunctions() {
        UUID pId = UUID.randomUUID();
        UUID mId = UUID.randomUUID();

        Entity player = createEntity(pId, EntityType.PLAYER, Map.of("title", "Prince"));
        Entity minion = createEntity(mId, EntityType.MINION, Map.of("title", "Primogen"));

        TextFormatter formatter = TextFormatter.builder()
                .special(EntityType.PLAYER, "title", e -> "Player Title: " + e.get("title"))
                .special(EntityType.MINION, "title", e -> "Minion Title: " + e.get("title"))
                .build();

        assertThat(formatter.format("${title}", player)).isEqualTo("Player Title: Prince");
        assertThat(formatter.format("${title}", minion)).isEqualTo("Minion Title: Primogen");
    }

    @Test
    void shouldSupportGlobalSpecialFormattingFunctions() {
        UUID pId = UUID.randomUUID();
        Entity player = createEntity(pId, EntityType.PLAYER, Map.of("name", "Alice"));

        TextFormatter formatter = TextFormatter.builder()
                .special("idDisplay", e -> "[" + e.id().toString().substring(0, 4) + "]")
                .build();

        String result = formatter.format("${name} ${idDisplay}", player);
        assertThat(result).startsWith("Alice [");
    }

    @Test
    void shouldResolveDotNotationLinksRecursively() {
        UUID playerId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of(
                "name", "Alice",
                "pool", "25"
        ));
        Entity action = createEntity(actionId, EntityType.GAME_ACTION, Map.of(
                "actingPlayer", playerId.toString(),
                "actionType", "BLEED"
        ));

        Map<UUID, Entity> registry = Map.of(playerId, player, actionId, action);

        TextFormatter formatter = TextFormatter.builder()
                .linkResolver(registry)
                .special(EntityType.PLAYER, "name", e -> "Methuselah " + e.get("name"))
                .build();

        String result = formatter.format("${actingPlayer.name} initiates ${actionType} with ${actingPlayer.pool} pool.", action);
        assertThat(result).isEqualTo("Methuselah Alice initiates BLEED with 25 pool.");
    }

    @Test
    void shouldResolveMultiLevelDotNotation() {
        UUID pId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        Entity player = createEntity(pId, EntityType.PLAYER, Map.of("name", "Bob"));
        Entity minion = createEntity(minionId, EntityType.MINION, Map.of(
                "name", "Stanislava",
                "controller", pId.toString()
        ));
        Entity action = createEntity(actionId, EntityType.ACTION, Map.of(
                "actor", minionId.toString()
        ));

        Map<UUID, Entity> registry = Map.of(pId, player, minionId, minion, actionId, action);

        TextFormatter formatter = TextFormatter.builder()
                .linkResolver(registry)
                .build();

        String result = formatter.format("${actor.name} controlled by ${actor.controller.name}", action);
        assertThat(result).isEqualTo("Stanislava controlled by Bob");
    }

    @Test
    void shouldHandleFailedLinkResolutionInDotNotation() {
        UUID actionId = UUID.randomUUID();
        Entity action = createEntity(actionId, EntityType.GAME_ACTION, Map.of(
                "actingPlayer", UUID.randomUUID().toString()
        ));

        TextFormatter formatter = TextFormatter.builder()
                .linkResolver(new HashMap<>())
                .fallback("[MISSING]")
                .build();

        String result = formatter.format("Action by ${actingPlayer.name}", action);
        assertThat(result).isEqualTo("Action by [MISSING]");
    }

    @Test
    void shouldSupportFormatByEntityId() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of("name", "Camilla"));

        TextFormatter formatter = TextFormatter.builder()
                .linkResolver(Map.of(playerId, player))
                .build();

        assertThat(formatter.format("Hello ${name}", playerId)).isEqualTo("Hello Camilla");
        assertThat(formatter.format("Hello ${name}", UUID.randomUUID())).isEqualTo("Hello ");
    }

    @Test
    void shouldPreserveEscapedPlaceholders() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of("name", "Dracula"));

        TextFormatter formatter = TextFormatter.builder().build();
        String result = formatter.format("Literal \\${name} is ${name}.", player);

        assertThat(result).isEqualTo("Literal ${name} is Dracula.");
    }

    @Test
    void shouldSupportDynamicFallbackFunction() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of());

        TextFormatter formatter = TextFormatter.builder()
                .fallback(varName -> "?" + varName + "?")
                .build();

        String result = formatter.format("Missing: ${player.clan}", player);
        assertThat(result).isEqualTo("Missing: ?player.clan?");
    }

    @Test
    void shouldInspectSpecialFunctionsAndResolveLinks() {
        UUID playerId = UUID.randomUUID();
        Entity player = createEntity(playerId, EntityType.PLAYER, Map.of("name", "Dracula"));

        TextFormatter formatter = TextFormatter.builder()
                .special(EntityType.PLAYER, "custom", e -> "custom")
                .special("global", e -> "global")
                .linkResolver(Map.of(playerId, player))
                .fallback("DEFAULT")
                .build();

        assertThat(formatter.hasSpecial(EntityType.PLAYER, "custom")).isTrue();
        assertThat(formatter.hasSpecial(EntityType.MINION, "custom")).isFalse();
        assertThat(formatter.hasSpecial("global")).isTrue();
        assertThat(formatter.hasSpecial("unknown")).isFalse();
        assertThat(formatter.fallback()).isEqualTo("DEFAULT");
        assertThat(formatter.resolveLink(playerId)).isSameAs(player);
        assertThat(formatter.resolve(playerId)).isSameAs(player);
        assertThat(formatter.resolveLink(null)).isNull();
    }

    @Test
    void shouldValidateBuilderArguments() {
        TextFormatter.Builder builder = TextFormatter.builder();

        assertThatThrownBy(() -> builder.special(null, "var", e -> "val"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("EntityType is null");

        assertThatThrownBy(() -> builder.special(EntityType.PLAYER, null, e -> "val"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Variable is null");

        assertThatThrownBy(() -> builder.special(EntityType.PLAYER, "var", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Function is null");

        assertThatThrownBy(() -> builder.special(null, e -> "val"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Variable is null");

        assertThatThrownBy(() -> builder.special("var", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Function is null");

        assertThatThrownBy(() -> builder.linkResolver((java.util.function.Function<UUID, Entity>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Link resolver is null");

        assertThatThrownBy(() -> builder.linkResolver((Map<UUID, Entity>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Entities map is null");

        assertThatThrownBy(() -> builder.linkResolver((net.vekn.vtes.Game) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Game is null");

        assertThatThrownBy(() -> builder.fallback((String) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Fallback value is null");

        assertThatThrownBy(() -> builder.fallback((java.util.function.Function<String, String>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Fallback function is null");
    }
}
