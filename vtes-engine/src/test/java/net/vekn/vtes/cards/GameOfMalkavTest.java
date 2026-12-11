package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSecretChoicePrompt;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Tests concurrent secret-number selection, secret projection, validation, and simultaneous
 * reveal/resolution for Game of Malkav ({@code "100800"}).
 */
class GameOfMalkavTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .triggerDefinitions(StandardTriggers.create(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPriorityPlayer(aliceE.id());
        game.view().setPhase(Phase.MASTER);
        game.view().setWindow(GameWindow.MASTER_PHASE);

        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt);
    }

    private MinionView addMalkavian(Table t, PlayerView owner) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 4)
                .attribute(Attributes.CAPACITY, 5)
                .attribute(Attributes.CLAN, "Malkavian")
                .attribute(Disciplines.DEMENTATION, DisciplineLevel.INFERIOR)
                .attribute(Attributes.LOCKED, false)
                .build();
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), MinionView.class);
    }

    private CardView addCard(Table t, PlayerView owner, String cardId) {
        Entity c = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, 0)
                .build();
        t.game().registerEntity(c);
        t.game().reconcile();
        return t.game().getView(c.id(), CardView.class);
    }

    private void drainEvents(Game game) {
        while (game.handleEvent()) {
            // Drain queue
        }
    }

    private void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    private void send(Table t, UUID extId, InboundGameMessage msg) {
        t.game().input().receive(extId, msg);
        drainEvents(t.game());
        passAllCancelPriority(t.game());
    }

    @Test
    void concurrentSecretSubmissionValidationAndSimultaneousReveal() {
        Table t = createTable();
        addMalkavian(t, t.alice());
        CardView gom = addCard(t, t.alice(), "100800");

        send(t, t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100800")
                .providerId(gom.id())
                .subjectId(t.alice().id())
                .build());

        // SecretChoiceModal prompt is active for all 3 players; argumentPrompt is suppressed
        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate aliceView1 = serializer.project(t.game(), t.alice().id());
        ClientGameUpdate bobView1 = serializer.project(t.game(), t.bob().id());
        assertThat(aliceView1.prompts().argumentPrompt()).isNull();
        ClientSecretChoicePrompt alicePrompt = aliceView1.prompts().secretChoice();
        ClientSecretChoicePrompt bobPrompt = bobView1.prompts().secretChoice();
        assertThat(alicePrompt).isNotNull();
        assertThat(alicePrompt.min()).isEqualTo(1);
        assertThat(alicePrompt.max()).isEqualTo(6);
        assertThat(bobPrompt.max()).isEqualTo(5);
        assertThat(alicePrompt.revealed()).isFalse();

        // Bob (non-caster) cannot choose 6
        UUID gaId = alicePrompt.gameActionId();
        assertThatThrownBy(() -> send(t, t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).gameActionId(gaId)
                .argumentName(Attributes.AMOUNT).value("6").build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Bob submits 3 out-of-order (before Alice!)
        send(t, t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).gameActionId(gaId)
                .argumentName(Attributes.AMOUNT).value("3").build());

        // Duplicate submission by Bob is rejected
        assertThatThrownBy(() -> send(t, t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).gameActionId(gaId)
                .argumentName(Attributes.AMOUNT).value("2").build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Bob sees myChoice == 3, Alice sees myChoice == null and bob.ready == true, no revealedChoice
        ClientSecretChoicePrompt bobAfter = serializer.project(t.game(), t.bob().id())
                .prompts().secretChoice();
        ClientSecretChoicePrompt aliceAfter = serializer.project(t.game(), t.alice().id())
                .prompts().secretChoice();
        assertThat(bobAfter.myChoice()).isEqualTo(3);
        assertThat(aliceAfter.myChoice()).isNull();
        assertThat(aliceAfter.revealed()).isFalse();
        assertThat(aliceAfter.players()).anySatisfy(ps -> {
            assertThat(ps.playerId()).isEqualTo(t.bob().id());
            assertThat(ps.ready()).isTrue();
            assertThat(ps.revealedChoice()).isNull();
        });

        // Alice chooses 4 (will burn 4 because Bob/Charles chose 3 = 4 - 1)
        send(t, t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).gameActionId(gaId)
                .argumentName(Attributes.AMOUNT).value("4").build());

        // Charles chooses 3 (ties with Bob; neither chose 2 -> both gain 3 pool)
        send(t, t.charlesExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.charles().id()).gameActionId(gaId)
                .argumentName(Attributes.AMOUNT).value("3").build());

        // Simultaneous reveal + gameAction completed
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(t.alice().pool()).isEqualTo(16);
        assertThat(t.bob().pool()).isEqualTo(23);
        assertThat(t.charles().pool()).isEqualTo(23);

        ClientSecretChoicePrompt revealed = serializer.project(t.game(), t.alice().id())
                .prompts().secretChoice();
        assertThat(revealed.revealed()).isTrue();
        assertThat(revealed.players()).satisfiesExactlyInAnyOrder(
                p -> {
                    assertThat(p.playerId()).isEqualTo(t.alice().id());
                    assertThat(p.revealedChoice()).isEqualTo(4);
                    assertThat(p.poolDelta()).isEqualTo(-4);
                },
                p -> {
                    assertThat(p.playerId()).isEqualTo(t.bob().id());
                    assertThat(p.revealedChoice()).isEqualTo(3);
                    assertThat(p.poolDelta()).isEqualTo(3);
                },
                p -> {
                    assertThat(p.playerId()).isEqualTo(t.charles().id());
                    assertThat(p.revealedChoice()).isEqualTo(3);
                    assertThat(p.poolDelta()).isEqualTo(3);
                });
    }
}
