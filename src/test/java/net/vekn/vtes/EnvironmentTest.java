package net.vekn.vtes;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameOutput;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnvironmentTest {

    @Test
    void shouldCreateEnvironmentWithOutput() {
        var cards = StandardCards.create();
        var views = Views.instance();

        AtomicReference<UUID> sentPlayer = new AtomicReference<>();
        AtomicReference<GameMessage> sentMessage = new AtomicReference<>();
        GameOutput output = (playerExternalId, message) -> {
            sentPlayer.set(playerExternalId);
            sentMessage.set(message);
        };

        Environment env = Environment.builder()
                .cards(cards)
                .views(views)
                .output(output)
                .build();

        assertThat(env.cards()).isSameAs(cards);
        assertThat(env.views()).isSameAs(views);
        assertThat(env.output()).isSameAs(output);

        UUID playerExternalId = UUID.randomUUID();
        GameMessage msg = ChooseGameAction.builder()
                .gameId(UUID.randomUUID())
                .playerId(UUID.randomUUID())
                .actionId("hunt")
                .actingEntityId(UUID.randomUUID())
                .build();

        env.output().send(playerExternalId, msg);
        assertThat(sentPlayer.get()).isEqualTo(playerExternalId);
        assertThat(sentMessage.get()).isSameAs(msg);
    }

    @Test
    void shouldProvideNoOpDefaultOutputInBuilder() {
        var cards = StandardCards.create();
        var views = Views.instance();
        Environment env = Environment.builder()
                .cards(cards)
                .views(views)
                .build();

        assertThat(env.output()).isNotNull();

        UUID playerExternalId = UUID.randomUUID();
        GameMessage msg = ChooseGameAction.builder()
                .gameId(UUID.randomUUID())
                .playerId(UUID.randomUUID())
                .actionId("hunt")
                .actingEntityId(UUID.randomUUID())
                .build();
        env.output().send(playerExternalId, msg);
    }

    @Test
    void shouldRejectNullArguments() {
        var cards = StandardCards.create();
        var views = Views.instance();

        assertThatThrownBy(() -> Environment.builder().views(views).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("CardsRepository is null");

        assertThatThrownBy(() -> Environment.builder().cards(cards).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Views is null");

        assertThatThrownBy(() -> Environment.builder().output(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Output is null");
    }
}
