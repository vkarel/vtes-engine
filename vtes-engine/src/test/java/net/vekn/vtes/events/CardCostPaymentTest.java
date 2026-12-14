package net.vekn.vtes.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.AlternateCostSource;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

class CardCostPaymentTest {

    private record Fixture(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            View actor,
            View blocker,
            List<String> log) {
    }

    private Fixture createFixture() {
        List<String> log = new ArrayList<>();
        Map<String, Card> cardMap = new HashMap<>();
        StandardCards.create().all().forEach(c -> cardMap.put(c.id(), c));

        cardMap.put("test:paid-action", CardBuilder.create("test:paid-action")
                .name("Paid Bleed Action")
                .type("Action")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.BLEED)
                                .bleed(2)
                                .directed(true)
                                .resolveAction((g, a) -> {
                                    log.add("action_resolved");
                                    StandardGameActions.resolveBleedAction(g, a);
                                }))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isReadyAndUnlocked(),
                                CardRequirements.canPayBlood(2)))
                        .usable(StandardGameActions.handProviderUsable()))
                .build());

        cardMap.put("test:paid-mod", CardBuilder.create("test:paid-mod")
                .name("Paid Modifier")
                .type("Action Modifier")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth"))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.isReady(),
                                CardRequirements.canPayBlood(1))))
                .build());

        cardMap.put("test:the-line", CardBuilder.create("test:the-line")
                .name("Test The Line")
                .type("Master")
                .alternateCostSource(new AlternateCostSource() {
                    @Override
                    public int availableBloodContribution(CostContext context, int effectivePoolCost) {
                        return context.payingPlayer() != null
                                ? Math.max(0, context.payingPlayer().pool() - effectivePoolCost)
                                : 0;
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create()
                        .id("test:the-line:pay-from-pool")
                        .name("Pay 1 Blood from Pool")
                        .type(GameActionType.USE)
                        .usableInPayCost()
                        .assignable(CardRequirements.isPlayer())
                        .usable((g, provider, subject) -> {
                            if (g.view().currentWindow() != GameWindow.PAY_COST) {
                                return false;
                            }
                            return CardCostCalculator.findActivePayCostView(g)
                                    .map(pc -> pc.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0
                                            && subject instanceof PlayerView pv
                                            && pv.pool() >= 1)
                                    .orElse(false);
                        })
                        .evaluate((g, av) -> {
                            StandardGameActions.payPool(g, av.controller().as(PlayerView.class), 1);
                            CardCostCalculator.reduceRemainingCost(g, 1, 0);
                            log.add("paid_1_blood_from_pool");
                        })
                        .build())
                .build());

        cardMap.put("test:cost-reducer", CardBuilder.create("test:cost-reducer")
                .name("Cost Reducer")
                .type("Master")
                .costModifier(ctx -> CostDelta.blood(-1))
                .build());

        cardMap.put("test:cost-increaser", CardBuilder.create("test:cost-increaser")
                .name("Cost Increaser")
                .type("Master")
                .costModifier(ctx -> CostDelta.pool(1))
                .build());

        CardsRepository cards = new CardsRepository(cardMap);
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

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());

        String vampId = cards.all().stream()
                .filter(Card::isVampire)
                .map(Card::id)
                .findFirst()
                .orElseThrow();

        Entity actorE = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.CARD_ID, vampId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, "5")
                .attribute(Attributes.CAPACITY, "5")
                .build();

        Entity blockerE = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, bobE.id())
                .attribute(Attributes.CONTROLLER, bobE.id())
                .attribute(Attributes.CARD_ID, vampId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, "5")
                .attribute(Attributes.CAPACITY, "5")
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(actorE)
                .entity(blockerE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Fixture(
                env, game,
                game.getView(aliceE.id(), PlayerView.class), aliceExt,
                game.getView(bobE.id(), PlayerView.class), bobExt,
                game.getView(actorE.id()), game.getView(blockerE.id()),
                log);
    }

    private Entity addCardToHand(Game game, PlayerView player, String cardId, int index) {
        Entity e = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, player.id())
                .attribute(Attributes.CONTROLLER, player.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, Integer.toString(index))
                .build();
        game.registerEntity(e);
        player.reconcile();
        return e;
    }

    private Entity addCardInPlay(Game game, PlayerView player, String cardId, int index) {
        Entity e = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, player.id())
                .attribute(Attributes.CONTROLLER, player.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, Integer.toString(index))
                .build();
        game.registerEntity(e);
        return e;
    }

    private void drainQueue(Game game) {
        while (game.handleEvent()) {
            // Drain queue
        }
    }

    private UUID externalIdOf(Game game, UUID playerId) {
        return UUID.fromString(game.getView(playerId, PlayerView.class).get(Attributes.PLAYER_EXTERNAL_ID));
    }

    private void passCancelPriority(Game game, UUID playerId) {
        UUID ext = externalIdOf(game, playerId);
        game.input().receive(ext, ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(playerId)
                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                .subjectId(playerId)
                .build());
    }

    private void passAllCancelPriority(Game game) {
        drainQueue(game);
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID prio = game.view().priorityPlayerId().orElseThrow();
            passCancelPriority(game, prio);
            drainQueue(game);
        }
    }

    @Test
    void cancelledCardPaysNoCost() {
        Fixture f = createFixture();
        Entity paidAction = addCardToHand(f.game(), f.alice(), "test:paid-action", 0); // bloodCost = 2
        Entity directIntervention = addCardToHand(f.game(), f.bob(), "100545", 0); // poolCost = 1

        int aliceBloodBefore = f.actor().optionalInteger(Attributes.BLOOD, 0);
        int bobPoolBefore = f.bob().pool();

        // Alice declares test:paid-action; Bob has cancel priority first and plays Direct Intervention
        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-action").providerId(paidAction.id()).subjectId(f.actor().id()).build());
        drainQueue(f.game());

        f.game().input().receive(f.bobExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("100545").providerId(directIntervention.id()).subjectId(f.bob().id()).build());
        passAllCancelPriority(f.game());

        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(aliceBloodBefore);
        assertThat(f.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.game().getView(paidAction.id()).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void blockedActionPaysNoCostAndSuccessfulActionAutoPaysWhenNoSubActions() {
        Fixture f = createFixture();
        Entity action1 = addCardToHand(f.game(), f.alice(), "test:paid-action", 0);
        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-action").providerId(action1.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());

        // Action declared -> blood NOT paid yet
        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        f.game().input().receive(f.aliceExt(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());

        // Bob blocks -> action is BLOCKED, so no cost is paid
        f.game().input().receive(f.bobExt(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .minionId(f.blocker().id()).build());
        drainQueue(f.game());

        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(f.log()).isEmpty();
        assertThat(f.game().view().currentAction().orElseThrow().blockingMinionId()).contains(f.blocker().id());
    }

    @Test
    void successfulActionAutoPaysAndModifiersAdjustCost() {
        Fixture f = createFixture();
        addCardInPlay(f.game(), f.alice(), "test:cost-reducer", 0);
        addCardInPlay(f.game(), f.alice(), "test:cost-increaser", 1);
        Entity actionCard = addCardToHand(f.game(), f.alice(), "test:paid-action", 0);

        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-action").providerId(actionCard.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());

        f.game().input().receive(f.aliceExt(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExt(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        while (f.game().view().currentAction().isPresent()) {
            ActionView act = f.game().view().currentAction().get();
            UUID imp = act.impulsePlayerId().orElseThrow();
            UUID ext = externalIdOf(f.game(), imp);
            f.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drainQueue(f.game());
        }

        // Printed bloodCost 2 - 1 (reducer) = 1 blood; +1 pool (increaser) = 1 pool
        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(f.alice().pool()).isEqualTo(19);
        assertThat(f.bob().pool()).isLessThan(20);
        assertThat(f.log()).containsExactly("action_resolved");
    }

    @Test
    void interactivePayCostAllowsAlternatePaymentPartialAndRemainingPlusSerialization() {
        Fixture f = createFixture();
        Entity theLine = addCardInPlay(f.game(), f.alice(), "test:the-line", 0);
        Entity actionCard = addCardToHand(f.game(), f.alice(), "test:paid-action", 0);

        // 1-blood vampire CAN play 2-blood card because The Line is in play (and 1-blood avoids mandatory Hunt)
        f.actor().set(Attributes.BLOOD, 1);
        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-action").providerId(actionCard.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());

        f.game().input().receive(f.aliceExt(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExt(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        while (f.game().view().currentWindow() != GameWindow.PAY_COST
                && f.game().view().currentAction().isPresent()) {
            ActionView act = f.game().view().currentAction().get();
            UUID imp = act.impulsePlayerId().orElseThrow();
            UUID ext = externalIdOf(f.game(), imp);
            f.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drainQueue(f.game());
        }

        // Now in PAY_COST window with 2 blood remaining
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        GameActionView payCost = f.game().view().currentGameAction().orElseThrow();
        assertThat(payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0)).isEqualTo(2);

        // Verify mid-PAY_COST serialization/deserialization round-trip
        String json = f.game().toJson();
        Game restored = new Game.Builder()
                .environment(f.env())
                .fromJson(json)
                .build();
        restored.reconcile();
        assertThat(restored.view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        assertThat(restored.view().currentGameAction().orElseThrow()
                .optionalInteger(Attributes.BLOOD_COST_REMAINING, 0)).isEqualTo(2);

        // Alice pays 1 blood from pool via The Line on restored game
        restored.input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(restored.id()).playerId(f.alice().id())
                .actionId("test:the-line:pay-from-pool")
                .providerId(theLine.id())
                .subjectId(f.alice().id())
                .build());
        drainQueue(restored);

        // Still 1 blood remaining -> still in PAY_COST
        assertThat(restored.view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        assertThat(restored.view().currentGameAction().orElseThrow()
                .optionalInteger(Attributes.BLOOD_COST_REMAINING, 0)).isEqualTo(1);

        // Alice pays remaining 1 blood from vampire
        restored.input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(restored.id()).playerId(f.alice().id())
                .actionId(StandardGameActions.PAY_REMAINING_COST)
                .subjectId(f.alice().id())
                .build());
        drainQueue(restored);

        assertThat(restored.view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(restored.getView(f.actor().id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(restored.getView(f.alice().id(), PlayerView.class).pool()).isEqualTo(19);
        assertThat(restored.getView(f.bob().id(), PlayerView.class).pool()).isLessThan(20);
    }

    @Test
    void unableToPayOnActionSuccessFizzlesWithoutEffectAndCannotRetryThisTurn() {
        Fixture f = createFixture();
        Entity actionCard1 = addCardToHand(f.game(), f.alice(), "test:paid-action", 0);
        Entity actionCard2 = addCardToHand(f.game(), f.alice(), "test:paid-action", 1);

        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-action").providerId(actionCard1.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());

        // Drain actor blood after declaration (simulating e.g. a reaction or effect)
        f.actor().set(Attributes.BLOOD, 1);

        f.game().input().receive(f.aliceExt(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainQueue(f.game());
        f.game().input().receive(f.bobExt(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainQueue(f.game());
        while (f.game().view().currentAction().isPresent()) {
            ActionView act = f.game().view().currentAction().get();
            UUID imp = act.impulsePlayerId().orElseThrow();
            UUID ext = externalIdOf(f.game(), imp);
            f.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drainQueue(f.game());
        }

        // Action fizzled: no effect, no partial payment, card in ash heap
        assertThat(f.log()).isEmpty();
        assertThat(f.actor().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(f.bob().pool()).isEqualTo(20);
        assertThat(f.game().getView(actionCard1.id()).region()).isEqualTo(Region.ASH_HEAP);

        // Unlock actor and give blood back: cannot re-attempt the same action this turn
        f.actor().set(Attributes.LOCKED, false);
        f.actor().set(Attributes.BLOOD, 5);
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-action").providerId(actionCard2.id()).subjectId(f.actor().id()).build()))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void zeroBloodVampireCanPlayPaidModifierWhenAlternateSourceIsInPlay() {
        Fixture f = createFixture();
        f.actor().set(Attributes.BLOOD, 0);
        Entity modCard = addCardToHand(f.game(), f.alice(), "test:paid-mod", 0);
        Entity theLine = addCardInPlay(f.game(), f.alice(), "test:the-line", 0);

        // Declare mandatory Hunt (since actor has 0 blood)
        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());

        // 0-blood vampire CAN play test:paid-mod because The Line is in play
        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:paid-mod").providerId(modCard.id()).subjectId(f.actor().id()).build());
        passAllCancelPriority(f.game());

        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);

        f.game().input().receive(f.aliceExt(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("test:the-line:pay-from-pool")
                .providerId(theLine.id())
                .subjectId(f.alice().id())
                .build());
        drainQueue(f.game());

        // Remaining hit 0 -> auto-completed, modifier applied (+1 stealth on top of Hunt's +1 stealth = 2), pool paid (20 -> 19)
        assertThat(f.alice().pool()).isEqualTo(19);
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
    }
}
