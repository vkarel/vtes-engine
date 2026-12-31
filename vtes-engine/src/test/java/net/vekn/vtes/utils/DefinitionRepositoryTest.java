package net.vekn.vtes.utils;

import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.triggers.TriggerDefinitionsRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefinitionRepositoryTest {

    @Test
    void shouldHandleLookupNullIdsAndAllValuesUniformlyAcrossRepositories() {
        GameActionDefinition gaDef = GameActionDefinitionBuilder.create("ga-1").name("GA 1").build();
        GameActionDefinitionsRepository gaRepo = new GameActionDefinitionsRepository(List.of(gaDef));
        assertThat(gaRepo.byId("ga-1")).isSameAs(gaDef);
        assertThat(gaRepo.findById("ga-1")).contains(gaDef);
        assertThat(gaRepo.findById(null)).isEmpty();
        assertThat(gaRepo.all()).containsExactly(gaDef);
        assertThatThrownBy(() -> gaRepo.byId(null))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("GameActionDefinition 'null' not defined");
        assertThatThrownBy(() -> gaRepo.byId("missing"))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("GameActionDefinition 'missing' not defined");

        ActionDefinitionsRepository actionRepo = new ActionDefinitionsRepository(Map.of());
        assertThatThrownBy(() -> actionRepo.byId(null))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("ActionDefinition 'null' not defined");

        ActionEffectDefinitionsRepository effectRepo = new ActionEffectDefinitionsRepository(Map.of());
        assertThatThrownBy(() -> effectRepo.byId(null))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("ActionEffectDefinition 'null' not defined");

        ReferendumDefinitionsRepository refRepo = new ReferendumDefinitionsRepository(Map.of());
        assertThatThrownBy(() -> refRepo.byId(null))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("ReferendumDefinition 'null' not defined");

        CombatEffectDefinitionsRepository combatRepo = CombatEffectDefinitionsRepository.empty();
        assertThat(combatRepo.all()).isEmpty();
        assertThatThrownBy(() -> combatRepo.byId(null))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("CombatEffectDefinition 'null' not defined");

        TriggerDefinitionsRepository triggerRepo = TriggerDefinitionsRepository.empty();
        assertThat(triggerRepo.all()).isEmpty();
        assertThatThrownBy(() -> triggerRepo.byId(null))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("TriggerDefinition 'null' not defined");
    }

    @Test
    void shouldRejectNullCollectionOrNullElement() {
        assertThatThrownBy(() -> new GameActionDefinitionsRepository((List<GameActionDefinition>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Definitions is null");
        assertThatThrownBy(() -> new CombatEffectDefinitionsRepository(java.util.Collections.singletonList(null)))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("CombatEffectDefinition is null");
    }
}
