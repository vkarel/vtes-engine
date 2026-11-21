package net.vekn.vtes.effects;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionArgumentTest {

    private Game game;
    private GameView gameView;
    private Entity player;

    @BeforeEach
    void setUp() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        player = EntityUtils.player("Player1", gameId);

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(player)
                .build();

        gameView = game.getView(gameId, GameView.class);
    }

    @Test
    void shouldCreateDefaultArgumentWithEvaluator() {
        AtomicBoolean evaluated = new AtomicBoolean(false);
        GameActionArgument arg = GameActionArgument.of("target", view -> evaluated.set(true));

        assertThat(arg.name()).isEqualTo("target");
        assertThat(arg.isValid("anyValue")).isTrue();
        assertThat(arg.validate("anyValue")).isTrue();

        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(StandardGameActions.INFLUENCE_TO)
                .build();
        GameActionView actionView = gameView.newGameAction(chooseMsg);

        assertThat(arg.isValid(actionView, "anyValue")).isTrue();
        assertThat(arg.validate(actionView, "anyValue")).isTrue();

        arg.evaluate(actionView);
        assertThat(evaluated.get()).isTrue();
    }

    @Test
    void shouldSupportPredicateValidator() {
        GameActionArgument arg = GameActionArgument.validator("amount",
                val -> Conversions.optionalInteger(val).filter(n -> n > 0).isPresent());

        assertThat(arg.isValid("5")).isTrue();
        assertThat(arg.validate("5")).isTrue();
        assertThat(arg.isValid("0")).isFalse();
        assertThat(arg.validate("-1")).isFalse();
        assertThat(arg.isValid("invalid")).isFalse();
    }

    @Test
    void shouldSupportBiPredicateValidatorWithActionView() {
        GameActionArgument arg = GameActionArgument.validator("amount",
                (actionView, val) -> actionView != null && "valid".equals(val));

        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(StandardGameActions.INFLUENCE_TO)
                .build();
        GameActionView actionView = gameView.newGameAction(chooseMsg);

        assertThat(arg.isValid(actionView, "valid")).isTrue();
        assertThat(arg.validate(actionView, "valid")).isTrue();
        assertThat(arg.isValid(actionView, "invalid")).isFalse();
        assertThat(arg.validate(actionView, "invalid")).isFalse();
    }

    @Test
    void shouldSupportCombinedEvaluatorAndValidator() {
        AtomicBoolean evaluated = new AtomicBoolean(false);
        GameActionArgument arg = GameActionArgument.of("amount",
                view -> evaluated.set(true),
                val -> "10".equals(val));

        assertThat(arg.name()).isEqualTo("amount");
        assertThat(arg.isValid("10")).isTrue();
        assertThat(arg.isValid("5")).isFalse();

        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(StandardGameActions.INFLUENCE_TO)
                .build();
        GameActionView actionView = gameView.newGameAction(chooseMsg);

        arg.evaluate(actionView);
        assertThat(evaluated.get()).isTrue();
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        assertThatThrownBy(() -> GameActionArgument.of(null, view -> {}))
                .isInstanceOf(NullPointerException.class);
    }
}
