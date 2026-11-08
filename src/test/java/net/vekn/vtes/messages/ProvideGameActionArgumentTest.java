package net.vekn.vtes.messages;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProvideGameActionArgumentTest {

    @Test
    void shouldCreateMessageWithActionIdAndArguments() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(playerId)
                .gameActionId(actionId)
                .argumentName("targetPlayer")
                .value("player-123")
                .build();

        assertThat(message.gameId()).isEqualTo(gameId);
        assertThat(message.playerId()).isEqualTo(playerId);
        assertThat(message.gameActionId()).isEqualTo(actionId);
        assertThat(message.argumentName()).isEqualTo("targetPlayer");
        assertThat(message.value()).isEqualTo("player-123");
    }

    @Test
    void shouldCreateMessageWithoutActionId() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        ProvideGameActionArgument message = ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(playerId)
                .argumentName("targetPlayer")
                .value("player-123")
                .build();

        assertThat(message.gameId()).isEqualTo(gameId);
        assertThat(message.playerId()).isEqualTo(playerId);
        assertThat(message.gameActionId()).isNull();
        assertThat(message.argumentName()).isEqualTo("targetPlayer");
        assertThat(message.value()).isEqualTo("player-123");
    }

    @Test
    void shouldThrowWhenGameIdIsNull() {
        UUID playerId = UUID.randomUUID();
        assertThatThrownBy(() -> ProvideGameActionArgument.builder().gameId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GameId is null");

        assertThatThrownBy(() -> ProvideGameActionArgument.builder()
                .playerId(playerId)
                .argumentName("targetPlayer")
                .value("val")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GameId is null");
    }

    @Test
    void shouldThrowWhenPlayerIdIsNull() {
        UUID gameId = UUID.randomUUID();
        assertThatThrownBy(() -> ProvideGameActionArgument.builder().playerId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("PlayerId is null");

        assertThatThrownBy(() -> ProvideGameActionArgument.builder()
                .gameId(gameId)
                .argumentName("targetPlayer")
                .value("val")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("PlayerId is null");
    }

    @Test
    void shouldThrowWhenArgumentNameIsNull() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        assertThatThrownBy(() -> ProvideGameActionArgument.builder().argumentName(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ArgumentName is null");

        assertThatThrownBy(() -> ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(playerId)
                .value("val")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ArgumentName is null");
    }

    @Test
    void shouldThrowWhenValueIsNull() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        assertThatThrownBy(() -> ProvideGameActionArgument.builder().value(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Value is null");

        assertThatThrownBy(() -> ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(playerId)
                .argumentName("targetPlayer")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Value is null");
    }

    @Test
    void shouldBuildChooseGameActionViaCrtpBuilder() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        ChooseGameAction message = ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(playerId)
                .actionId("bleed")
                .build();

        assertThat(message.gameId()).isEqualTo(gameId);
        assertThat(message.playerId()).isEqualTo(playerId);
        assertThat(message.actionId()).isEqualTo("bleed");
    }

    @Test
    void shouldValidateChooseGameActionBuilderArguments() {
        assertThatThrownBy(() -> ChooseGameAction.builder().actionId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ActionId is null");
    }
}
