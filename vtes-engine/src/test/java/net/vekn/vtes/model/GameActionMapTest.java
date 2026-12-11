package net.vekn.vtes.model;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionMapTest {

    @Test
    void shouldAddQueryAndRemoveActionsByProviderAndActionId() {
        GameActionMap map = GameActionMap.create();
        assertThat(map.isEmpty()).isTrue();
        assertThat(map.size()).isZero();
        assertThat(map.values()).isEmpty();

        UUID provider1 = UUID.randomUUID();
        UUID provider2 = UUID.randomUUID();
        GameActionDefinition bleed = GameActionDefinitionBuilder.create("bleed").build();
        GameActionDefinition equipAction = GameActionDefinitionBuilder.create("equip_strike").build();
        GameActionDefinition otherAction = GameActionDefinitionBuilder.create("master_ability").build();

        map.add(provider1, bleed);
        map.add(provider1, equipAction);
        map.add(provider2, equipAction);
        map.add(provider2, otherAction);

        // Adding duplicate (providerId, actionId) is a no-op
        map.add(provider1, GameActionDefinitionBuilder.create("bleed").name("Duplicate").build());
        assertThat(map.size()).isEqualTo(4);
        assertThat(map.isEmpty()).isFalse();
        assertThat(map.contains(provider1, "bleed")).isTrue();
        assertThat(map.contains(provider1, "master_ability")).isFalse();
        assertThat(map.contains("equip_strike")).isTrue();
        assertThat(map.contains("unknown")).isFalse();

        assertThat(map.byProvider(provider1)).containsExactly(bleed, equipAction);
        assertThat(map.byProvider(provider2)).containsExactly(equipAction, otherAction);
        assertThat(map.values()).containsExactly(bleed, equipAction, equipAction, otherAction);
        assertThat(map.entries()).containsExactly(
                new GameActionMap.GameActionEntry(provider1, bleed),
                new GameActionMap.GameActionEntry(provider1, equipAction),
                new GameActionMap.GameActionEntry(provider2, equipAction),
                new GameActionMap.GameActionEntry(provider2, otherAction));

        // Removing specific key only removes for that provider
        map.remove(provider1, "equip_strike");
        assertThat(map.contains(provider1, "equip_strike")).isFalse();
        assertThat(map.contains(provider2, "equip_strike")).isTrue();
        assertThat(map.byProvider(provider1)).containsExactly(bleed);

        // Removing external providers leaves provider1 intact
        map.removeExternalProviders(provider1);
        assertThat(map.size()).isEqualTo(1);
        assertThat(map.contains(provider1, "bleed")).isTrue();
        assertThat(map.contains(provider2, "equip_strike")).isFalse();

        // Removing by provider
        map.add(provider2, otherAction);
        map.removeByProvider(provider1);
        assertThat(map.byProvider(provider1)).isEmpty();
        assertThat(map.byProvider(provider2)).containsExactly(otherAction);

        // Clear removes everything
        map.clear();
        assertThat(map.isEmpty()).isTrue();
        assertThat(map.values()).isEmpty();
    }

    @Test
    void shouldHandleNullArgumentsSafely() {
        GameActionMap map = GameActionMap.create();
        UUID provider = UUID.randomUUID();
        GameActionDefinition bleed = GameActionDefinitionBuilder.create("bleed").build();

        assertThatThrownBy(() -> map.add(null, bleed)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.add(provider, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new GameActionMap.GameActionEntry(null, bleed))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new GameActionMap.GameActionEntry(provider, null))
                .isInstanceOf(NullPointerException.class);

        map.add(provider, bleed);
        map.remove(null, "bleed");
        map.remove(provider, null);
        map.removeByProvider(null);
        assertThat(map.byProvider(null)).isEmpty();
        assertThat(map.contains(null, "bleed")).isFalse();
        assertThat(map.contains(provider, null)).isFalse();
        assertThat(map.contains(null)).isFalse();
        assertThat(map.size()).isEqualTo(1);

        map.removeExternalProviders(null);
        assertThat(map.isEmpty()).isTrue();
    }
}
