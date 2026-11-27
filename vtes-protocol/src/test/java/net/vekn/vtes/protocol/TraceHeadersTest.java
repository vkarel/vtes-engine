package net.vekn.vtes.protocol;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TraceHeadersTest {

    @Test
    void shouldGenerateValid32HexCorrelationIds() {
        String first = TraceHeaders.newCorrelationId();
        String second = TraceHeaders.newCorrelationId();

        assertThat(first).matches("[0-9a-f]{32}");
        assertThat(second).matches("[0-9a-f]{32}");
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void shouldNormalizeValidIdsAndReplaceUnsafeOrOverlongValues() {
        assertThat(TraceHeaders.normalizeOrGenerate("  fe-1:abc_123.xyz  "))
                .isEqualTo("fe-1:abc_123.xyz");

        assertThat(TraceHeaders.normalizeOrGenerate(null)).matches("[0-9a-f]{32}");
        assertThat(TraceHeaders.normalizeOrGenerate("   ")).matches("[0-9a-f]{32}");
        assertThat(TraceHeaders.normalizeOrGenerate("bad value with spaces")).matches("[0-9a-f]{32}");
        assertThat(TraceHeaders.normalizeOrGenerate("bad\nheader")).matches("[0-9a-f]{32}");

        String maxValid = "a".repeat(TraceHeaders.MAX_CORRELATION_ID_LENGTH);
        assertThat(TraceHeaders.normalizeOrGenerate(maxValid)).isEqualTo(maxValid);

        String tooLong = "a".repeat(TraceHeaders.MAX_CORRELATION_ID_LENGTH + 1);
        assertThat(TraceHeaders.normalizeOrGenerate(tooLong)).matches("[0-9a-f]{32}");
    }
}
