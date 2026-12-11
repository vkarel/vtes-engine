package net.vekn.vtes.effects;

import net.vekn.vtes.effects.standard.StandardGameActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.effects.CardCostCalculator.EffectiveCost;
import net.vekn.vtes.effects.CostModifier.AlternateCostSource;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

class CardCostCalculatorTest {

    private static Game newTestGame(CardsRepository cards) {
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
        Entity gameE = EntityUtils.createTestGame(gameId);
        return new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .build();
    }

    @Test
    void parsePrintedCostHandlesNumericBlankAndVariableX() {
        Card bloodOne = CardBuilder.create("test:blood1")
                .name("Blood One")
                .type("Action Modifier")
                .bloodCost(1)
                .build();
        Card variableX = CardBuilder.create("test:varx")
                .name("Variable X")
                .type("Action Modifier")
                .bloodCost("X")
                .build();

        assertEquals(1, CardCostCalculator.parsePrintedCost(bloodOne, Card.BLOOD_COST));
        assertEquals(0, CardCostCalculator.parsePrintedCost(bloodOne, Card.POOL_COST));
        assertEquals(0, CardCostCalculator.parsePrintedCost(variableX, Card.BLOOD_COST));
        assertEquals(0, CardCostCalculator.parsePrintedCost(null, Card.BLOOD_COST));
    }

    @Test
    void effectiveCostAppliesModifiersAndFloorsAtZero() {
        Card reducer = CardBuilder.create("test:reducer")
                .name("Cost Reducer")
                .type("Master")
                .costModifier(ctx -> CostDelta.blood(-2))
                .build();
        Card increaser = CardBuilder.create("test:increaser")
                .name("Pool Tax")
                .type("Master")
                .costModifier(ctx -> CostDelta.pool(1))
                .build();
        CardsRepository cards = new CardsRepository(Map.of(
                reducer.id(), reducer,
                increaser.id(), increaser));

        Game game = newTestGame(cards);
        UUID playerId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(playerId)
                .type(EntityType.PLAYER)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.PLAYER_EXTERNAL_ID, UUID.randomUUID().toString())
                .attribute(Attributes.POOL, "10")
                .build());
        PlayerView player = game.getView(playerId, PlayerView.class);

        game.registerEntity(Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.CARD_ID, reducer.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, "0")
                .build());
        game.registerEntity(Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.CARD_ID, increaser.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, "1")
                .build());

        CostContext ctx = new CostContext(
                game, null, null, GameActionType.MODIFIER, null, player, null,
                1, 0, 0, 0);

        EffectiveCost effective = CardCostCalculator.effectiveCost(ctx);
        assertEquals(0, effective.bloodCost());
        assertEquals(1, effective.poolCost());
    }

    @Test
    void canPayEffectiveCostSupportsAlternateCostSourceForZeroBloodVampire() {
        Card emptyVamp = CardBuilder.create("vamp:empty")
                .name("Empty Vampire")
                .type("Vampire")
                .capacity(4)
                .build();
        Card theLineLike = CardBuilder.create("test:the-line-like")
                .name("The Line Test")
                .type("Master")
                .alternateCostSource(new AlternateCostSource() {
                    @Override
                    public int availableBloodContribution(CostContext context, int effectivePoolCost) {
                        return context.payingPlayer() != null
                                ? Math.max(0, context.payingPlayer().pool() - effectivePoolCost)
                                : 0;
                    }
                })
                .build();
        CardsRepository cards = new CardsRepository(Map.of(
                emptyVamp.id(), emptyVamp,
                theLineLike.id(), theLineLike));

        Game game = newTestGame(cards);
        UUID playerId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(playerId)
                .type(EntityType.PLAYER)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.PLAYER_EXTERNAL_ID, UUID.randomUUID().toString())
                .attribute(Attributes.POOL, "5")
                .build());
        PlayerView player = game.getView(playerId, PlayerView.class);

        UUID vampireId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(vampireId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.CARD_ID, emptyVamp.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, "0")
                .build());
        View vampire = game.getView(vampireId);

        CostContext ctx = new CostContext(
                game, null, null, GameActionType.MODIFIER, vampire, player, null,
                1, 0, 0, 0);

        assertFalse(CardCostCalculator.canPayEffectiveCost(ctx));

        game.registerEntity(Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.CARD_ID, theLineLike.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, "0")
                .build());

        assertTrue(CardCostCalculator.canPayEffectiveCost(ctx));
    }
}
