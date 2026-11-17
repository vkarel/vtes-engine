package net.vekn.vtes.utils;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.exceptions.ValueFormatException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversionsTest {

    @Test
    void shouldConvertValidInteger() {
        assertThat(Conversions.toInteger("42")).isEqualTo(42);
        assertThat(Conversions.toInteger("-5")).isEqualTo(-5);
        assertThat(Conversions.optionalInteger("42")).contains(42);
        assertThat(Conversions.optionalInteger("-5")).contains(-5);
    }

    @Test
    void shouldHandleInvalidInteger() {
        assertThatThrownBy(() -> Conversions.toInteger("abc"))
                .isInstanceOf(ValueFormatException.class)
                .hasMessageContaining("abc");
        assertThatThrownBy(() -> Conversions.toInteger(null))
                .isInstanceOf(ValueFormatException.class);

        assertThat(Conversions.optionalInteger("abc")).isEmpty();
        assertThat(Conversions.optionalInteger(null)).isEmpty();
    }

    @Test
    void shouldConvertValidId() {
        UUID id = UUID.randomUUID();
        assertThat(Conversions.toId(id.toString())).isEqualTo(id);
        assertThat(Conversions.optionalId(id.toString())).contains(id);
    }

    @Test
    void shouldHandleInvalidId() {
        assertThatThrownBy(() -> Conversions.toId("invalid-uuid"))
                .isInstanceOf(ValueFormatException.class)
                .hasMessageContaining("invalid-uuid");
        assertThatThrownBy(() -> Conversions.toId(null))
                .isInstanceOf(ValueFormatException.class);

        assertThat(Conversions.optionalId("invalid-uuid")).isEmpty();
        assertThat(Conversions.optionalId(null)).isEmpty();
    }

    @Test
    void shouldConvertValidEnum() {
        assertThat(Conversions.toEnum("INFLUENCE", Phase.class)).isEqualTo(Phase.INFLUENCE);
        assertThat(Conversions.optionalEnum("INFLUENCE", Phase.class)).contains(Phase.INFLUENCE);
    }

    @Test
    void shouldHandleInvalidEnum() {
        assertThatThrownBy(() -> Conversions.toEnum("UNKNOWN_PHASE", Phase.class))
                .isInstanceOf(ValueFormatException.class)
                .hasMessageContaining("UNKNOWN_PHASE");
        assertThatThrownBy(() -> Conversions.toEnum(null, Phase.class))
                .isInstanceOf(ValueFormatException.class);

        assertThat(Conversions.optionalEnum("UNKNOWN_PHASE", Phase.class)).isEmpty();
        assertThat(Conversions.optionalEnum(null, Phase.class)).isEmpty();
        assertThat(Conversions.<Phase>optionalEnum("INFLUENCE", null)).isEmpty();
    }

    @Test
    void shouldConvertBoolean() {
        assertThat(Conversions.toBoolean("true")).isTrue();
        assertThat(Conversions.toBoolean("TRUE")).isTrue();
        assertThat(Conversions.toBoolean("false")).isFalse();
        assertThat(Conversions.toBoolean("anything")).isFalse();
        assertThat(Conversions.toBoolean(null)).isFalse();

        assertThat(Conversions.optionalBoolean("true")).contains(true);
        assertThat(Conversions.optionalBoolean("false")).contains(false);
        assertThat(Conversions.optionalBoolean(null)).isEmpty();
    }
}
