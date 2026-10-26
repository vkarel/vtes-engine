package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;

import net.vekn.vtes.cards.DisciplineHelper.DisciplineEntry;
import net.vekn.vtes.enums.DisciplineLevel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DisciplineHelperTest {

    @Test
    void shouldParseSpaceSeparatedDisciplines() {
        List<DisciplineEntry> entries = DisciplineHelper.parse("dom PRE for");

        assertThat(entries).containsExactly(
                new DisciplineEntry(Disciplines.DOMINATE, DisciplineLevel.INFERIOR),
                new DisciplineEntry(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR),
                new DisciplineEntry(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR)
        );
    }

    @Test
    void shouldParseContiguousDisciplines() {
        List<DisciplineEntry> entries = DisciplineHelper.parse("domPREfor");

        assertThat(entries).containsExactly(
                new DisciplineEntry(Disciplines.DOMINATE, DisciplineLevel.INFERIOR),
                new DisciplineEntry(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR),
                new DisciplineEntry(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR)
        );
    }

    @Test
    void shouldParseToMap() {
        Map<String, DisciplineLevel> map = DisciplineHelper.parseToMap("CEL pot OBF");

        assertThat(map).containsExactly(
                Map.entry(Disciplines.CELERITY, DisciplineLevel.SUPERIOR),
                Map.entry(Disciplines.POTENCE, DisciplineLevel.INFERIOR),
                Map.entry(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR)
        );
    }

    @Test
    void shouldParseEmptyOrNullInput() {
        assertThat(DisciplineHelper.parse(null)).isEmpty();
        assertThat(DisciplineHelper.parse("")).isEmpty();
        assertThat(DisciplineHelper.parse("   ")).isEmpty();
    }

    @Test
    void shouldThrowOnInvalidAbbreviationLength() {
        assertThatThrownBy(() -> DisciplineHelper.parse("do PRE"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must be 3 letters");
    }

    @Test
    void shouldThrowOnUnknownDiscipline() {
        assertThatThrownBy(() -> DisciplineHelper.parse("xyz"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown discipline abbreviation: 'xyz'");
    }

    @Test
    void shouldCreateDisciplineStringFromListOfPairs() {
        List<DisciplineEntry> pairs = List.of(
                new DisciplineEntry(Disciplines.DOMINATE, DisciplineLevel.INFERIOR),
                new DisciplineEntry(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR),
                new DisciplineEntry(Disciplines.ANIMALISM, DisciplineLevel.NONE),
                new DisciplineEntry(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR)
        );

        String result = DisciplineHelper.toDisciplineString(pairs);

        assertThat(result).isEqualTo("dom PRE for");
    }

    @Test
    void shouldCreateDisciplineStringOmittingLevelNone() {
        List<DisciplineEntry> pairs = List.of(
                new DisciplineEntry(Disciplines.CELERITY, DisciplineLevel.NONE),
                new DisciplineEntry(Disciplines.POTENCE, DisciplineLevel.NONE)
        );

        assertThat(DisciplineHelper.toDisciplineString(pairs)).isEmpty();
    }

    @Test
    void shouldCreateDisciplineStringFromMap() {
        Map<String, DisciplineLevel> map = Map.of(
                Disciplines.AUSPEX, DisciplineLevel.SUPERIOR,
                Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR
        );

        String result = DisciplineHelper.toDisciplineString(map);

        assertThat(result).contains("AUS").contains("obf");
    }

    @Test
    void shouldSupportBloodSorceryAndThaumaturgy() {
        List<DisciplineEntry> parsed = DisciplineHelper.parse("tha");
        assertThat(parsed).containsExactly(new DisciplineEntry(Disciplines.BLOOD_SORCERY, DisciplineLevel.INFERIOR));

        String formatted = DisciplineHelper.toDisciplineString(List.of(
                new DisciplineEntry(Disciplines.BLOOD_SORCERY, DisciplineLevel.SUPERIOR)
        ));
        assertThat(formatted).isEqualTo("THA");
    }

    @Test
    void shouldSupportVirtuesAndTraits() {
        List<DisciplineEntry> parsed = DisciplineHelper.parse("fli STR viz DEF");
        assertThat(parsed).containsExactly(
                new DisciplineEntry(Disciplines.FLIGHT, DisciplineLevel.INFERIOR),
                new DisciplineEntry(Disciplines.STRIGA, DisciplineLevel.SUPERIOR),
                new DisciplineEntry(Disciplines.VISION, DisciplineLevel.INFERIOR),
                new DisciplineEntry(Disciplines.DEFENSE, DisciplineLevel.SUPERIOR)
        );

        String formatted = DisciplineHelper.toDisciplineString(parsed);
        assertThat(formatted).isEqualTo("fli STR viz DEF");
    }
}
