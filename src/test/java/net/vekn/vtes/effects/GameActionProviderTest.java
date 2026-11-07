package net.vekn.vtes.effects;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PermanentView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class GameActionProviderTest {
        private Game game;
        private GameView gameView;
        private PlayerView player1;
        private PlayerView player2;
        private MinionView minion1;
        private MinionView minion2;
        private PermanentView equipView;

        private static class SimpleActionDefinition implements GameActionDefinition {
                private final String id;
                private final String name;
                private final GameWindow window;

                SimpleActionDefinition(String id, String name, GameWindow window) {
                        this.id = id;
                        this.name = name;
                        this.window = window;
                }

                @Override
                public String id() {
                        return id;
                }

                @Override
                public String name() {
                        return name;
                }

                @Override
                public GameWindow window() {
                        return window;
                }

                @Override
                public boolean isApplicable(Game game, GameActionView actionView) {
                        return true;
                }

                @Override
                public List<CardEffect> effects(Game game, GameActionView actionView) {
                        return List.of();
                }
        }

        @BeforeEach
        void setUp() {
                var views = Views.instance();

                // Register cards with multiple action providers
                GameActionDefinition basicAction = new SimpleActionDefinition("card1_basic", "Basic Action",
                                GameWindow.MINION_PHASE_ACTION);
                GameActionDefinition superiorAction = new SimpleActionDefinition("card1_superior", "Superior Action",
                                GameWindow.MINION_PHASE_ACTION);
                GameActionDefinition reactionAction = new SimpleActionDefinition("card1_reaction", "Reaction Action",
                                GameWindow.REACTION_WINDOW);

                Card multiCard = CardBuilder.create("card_multi")
                                .name("Multi Action Card")
                                .actionProvider((g, v) -> List.of(basicAction))
                                .actionProvider((g, v) -> List.of(superiorAction, reactionAction))
                                .build();

                GameActionDefinition masterAction = new SimpleActionDefinition("card_master_act", "Master Action",
                                GameWindow.MASTER_PHASE);
                Card masterCard = CardBuilder.create("card_master")
                                .name("Master Card")
                                .actionProvider((g, v) -> List.of(masterAction))
                                .build();

                GameActionDefinition equipAction = new SimpleActionDefinition("equip_act", "Equip Ability",
                                GameWindow.MINION_PHASE_ACTION);
                Card equipCard = CardBuilder.create("card_equip")
                                .name(".44 Magnum")
                                .actionProvider((g, v) -> List.of(equipAction))
                                .build();

                Map<String, Card> cardMap = Map.of(
                                "card_multi", multiCard,
                                "card_master", masterCard,
                                "card_equip", equipCard);
                Cards cards = cardMap::get;
                var environment = Environment.builder().cards(cards).views(views).build();

                UUID gameId = UUID.randomUUID();
                Entity gameEntity = EntityUtils.createTestGame(gameId);
                Entity p1 = EntityUtils.player("Alice", gameId);
                Entity p2 = EntityUtils.player("Bob", gameId);

                UUID m1Id = UUID.randomUUID();
                Entity m1 = Entity.builder()
                                .id(m1Id)
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, p1.id().toString())
                                .attribute(Attributes.CONTROLLER, p1.id().toString())
                                .attribute(Attributes.CARD_ID, "card_multi")
                                .attribute(Attributes.REGION, Region.READY.name())
                                .build();

                UUID m2Id = UUID.randomUUID();
                Entity m2 = Entity.builder()
                                .id(m2Id)
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, p2.id().toString())
                                .attribute(Attributes.CONTROLLER, p2.id().toString())
                                .attribute(Attributes.CARD_ID, "card_multi")
                                .attribute(Attributes.REGION, Region.READY.name())
                                .build();

                UUID equipId = UUID.randomUUID();
                Entity equipEntity = Entity.builder()
                                .id(equipId)
                                .type(EntityType.PERMANENT)
                                .attribute(Attributes.OWNER, p1.id().toString())
                                .attribute(Attributes.CONTROLLER, p1.id().toString())
                                .attribute(Attributes.CARD_ID, "card_equip")
                                .attribute(Attributes.REGION, Region.READY.name())
                                .build();

                UUID handCardId = UUID.randomUUID();
                Entity handCard = Entity.builder()
                                .id(handCardId)
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p1.id().toString())
                                .attribute(Attributes.CONTROLLER, p1.id().toString())
                                .attribute(Attributes.CARD_ID, "card_master")
                                .attribute(Attributes.REGION, Region.HAND.name())
                                .attribute(Attributes.INDEX, "0")
                                .build();

                game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(p1)
                                .entity(p2)
                                .entity(m1)
                                .entity(m2)
                                .entity(equipEntity)
                                .entity(handCard)
                                .build();

                gameView = game.getView(gameId, GameView.class);
                player1 = game.getView(p1.id(), PlayerView.class);
                player2 = game.getView(p2.id(), PlayerView.class);
                minion1 = game.getView(m1Id, MinionView.class);
                minion2 = game.getView(m2Id, MinionView.class);
                equipView = game.getView(equipId, PermanentView.class);

                gameView.recalculate();
                player1.recalculate();
                gameView.setActivePlayer(player1.id());
        }

        @Test
        void shouldDiscoverAllActionsFromMultipleProvidersOnMinion() {
                List<GameActionDefinition> actions = minion1.actions();
                assertThat(actions)
                                .extracting(GameActionDefinition::id)
                                .containsExactly("card1_basic", "card1_superior", "card1_reaction");
        }

        @Test
        void shouldFilterAvailableActionsByGameWindowAndController() {
                gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
                gameView.setActivePlayer(player1.id());

                // Minion 1 is controlled by active player (Player 1) -> exposes
                // MINION_PHASE_ACTION actions
                assertThat(minion1.availableActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactly("card1_basic", "card1_superior");

                // Minion 2 is controlled by inactive player (Player 2) -> empty in
                // MINION_PHASE_ACTION
                assertThat(minion2.availableActions()).isEmpty();

                // In REACTION_WINDOW, even inactive player's minion exposes reaction actions
                gameView.setWindow(GameWindow.REACTION_WINDOW);
                assertThat(minion1.availableActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactly("card1_reaction");
                assertThat(minion2.availableActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactly("card1_reaction");
        }

        @Test
        void shouldResolveActionsFromAttachedPermanents() {
                // Attach equipment to minion 1
                minion1.attachView(equipView);

                gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
                gameView.setActivePlayer(player1.id());

                assertThat(minion1.actions())
                                .extracting(GameActionDefinition::id)
                                .contains("card1_basic", "card1_superior", "card1_reaction", "equip_act");

                assertThat(minion1.availableActions())
                                .extracting(GameActionDefinition::id)
                                .contains("card1_basic", "card1_superior", "equip_act");
        }

        @Test
        void shouldResolvePlayerAvailableActionsFromHandCards() {
                // During UNLOCK_PHASE, master action is not available
                gameView.setWindow(GameWindow.UNLOCK_PHASE);
                gameView.setActivePlayer(player1.id());
                assertThat(player1.availableActions()).isEmpty();

                // During MASTER_PHASE, master action is available
                gameView.setWindow(GameWindow.MASTER_PHASE);
                assertThat(player1.availableActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactly("card_master_act");
        }
}
