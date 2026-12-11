package net.vekn.vtes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for Phase 1 Game Engine tasks: Sabbat choose-path influence action,
 * sect/title consistency check, player ousting events/triggers, +6 pool / +1 VP award,
 * controlled-card removal, and last-player-standing game resolution.
 */
class Phase1EngineTasksTest {

    private record Fixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            PlayerView charles,
            UUID charlesExtId) {
    }

    private Fixture createThreePlayerFixture() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExtId = UUID.randomUUID();
        UUID bobExtId = UUID.randomUUID();
        UUID charlesExtId = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExtId);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExtId);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExtId);

        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());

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
        game.view().setPhase(Phase.INFLUENCE);
        game.view().setWindow(GameWindow.INFLUENCE_PHASE);

        return new Fixture(
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExtId,
                game.getView(bobE.id(), PlayerView.class),
                bobExtId,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExtId);
    }

    private static MinionView addVampire(
            Game game,
            PlayerView controller,
            Sect sect,
            Title title,
            int blood) {
        Entity.Builder builder = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.CAPACITY, 7)
                .attribute(Attributes.BLOOD, blood)
                .attribute(Attributes.SECT, sect.name());
        if (title != null) {
            builder.attribute(Attributes.TITLE, title.name());
        }
        Entity entity = builder.build();
        game.registerEntity(entity);
        game.reconcile();
        return game.getView(entity.id(), MinionView.class);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // Drain all queued events
        }
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    @Test
    void sabbatVampireCanBurnOneBloodInInfluencePhaseToChoosePathAndNotTwice() {
        Fixture f = createThreePlayerFixture();
        MinionView sabbatVamp = addVampire(f.game(), f.alice(), Sect.SABBAT, null, 4);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.INFLUENCE_CHOOSE_PATH)
                .subjectId(sabbatVamp.id())
                .build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .argumentName(Attributes.CHOSEN_PATH)
                .value("Caine")
                .build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());

        assertThat(sabbatVamp.blood()).isEqualTo(3);
        assertThat(sabbatVamp.value(Card.PATH).value()).isEqualTo("Caine");

        // Cannot use again once the vampire already has a path
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                    .gameId(f.game().id())
                    .playerId(f.alice().id())
                    .actionId(StandardGameActions.INFLUENCE_CHOOSE_PATH)
                    .subjectId(sabbatVamp.id())
                    .build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void nonSabbatVampireCannotUseChoosePathInfluenceAction() {
        Fixture f = createThreePlayerFixture();
        MinionView camVamp = addVampire(f.game(), f.alice(), Sect.CAMARILLA, null, 4);

        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                    .gameId(f.game().id())
                    .playerId(f.alice().id())
                    .actionId(StandardGameActions.INFLUENCE_CHOOSE_PATH)
                    .subjectId(camVamp.id())
                    .build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void checkGameStateRemovesIncompatibleSectTitleWhenVampireChangesSect() {
        Fixture f = createThreePlayerFixture();
        MinionView princeVamp = addVampire(f.game(), f.alice(), Sect.CAMARILLA, Title.PRINCE, 5);
        princeVamp.set(Attributes.CITY, "Chicago");
        assertThat(princeVamp.optionalEnum(Attributes.TITLE, Title.class, null)).isEqualTo(Title.PRINCE);

        // Vampire changes sect to Sabbat -> Camarilla Prince title is removed on checkGameState
        princeVamp.set(Attributes.SECT, Sect.SABBAT);
        f.game().queue().push(Events.checkGameState());
        drainEvents(f.game());

        assertThat(princeVamp.optionalEnum(Attributes.TITLE, Title.class, null)).isNull();
        assertThat(princeVamp.optionalString(Attributes.CITY)).isEmpty();
    }

    @Test
    void checkGameStateKeepsIndependentAndMatchingSectTitles() {
        Fixture f = createThreePlayerFixture();
        MinionView archbishop = addVampire(f.game(), f.alice(), Sect.SABBAT, Title.ARCHBISHOP, 5);
        MinionView votes1 = addVampire(f.game(), f.alice(), Sect.SABBAT, Title.VOTES_1, 5);

        f.game().queue().push(Events.checkGameState());
        drainEvents(f.game());

        assertThat(archbishop.optionalEnum(Attributes.TITLE, Title.class, null)).isEqualTo(Title.ARCHBISHOP);
        assertThat(votes1.optionalEnum(Attributes.TITLE, Title.class, null)).isEqualTo(Title.VOTES_1);
    }

    @Test
    void oustingPostsEventFiresTriggerAwardsPredatorSixPoolAndOneVpAndRemovesOnlyControlledCards() {
        Fixture f = createThreePlayerFixture();
        MinionView bobMinion = addVampire(f.game(), f.bob(), Sect.CAMARILLA, null, 4);
        // A card owned by Bob but controlled by Alice must NOT be removed when Bob is ousted
        Entity stolenByAlice = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, f.bob().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build();
        f.game().registerEntity(stolenByAlice);
        View stolenView = f.game().getView(stolenByAlice.id());

        AtomicInteger oustTriggerCount = new AtomicInteger();
        f.game().view().registerTrigger(Trigger.create(
                f.alice().id(),
                f.alice().id(),
                f.alice().id(),
                TriggerDefinitionBuilder.create("test-oust-trigger")
                        .type(TriggerType.PLAYER_OUSTED)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> oustTriggerCount.incrementAndGet())
                        .build()));

        f.bob().set(Attributes.POOL, 0);
        f.game().queue().push(Events.checkGameState());
        drainEvents(f.game());

        assertThat(f.bob().isOusted()).isTrue();
        assertThat(oustTriggerCount.get()).isEqualTo(1);
        assertThat(f.alice().pool()).isEqualTo(26); // +6 pool for ousting prey
        assertThat(f.alice().victoryPoints()).isEqualTo(1);
        assertThat(bobMinion.region()).isEqualTo(Region.REMOVED);
        assertThat(stolenView.region()).isEqualTo(Region.IN_PLAY);
        assertThat(f.game().view().isGameOver()).isFalse();
    }

    @Test
    void headToHeadOustAwardsLastPlayerStandingBonusVpAndResolvesGameAsGameOver() {
        Fixture f = createThreePlayerFixture();
        // First oust Charles (Bob is Charles's predator)
        f.charles().set(Attributes.POOL, 0);
        f.game().queue().push(Events.checkGameState());
        drainEvents(f.game());
        assertThat(f.bob().victoryPoints()).isEqualTo(1);
        assertThat(f.bob().pool()).isEqualTo(26);

        // Now Alice and Bob are head-to-head; oust Bob -> Alice gets +2 VP (+1 oust + +1 last standing) and +6 pool
        f.bob().set(Attributes.POOL, 0);
        f.game().queue().push(Events.checkGameState());
        drainEvents(f.game());

        assertThat(f.alice().victoryPoints()).isEqualTo(2);
        assertThat(f.alice().pool()).isEqualTo(26);
        assertThat(f.game().view().isGameOver()).isTrue();
        assertThat(f.game().view().winnerId()).contains(f.alice().id());
    }
}
