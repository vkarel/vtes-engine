package net.vekn.vtes.messages;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProvideGameActionArgumentTest {

    @Test
    void shouldCreateMessageWithActionIdAndArguments() {
        UUID actionId = UUID.randomUUID();
        ProvideGameActionArgument message = new ProvideGameActionArgument(actionId, "targetPlayer", "player-123");

        assertThat(message.gameActionId()).isEqualTo(actionId);
        assertThat(message.argumentName()).isEqualTo("targetPlayer");
        assertThat(message.value()).isEqualTo("player-123");
    }

    @Test
    void shouldCreateMessageWithoutActionId() {
        ProvideGameActionArgument message = new ProvideGameActionArgument("targetPlayer", "player-123");

        assertThat(message.gameActionId()).isNull();
        assertThat(message.argumentName()).isEqualTo("targetPlayer");
        assertThat(message.value()).isEqualTo("player-123");
    }

    @Test
    void shouldThrowWhenArgumentNameIsNull() {
        assertThatThrownBy(() -> new ProvideGameActionArgument(null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ArgumentName is null");
    }
}
