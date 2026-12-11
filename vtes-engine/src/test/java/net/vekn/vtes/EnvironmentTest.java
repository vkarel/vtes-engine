package net.vekn.vtes;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientSerializationProfile;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.decks.StandardDeckValidator;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitions;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.messages.GameOutput;
import net.vekn.vtes.messages.GameStateMessage;
import net.vekn.vtes.messages.OutboundGameMessage;
import net.vekn.vtes.utils.TextFormatter;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnvironmentTest {

    @Test
    void shouldCreateEnvironmentWithOutput() {
        var cards = StandardCards.create();
        var views = Views.instance();
        GameActionDefinition huntDef = GameActionDefinitionBuilder.create("hunt").build();
        GameActionDefinitions defs = new GameActionDefinitionsRepository(List.of(huntDef));
        ActionDefinition customActionDef = ActionDefinition.builder("custom_bleed").bleed().build();
        ActionDefinitions actionDefs = new ActionDefinitionsRepository(List.of(customActionDef));
        ActionEffectDefinition customEffectDef = ActionEffectDefinition.modifier("custom_mod").build();
        ActionEffectDefinitions effectDefs = new ActionEffectDefinitionsRepository(List.of(customEffectDef));

        AtomicReference<UUID> sentPlayer = new AtomicReference<>();
        AtomicReference<OutboundGameMessage> sentMessage = new AtomicReference<>();
        GameOutput output = (playerExternalId, message) -> {
            sentPlayer.set(playerExternalId);
            sentMessage.set(message);
        };

        ObjectMapper customMapper = new ObjectMapper();
        TextFormatter customFormatter = TextFormatter.builder().fallback("CUSTOM").build();
        ClientStateSerializer customSerializer = ClientStateSerializer.builder()
                .profile(ClientSerializationProfile.standard())
                .objectMapper(customMapper)
                .build();
        Environment env = Environment.builder()
                .cards(cards)
                .views(views)
                .gameActionDefinitions(defs)
                .actionDefinitions(actionDefs)
                .actionEffectDefinitions(effectDefs)
                .output(output)
                .objectMapper(customMapper)
                .textFormatter(customFormatter)
                .clientStateSerializer(customSerializer)
                .build();

        assertThat(env.cards()).isSameAs(cards);
        assertThat(env.views()).isSameAs(views);
        assertThat(env.gameActionDefinitions()).isSameAs(defs);
        assertThat(env.gameActionDefinitions().byId("hunt")).isSameAs(huntDef);
        assertThat(env.actionDefinitions()).isSameAs(actionDefs);
        assertThat(env.actionDefinitions().byId("custom_bleed")).isSameAs(customActionDef);
        assertThat(env.actionEffectDefinitions()).isSameAs(effectDefs);
        assertThat(env.actionEffectDefinitions().byId("custom_mod")).isSameAs(customEffectDef);
        assertThat(env.output()).isSameAs(output);
        assertThat(env.objectMapper()).isSameAs(customMapper);
        assertThat(env.textFormatter()).isSameAs(customFormatter);
        assertThat(env.clientStateSerializer()).isSameAs(customSerializer);

        UUID playerExternalId = UUID.randomUUID();
        ClientGameUpdate update = new ClientGameUpdate(ClientSerializationMode.DIRTY, null, List.of(), List.of(), null);
        OutboundGameMessage msg = GameStateMessage.builder()
                .gameId(UUID.randomUUID())
                .playerId(UUID.randomUUID())
                .sequence(1)
                .state(update)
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

        assertThat(env.gameActionDefinitions()).isNotNull();
        assertThat(env.actionDefinitions()).isNotNull();
        assertThat(env.actionDefinitions().findById(StandardGameActions.BLEED)).isPresent();
        assertThat(env.actionDefinitions().findById(StandardGameActions.HUNT)).isPresent();
        assertThat(env.actionDefinitions().findById(StandardGameActions.RESCUE)).isPresent();
        assertThat(env.actionDefinitions().findById(StandardGameActions.DIABLERIE)).isPresent();
        assertThat(env.actionEffectDefinitions()).isNotNull();
        assertThat(env.output()).isNotNull();
        assertThat(env.objectMapper()).isNotNull();
        assertThat(env.textFormatter()).isNotNull();
        assertThat(env.clientStateSerializer()).isNotNull();

        UUID playerExternalId = UUID.randomUUID();
        ClientGameUpdate update = new ClientGameUpdate(ClientSerializationMode.DIRTY, null, List.of(), List.of(), null);
        OutboundGameMessage msg = GameStateMessage.builder()
                .gameId(UUID.randomUUID())
                .playerId(UUID.randomUUID())
                .state(update)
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

        assertThatThrownBy(() -> Environment.builder().gameActionDefinitions(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GameActionDefinitions is null");

        assertThatThrownBy(() -> Environment.builder().actionDefinitions(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ActionDefinitions is null");

        assertThatThrownBy(() -> Environment.builder().actionEffectDefinitions(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ActionEffectDefinitions is null");

        assertThatThrownBy(() -> Environment.builder().output(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Output is null");

        assertThatThrownBy(() -> Environment.builder().objectMapper(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ObjectMapper is null");

        assertThatThrownBy(() -> Environment.builder().textFormatter(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("TextFormatter is null");

        assertThatThrownBy(() -> Environment.builder().clientStateSerializer(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("ClientStateSerializer is null");
    }
}
