package net.vekn.vtes.cards;

import java.lang.reflect.Method;
import java.util.Map;

import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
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

    @Test
    void shouldStoreAttributeEffects() {
        AttributeEffect custom = current -> current.alter("custom", "desc");
        Card card = CardBuilder.create("1006")
                .name(".44 Magnum")
                .attributeEffect(custom)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .attributeEffect(Attributes.SECT, Sect.ANARCH)
                .build();

        assertThat(card.attributeEffects()).hasSize(3);
        assertThat(card.attributeEffects().get(0)).isSameAs(custom);

        // Numeric effect auto-description
        AttributeEffect numEffect = card.attributeEffects().get(1);
        assertThat(numEffect.attribute()).isEqualTo(Attributes.BLEED_AMOUNT);
        assertThat(numEffect.alter(null).description()).containsExactly("+1 bleedAmount from .44 Magnum");

        // Enum effect auto-description
        AttributeEffect enumEffect = card.attributeEffects().get(2);
        assertThat(enumEffect.attribute()).isEqualTo(Attributes.SECT);
        assertThat(enumEffect.alter(null).description()).containsExactly("sect set to ANARCH by .44 Magnum");
    }

    @Test
    void shouldDetermineUniquenessDefaultsAndOverrides() {
        // Crypt card is unique by default
        Card vampire = CardBuilder.create("200001")
                .name("Aabbt Kindred")
                .type("Vampire")
                .build();
        assertThat(vampire.isCrypt()).isTrue();
        assertThat(vampire.isUnique()).isTrue();

        // Crypt card explicitly non-unique
        Card nonUniqueVampire = CardBuilder.create("200001")
                .name("Aabbt Kindred")
                .type("Vampire")
                .nonUnique()
                .build();
        assertThat(nonUniqueVampire.isCrypt()).isTrue();
        assertThat(nonUniqueVampire.isUnique()).isFalse();

        // Library card is non-unique by default
        Card weapon = CardBuilder.create("100001")
                .name(".44 Magnum")
                .type("Equipment")
                .build();
        assertThat(weapon.isCrypt()).isFalse();
        assertThat(weapon.isUnique()).isFalse();

        // Library card explicitly unique
        Card uniqueWeapon = CardBuilder.create("100243")
                .name("Bowl of Convergence")
                .type("Equipment")
                .unique()
                .build();
        assertThat(uniqueWeapon.isCrypt()).isFalse();
        assertThat(uniqueWeapon.isUnique()).isTrue();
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
