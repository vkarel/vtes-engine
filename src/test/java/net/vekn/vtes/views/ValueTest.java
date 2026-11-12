package net.vekn.vtes.views;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValueTest {

    @Test
    void shouldCreateValueWithoutDescription() {
        Value<String> value = Value.of("test");

        assertThat(value.value()).isEqualTo("test");
        assertThat(value.description()).isEmpty();
        assertThat(value.descriptions()).isEmpty();
    }

    @Test
    void shouldCreateValueWithDescription() {
        Value<Integer> value = Value.of(10, "Base value");

        assertThat(value.value()).isEqualTo(10);
        assertThat(value.description()).containsExactly("Base value");
        assertThat(value.descriptions()).containsExactly("Base value");
    }

    @Test
    void shouldHandleNullOrBlankDescriptionOnCreation() {
        Value<String> val1 = Value.of("foo", null);
        Value<String> val2 = Value.of("foo", "   ");

        assertThat(val1.description()).isEmpty();
        assertThat(val2.description()).isEmpty();
    }

    @Test
    void shouldThrowIfDescriptionListIsNullInConstructor() {
        assertThatThrownBy(() -> new Value<>("foo", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("description is null");
    }

    @Test
    void shouldAlterValueAndAppendDescription() {
        Value<Integer> base = Value.of(5, "Base capacity");
        Value<Integer> step1 = base.alter(6, "+1 from Blood Doll");
        Value<Integer> step2 = step1.alter(7, "+1 from Discipline");

        assertThat(base.value()).isEqualTo(5);
        assertThat(base.description()).containsExactly("Base capacity");

        assertThat(step1.value()).isEqualTo(6);
        assertThat(step1.description()).containsExactly("Base capacity", "+1 from Blood Doll");

        assertThat(step2.value()).isEqualTo(7);
        assertThat(step2.description()).containsExactly("Base capacity", "+1 from Blood Doll", "+1 from Discipline");
    }

    @Test
    void shouldNotAppendEmptyDescriptionOnAlter() {
        Value<Integer> base = Value.of(5, "Base capacity");
        Value<Integer> step1 = base.alter(6, null);
        Value<Integer> step2 = step1.alter(7, "");

        assertThat(step2.value()).isEqualTo(7);
        assertThat(step2.description()).containsExactly("Base capacity");
    }

    @Test
    void shouldMapValueType() {
        Value<String> raw = Value.of("42", "Base string");
        Value<Integer> parsed = raw.map(Integer::parseInt);

        assertThat(parsed.value()).isEqualTo(42);
        assertThat(parsed.description()).containsExactly("Base string");
    }

    @Test
    void shouldMapNullValue() {
        Value<String> raw = Value.of(null, "Unset value");
        Value<Integer> parsed = raw.map(Integer::parseInt);

        assertThat(parsed.value()).isNull();
        assertThat(parsed.description()).containsExactly("Unset value");
    }

    @Test
    void shouldThrowWhenMapperIsNull() {
        Value<String> value = Value.of("test");
        assertThatThrownBy(() -> value.map(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("mapper is null");
    }

    @Test
    void shouldEnsureDescriptionListIsImmutable() {
        Value<String> value = Value.of("test", "Initial");
        List<String> descriptions = value.description();

        assertThatThrownBy(() -> descriptions.add("New"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}

