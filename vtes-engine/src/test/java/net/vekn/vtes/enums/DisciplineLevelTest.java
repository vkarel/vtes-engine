package net.vekn.vtes.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class DisciplineLevelTest {

    @ParameterizedTest(name = "{0}.addLevel() should return {1}")
    @CsvSource({
            "NONE, INFERIOR",
            "INFERIOR, SUPERIOR",
            "SUPERIOR, SUPERIOR"
    })
    void shouldAddLevelCorrectly(DisciplineLevel initial, DisciplineLevel expected) {
        assertThat(initial.addLevel()).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}.removeLevel() should return {1}")
    @CsvSource({
            "SUPERIOR, INFERIOR",
            "INFERIOR, NONE",
            "NONE, NONE"
    })
    void shouldRemoveLevelCorrectly(DisciplineLevel initial, DisciplineLevel expected) {
        assertThat(initial.removeLevel()).isEqualTo(expected);
    }

    @Test
    @DisplayName("Chained addLevel calls should transition NONE -> INFERIOR -> SUPERIOR and cap at SUPERIOR")
    void shouldChainAddLevel() {
        DisciplineLevel level = DisciplineLevel.NONE;

        level = level.addLevel();
        assertThat(level).isEqualTo(DisciplineLevel.INFERIOR);

        level = level.addLevel();
        assertThat(level).isEqualTo(DisciplineLevel.SUPERIOR);

        level = level.addLevel();
        assertThat(level).isEqualTo(DisciplineLevel.SUPERIOR);
    }

    @Test
    @DisplayName("Chained removeLevel calls should transition SUPERIOR -> INFERIOR -> NONE and cap at NONE")
    void shouldChainRemoveLevel() {
        DisciplineLevel level = DisciplineLevel.SUPERIOR;

        level = level.removeLevel();
        assertThat(level).isEqualTo(DisciplineLevel.INFERIOR);

        level = level.removeLevel();
        assertThat(level).isEqualTo(DisciplineLevel.NONE);

        level = level.removeLevel();
        assertThat(level).isEqualTo(DisciplineLevel.NONE);
    }
}
