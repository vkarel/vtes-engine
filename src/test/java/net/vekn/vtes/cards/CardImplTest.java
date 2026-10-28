package net.vekn.vtes.cards;

import java.lang.reflect.Method;
import java.util.Map;

import net.vekn.vtes.enums.DisciplineLevel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CardImplTest {

    @Test
    void shouldGatherAndFormatDisciplinesFromString() throws Exception {
        Card card = CardBuilder.create("1001")
                .name("Test Vampire")
                .withDisciplines("dom PRE for")
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted.split(" ")).containsExactlyInAnyOrder("dom", "PRE", "for");

        Map<String, DisciplineLevel> map = invokeDisciplinesMethod(card, "gatherDisciplines");
        assertThat(map).containsOnly(
                Map.entry(Disciplines.DOMINATE, DisciplineLevel.INFERIOR),
                Map.entry(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR),
                Map.entry(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR)
        );
    }

    @Test
    void shouldGatherAndFormatDisciplinesFromIndividualCalls() throws Exception {
        Card card = CardBuilder.create("1002")
                .name("Theo Bell")
                .withDiscipline(Disciplines.CELERITY, DisciplineLevel.SUPERIOR)
                .withDiscipline(Disciplines.DOMINATE, DisciplineLevel.INFERIOR)
                .withDiscipline(Disciplines.POTENCE, DisciplineLevel.SUPERIOR)
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted.split(" ")).containsExactlyInAnyOrder("CEL", "dom", "POT");
    }

    @Test
    void shouldOmitNoneLevelDisciplinesFromString() throws Exception {
        Card card = CardBuilder.create("1003")
                .name("Vampire With None")
                .withDiscipline(Disciplines.CELERITY, DisciplineLevel.NONE)
                .withDiscipline(Disciplines.POTENCE, DisciplineLevel.INFERIOR)
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted).isEqualTo("pot");
    }

    @Test
    void shouldReturnEmptyStringWhenNoDisciplinesPresent() throws Exception {
        Card card = CardBuilder.create("1004")
                .name("Mortal")
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted).isEmpty();

        Map<String, DisciplineLevel> map = invokeDisciplinesMethod(card, "gatherDisciplines");
        assertThat(map).isEmpty();
    }

    @Test
    void shouldSupportVirtuesAndBloodSorcery() throws Exception {
        Card card = CardBuilder.create("1005")
                .name("Special Card")
                .withDisciplines("fli STR viz DEF")
                .build();

        String formatted = invokeStringMethod(card, "disciplineString");
        assertThat(formatted.split(" ")).containsExactlyInAnyOrder("fli", "STR", "viz", "DEF");
    }

    @SuppressWarnings("unchecked")
    private Map<String, DisciplineLevel> invokeDisciplinesMethod(Card card, String methodName) throws Exception {
        Method method = CardImpl.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (Map<String, DisciplineLevel>) method.invoke(card);
    }

    private String invokeStringMethod(Card card, String methodName) throws Exception {
        Method method = CardImpl.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (String) method.invoke(card);
    }
}
