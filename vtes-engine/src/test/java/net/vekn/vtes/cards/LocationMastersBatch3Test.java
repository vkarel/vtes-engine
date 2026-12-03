package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit and end-to-end tests for Batch 3 Master Location cards.
 */
class LocationMastersBatch3Test {

    private record TwoPlayerFixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            View aliceVamp,
            View bobVamp) {
    }

    private TwoPlayerFixture createFixture(String aliceVampId, String bobVampId) {
        Cards standard = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        for (String id : List.of(
                "100001", // .44 Magnum (weapon, 2 pool)
                "100315", // Centralized Background Check
                "100386", // Communal Haven: Temple
                "100845", // Govern the Unaligned (Action, 1 blood)
                "101104", // Life in the City
                "101110", // The Line
                "101355", // The Parthenon
                "101877", // Storage Annex
                "101980", // Threestar Cab Company
                "102167", // Weeping Stone
                "102244", // The Shard, London
                "102374", // Circulatory System Outlet
                aliceVampId,
                bobVampId)) {
            cardMap.put(id, standard.byId(id));
        }

        Cards repo = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(repo)
                .gameActionDefinitions(StandardGameActions.create(repo))
                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                .views(Views.instance())
                .build();
        UUID gameId = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .build())
                .build();

        GameView gv = game.view();
        gv.set(Attributes.PHASE, Phase.MASTER);
        gv.set(Attributes.GAME_WINDOW, GameWindow.MASTER_PHASE);

        Entity aE = EntityUtils.player("Alice", UUID.randomUUID());
        Entity bE = EntityUtils.player("Bob", UUID.randomUUID());
        aE.set(Attributes.POOL, "20");
        aE.set(Attributes.MASTER_ACTIONS, "1");
        bE.set(Attributes.POOL, "20");
        bE.set(Attributes.MASTER_ACTIONS, "1");
        game.registerEntity(aE);
        game.registerEntity(bE);

        PlayerView alice = game.getView(aE.id(), PlayerView.class);
        PlayerView bob = game.getView(bE.id(), PlayerView.class);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());

        Entity avE = EntityUtils.card(aliceVampId, Region.READY, alice.id());
        avE.set(Attributes.BLOOD, "4");
        game.registerEntity(avE);

        Entity bvE = EntityUtils.card(bobVampId, Region.READY, bob.id());
        bvE.set(Attributes.BLOOD, "4");
        game.registerEntity(bvE);

        gv.setActivePlayer(alice.id());
        game.reconcile();
        return new TwoPlayerFixture(
                game,
                alice, alice.playerExternalId(),
                bob, bob.playerExternalId(),
                game.getView(avE.id()),
                game.getView(bvE.id()));
    }

    private static View addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        Entity card = EntityUtils.card(cardId, Region.HAND, owner.id());
        card.set(Attributes.INDEX, Integer.toString(index));
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static View addLocationInPlay(Game game, PlayerView owner, String cardId) {
        Entity card = EntityUtils.card(cardId, Region.IN_PLAY, owner.id());
        card.set(Attributes.INDEX, "0");
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static void drain(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void passAllCancel(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID priorityId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityId));
            drain(game);
        }
    }

    @Test
    void centralizedBackgroundCheckIncreasesWeaponCostByOnePoolUnlessContested() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View cbc = addLocationInPlay(f.game(), f.alice(), "100315");
        Card magnum = f.game().cards().byId("100001");

        CostModifier.CostContext bobCtx = new CostModifier.CostContext(
                f.game(), magnum, null, GameActionType.ACTION, f.bobVamp(), f.bob(), null, 0, 2, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(bobCtx).poolCost()).isEqualTo(3);

        cbc.set(Attributes.CONTESTED, true);
        assertThat(CardCostCalculator.effectiveCost(bobCtx).poolCost()).isEqualTo(2);
    }

    @Test
    void circulatorySystemOutletFeedsZeroBloodVampireAndCanBeStolen() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View cso = addLocationInPlay(f.game(), f.alice(), "102374");
        f.aliceVamp().set(Attributes.BLOOD, 0);

        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);

        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains("102374_2");

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102374_2").subjectId(f.alice().id()).providerId(cso.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Bob steals Circulatory System Outlet
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.CIRCULATORY_SYSTEM_STEAL)
                .subjectId(f.bobVamp().id()).providerId(cso.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());

        assertThat(cso.controllerId()).isEqualTo(f.bob().id());
    }

    @Test
    void communalHavenTempleLimitOneAndGrantsPlusOneInterceptForOwnSabbatTarget() {
        TwoPlayerFixture f = createFixture("200001", "200002"); // 200002 is Sabbat
        addLocationInPlay(f.game(), f.bob(), "100386");
        View secondTemple = addCardToHand(f.game(), f.bob(), "100386", 0);
        f.game().view().setActivePlayer(f.bob().id());
        assertThat(f.game().cards().byId("100386").gameActions(f.game()).findFirst().orElseThrow()
                .isUsable(f.game(), secondTemple, f.bob())).isFalse();

        // Bob controls a second Sabbat vampire that Alice targets with a directed action (bleed or diablerie)
        Entity bobTarget = EntityUtils.card("200002", Region.TORPOR, f.bob().id());
        f.game().registerEntity(bobTarget);
        f.game().view().setActivePlayer(f.alice().id());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        // Alice rescues bobTarget (directed at Bob's Sabbat vampire) -> Bob's Sabbat blocker gets +1 intercept
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.RESCUE).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobTarget.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
    }

    @Test
    void theLineReducesActionCardBloodCostDuringPayCost() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View line = addLocationInPlay(f.game(), f.alice(), "101110");
        Card govern = f.game().cards().byId("100845"); // Action, 1 blood cost
        View governCard = addCardToHand(f.game(), f.alice(), "100845", 0);

        f.aliceVamp().set(Attributes.BLOOD, 0);
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                f.game(), govern, governCard, GameActionType.ACTION, f.aliceVamp(), f.alice(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.canPayEffectiveCost(ctx)).isTrue();

        // Ally cannot use The Line
        Entity allyEntity = EntityUtils.card("101104", Region.READY, f.alice().id());
        f.game().registerEntity(allyEntity);
        View allyView = f.game().getView(allyEntity.id());
        CostModifier.CostContext allyCtx = new CostModifier.CostContext(
                f.game(), govern, governCard, GameActionType.ACTION, allyView, f.alice(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.canPayEffectiveCost(allyCtx)).isFalse();

        // Simulate PAY_COST window with Govern the Unaligned played by Alice's vampire
        Entity targetAction = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, f.alice().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.ACTING_PLAYER, f.alice().id())
                .attribute(Attributes.ACTING_MINION, f.aliceVamp().id())
                .attribute(Attributes.ACTION_DEFINITION_ID, "100845")
                .build();
        f.game().registerEntity(targetAction);
        Entity payCost = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, f.alice().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "1")
                .attribute(Attributes.POOL_COST_REMAINING, "0")
                .attribute(Attributes.COST_PAYING_PLAYER, f.alice().id())
                .attribute(Attributes.COST_PAYING_MINION, f.aliceVamp().id())
                .attribute(Attributes.COST_TARGET_ACTION, targetAction.id())
                .attribute(Attributes.COST_SOURCE_CARD, governCard.id())
                .build();
        f.game().registerEntity(payCost);
        f.game().view().set(Attributes.GAME_ACTION, payCost.id());
        f.game().view().setWindow(GameWindow.PAY_COST);
        f.game().reconcile();

        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.THE_LINE_PAY_BLOOD);

        // If the paying minion is an ally instead of a vampire, The Line is NOT usable
        payCost.set(Attributes.COST_PAYING_MINION, allyView.id().toString());
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.THE_LINE_PAY_BLOOD);

        // Restore vampire and use The Line
        payCost.set(Attributes.COST_PAYING_MINION, f.aliceVamp().id().toString());

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.THE_LINE_PAY_BLOOD)
                .subjectId(f.alice().id()).providerId(line.id()).build());
        drain(f.game());

        assertThat(line.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().views().noneMatch(v -> payCost.id().equals(v.id()))).isTrue();
    }

    @Test
    void theShardLondonReducesPoolCostByTwoWhenControllingEdge() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View shard = addLocationInPlay(f.game(), f.alice(), "102244");
        View parthenon = addCardToHand(f.game(), f.alice(), "101355", 0); // 2 pool

        Entity payCost = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, f.alice().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "0")
                .attribute(Attributes.POOL_COST_REMAINING, "2")
                .attribute(Attributes.COST_PAYING_PLAYER, f.alice().id())
                .attribute(Attributes.COST_SOURCE_CARD, parthenon.id())
                .build();
        f.game().registerEntity(payCost);
        f.game().view().set(Attributes.GAME_ACTION, payCost.id());
        f.game().view().setWindow(GameWindow.PAY_COST);
        f.game().reconcile();

        // Without Edge -> NOT usable
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.THE_SHARD_PAY_POOL);

        // Give Alice the Edge -> usable when playing a card from hand, NOT for an in-play permanent's ability
        f.game().view().setEdgeHolder(f.alice().id());
        parthenon.moveTo(Region.IN_PLAY);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.THE_SHARD_PAY_POOL);

        parthenon.moveTo(Region.HAND);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.THE_SHARD_PAY_POOL);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.THE_SHARD_PAY_POOL)
                .subjectId(f.alice().id()).providerId(shard.id()).build());
        drain(f.game());

        assertThat(shard.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().views().noneMatch(v -> payCost.id().equals(v.id()))).isTrue();
    }

    @Test
    void storageAnnexStoresCardOutOfPlayAndExchangesWithHand() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View annex = addCardToHand(f.game(), f.alice(), "101877", 0);
        View cardA = addCardToHand(f.game(), f.alice(), "101104", 1);
        View cardB = addCardToHand(f.game(), f.alice(), "101355", 2);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("101877").subjectId(annex.id()).providerId(annex.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(cardA.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(annex.isInPlay()).isTrue();
        assertThat(cardA.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(cardA.attachedToId()).contains(annex.id());

        // Exchange cardB from hand with stored cardA
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.STORAGE_ANNEX_EXCHANGE)
                .subjectId(f.alice().id()).providerId(annex.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(cardB.id().toString()).build());
        drain(f.game());

        assertThat(cardA.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(cardB.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(cardB.attachedToId()).contains(annex.id());
        assertThat(annex.optionalBoolean(Attributes.STORAGE_ANNEX_USED_THIS_TURN, false)).isTrue();

        // Cannot exchange a second time in the same master phase
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.STORAGE_ANNEX_EXCHANGE);

        // Next unlock phase clears the per-turn flag so exchange is usable again in the next master phase
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setPhase(Phase.MASTER);
        drain(f.game());
        f.game().view().setWindow(GameWindow.MASTER_PHASE);
        assertThat(annex.optionalBoolean(Attributes.STORAGE_ANNEX_USED_THIS_TURN, false)).isFalse();
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.STORAGE_ANNEX_EXCHANGE);
    }

    @Test
    void threestarCabCompanyAddsBloodInMasterAndMovesToPoolOrVampireInUnlock() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        f.aliceVamp().set(Attributes.BLOOD, 1);
        View cab = addLocationInPlay(f.game(), f.alice(), "101980");

        // Master phase -> add 1 blood to Threestar Cab Company
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.THREESTAR_ADD_BLOOD)
                .subjectId(f.alice().id()).providerId(cab.id()).build());
        drain(f.game());
        assertThat(cab.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Unlock phase -> move 1 blood to vampire (1 -> 2)
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.THREESTAR_TO_VAMPIRE)
                .subjectId(f.alice().id()).providerId(cab.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        assertThat(cab.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(cab.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(cab.optionalInteger(Attributes.HUNTING_GROUND_USED, 0)).isEqualTo(1);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Even if unlocked in the same unlock phase, HUNTING_GROUND_USED prevents reuse on THREESTAR_TO_VAMPIRE
        cab.set(Attributes.LOCKED, false);
        cab.set(Attributes.BLOOD, 1);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.THREESTAR_TO_VAMPIRE)
                .contains(StandardGameActions.THREESTAR_TO_POOL);

        // Move to pool in unlock phase (locks again)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.THREESTAR_TO_POOL)
                .subjectId(f.alice().id()).providerId(cab.id()).build());
        drain(f.game());
        assertThat(cab.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(cab.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.alice().pool()).isEqualTo(21);
    }

    @Test
    void weepingStoneGrantsHandSizeFeedsBlackHandAndCanBeBurnedByBanuHaqim() {
        // 200129 is Aredhel (G4, Black Hand), 200065 is Amaravati (G4, Banu Haqim)
        TwoPlayerFixture f = createFixture("200129", "200065");
        f.alice().set(Attributes.HAND_SIZE, 7);
        f.aliceVamp().set(Attributes.BLOOD, 1);
        View stone = addLocationInPlay(f.game(), f.alice(), "102167");
        f.alice().attachView(stone);
        f.game().reconcile();

        assertThat(f.alice().handSize()).isEqualTo(8);

        // Unlock phase -> gain 1 blood on Black Hand vampire once
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.WEEPING_STONE_GAIN_BLOOD)
                .subjectId(f.alice().id()).providerId(stone.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Bob's Banu Haqim burns Weeping Stone for 1 pool
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.WEEPING_STONE_BURN)
                .subjectId(f.bobVamp().id()).providerId(stone.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());

        assertThat(f.bob().pool()).isEqualTo(19);
        assertThat(stone.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }
}
