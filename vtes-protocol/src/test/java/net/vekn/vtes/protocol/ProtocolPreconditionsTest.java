package net.vekn.vtes.protocol;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ProtocolPreconditions}.
 */
class ProtocolPreconditionsTest {

    @Test
    void requireNonBlankValidatesNullAndBlank() {
        assertThat(ProtocolPreconditions.requireNonBlank("abc", "field")).isEqualTo("abc");
        assertThatThrownBy(() -> ProtocolPreconditions.requireNonBlank(null, "field"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("field is null");
        assertThatThrownBy(() -> ProtocolPreconditions.requireNonBlank("  ", "field"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("field is blank");
    }

    @Test
    void blankToNullAndNumericBoundsValidate() {
        assertThat(ProtocolPreconditions.blankToNull(null)).isNull();
        assertThat(ProtocolPreconditions.blankToNull("   ")).isNull();
        assertThat(ProtocolPreconditions.blankToNull("backend-1")).isEqualTo("backend-1");

        assertThat(ProtocolPreconditions.requirePositive(5L, "ttl")).isEqualTo(5L);
        assertThatThrownBy(() -> ProtocolPreconditions.requirePositive(0L, "ttl"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ttl must be > 0, got: 0");

        assertThat(ProtocolPreconditions.requireAtLeast(1L, 1L, "epoch")).isEqualTo(1L);
        assertThatThrownBy(() -> ProtocolPreconditions.requireAtLeast(0L, 1L, "epoch"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("epoch must be >= 1, got: 0");

        assertThat(ProtocolPreconditions.requireNonNegative(0, "count")).isEqualTo(0);
        assertThatThrownBy(() -> ProtocolPreconditions.requireNonNegative(-1, "count"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("count must be >= 0, got: -1");
    }
}
