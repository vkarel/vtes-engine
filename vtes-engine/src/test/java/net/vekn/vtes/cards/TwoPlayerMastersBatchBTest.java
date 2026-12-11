package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end tests for Batch B of the 2-Player allowed Master Location cards.
 */
class TwoPlayerMastersBatchBTest {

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
                "100001", // .44 Magnum (Equipment, 2 pool)
                "100845", // Govern the Unaligned (Action, 1 blood)
                "101056", // Kine Resources Contested (Political Action)
                "101341", // Oxford University, England
                "101552", // Ravnos Cache
                "101553", // Ravnos Carnival
                "101662", // The Rumor Mill, Tabloid Newspaper
                "102152", // Wasserschloss Anif, Austria
                "102293", // Bone Shambler (Zombie Ally)
                "102301", // Powerbase: Munich
                "102313", // Cursed Abattoir
                "102354", // Fleshforge Chamber
                "102360", // Szlachta Assistant (Ghoul Retainer)
                "200001",
                "200002",
                "200015", // Ravnos
                "201623", // Tremere
                "201634", // Malkavian
                "201635", // Brujah
                "201664", // Tzimisce
                "201725", // Hecata (obl, Independent)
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

        Entity aliceEntity = EntityUtils.player("Alice", UUID.randomUUID());
        Entity bobEntity = EntityUtils.player("Bob", UUID.randomUUID());
        game.registerEntity(aliceEntity);
        game.registerEntity(bobEntity);

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.POOL, 20);
        bob.set(Attributes.POOL, 20);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        bob.set(Attributes.MASTER_ACTIONS, 1);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());
        gv.setActivePlayer(alice.id());

        Entity aliceVampEntity = EntityUtils.card(aliceVampId, Region.READY, alice.id());
        aliceVampEntity.set(Attributes.BLOOD, "4");
        Entity bobVampEntity = EntityUtils.card(bobVampId, Region.READY, bob.id());
        bobVampEntity.set(Attributes.BLOOD, "4");
        game.registerEntity(aliceVampEntity);
        game.registerEntity(bobVampEntity);

        game.reconcile();
        return new TwoPlayerFixture(
                game,
                alice,
                alice.playerExternalId(),
                bob,
                bob.playerExternalId(),
                game.getView(aliceVampEntity.id()),
                game.getView(bobVampEntity.id()));
    }

    private View addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        Entity entity = EntityUtils.card(cardId, Region.HAND, owner.id());
        entity.set(Attributes.INDEX, String.valueOf(index));
        game.registerEntity(entity);
        owner.reconcile();
        return game.getView(entity.id());
    }

    private View addPermanentInPlay(Game game, PlayerView owner, String cardId) {
        Entity entity = EntityUtils.card(cardId, Region.IN_PLAY, owner.id());
        entity.set(Attributes.LOCKED, "false");
        game.registerEntity(entity);
        owner.attachView(game.getView(entity.id()));
        game.reconcile();
        return game.getView(entity.id());
    }

    private void drain(Game game) {
        int guard = 0;
        while (game.handleEvent() && guard++ < 50) {
            // drain
        }
    }

    private void passAllCancel(Game game) {
        int guard = 0;
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(prio));
            drain(game);
        }
    }

    @Test
    void oxfordUniversityLocksAndBurnsXPoolForTwoXVotesInPolling() {
        TwoPlayerFixture f = createFixture("201635", "200002"); // Brujah
        View oxford = addPermanentInPlay(f.game(), f.alice(), "101341");

        // Simulate referendum in polling step
        Entity actionEnt = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, f.game().id())
                .attribute(Attributes.CONTROLLER, f.game().id())
                .attribute(Attributes.ACTING_PLAYER, f.alice().id())
                .attribute(Attributes.ACTING_MINION, f.aliceVamp().id())
                .attribute(Attributes.ACTION_DEFINITION_ID, "101056")
                .build();
        f.game().registerEntity(actionEnt);
        Entity refEnt = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.REFERENDUM)
                .attribute(Attributes.OWNER, f.game().id())
                .attribute(Attributes.CONTROLLER, f.game().id())
                .attribute(Attributes.ACTION, actionEnt.id())
                .attribute(Attributes.REFERENDUM_DEFINITION_ID, "101056")
                .attribute(Attributes.ACTING_PLAYER, f.alice().id())
                .build();
        f.game().registerEntity(refEnt);
        f.game().view().set(Attributes.CURRENT_ACTION, actionEnt.id());
        f.game().view().set(Attributes.CURRENT_REFERENDUM, refEnt.id());
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.REFERENDUM_POLLING);
        f.game().reconcile();

        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        assertThat(ref.totalVotesForPlayer(f.alice())).isZero();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.OXFORD_UNIVERSITY_VOTES)
                .subjectId(f.alice().id()).providerId(oxford.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.AMOUNT).value("3").build());
        drain(f.game());

        assertThat(oxford.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.alice().pool()).isEqualTo(17);
        assertThat(ref.totalVotesForPlayer(f.alice())).isEqualTo(6);
    }

    @Test
    void ravnosCacheAddsTwoCountersForOnePoolAndPaysEquipmentCost() {
        TwoPlayerFixture f = createFixture("200015", "200002"); // Ravnos
        View cache = addPermanentInPlay(f.game(), f.alice(), "101552");

        // Master phase: pay 1 pool -> +2 counters (once per turn)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.RAVNOS_CACHE_ADD_COUNTERS)
                .subjectId(f.alice().id()).providerId(cache.id()).build());
        drain(f.game());

        assertThat(f.alice().pool()).isEqualTo(19);
        assertThat(cache.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(f.alice().usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain(StandardGameActions.RAVNOS_CACHE_ADD_COUNTERS);

        // Equip .44 Magnum (2 pool) -> pay 2 counters from Ravnos Cache during PAY_COST
        View magnum = addCardToHand(f.game(), f.alice(), "100001", 0);
        Entity targetAction = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, f.alice().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.ACTING_PLAYER, f.alice().id())
                .attribute(Attributes.ACTING_MINION, f.aliceVamp().id())
                .attribute(Attributes.ACTION_DEFINITION_ID, "100001")
                .build();
        f.game().registerEntity(targetAction);
        Entity payCost = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, f.alice().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "0")
                .attribute(Attributes.POOL_COST_REMAINING, "2")
                .attribute(Attributes.COST_PAYING_PLAYER, f.alice().id())
                .attribute(Attributes.COST_PAYING_MINION, f.aliceVamp().id())
                .attribute(Attributes.COST_TARGET_ACTION, targetAction.id())
                .attribute(Attributes.COST_SOURCE_CARD, magnum.id())
                .build();
        f.game().registerEntity(payCost);
        f.game().view().set(Attributes.GAME_ACTION, payCost.id());
        f.game().view().setWindow(GameWindow.PAY_COST);
        f.game().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.RAVNOS_CACHE_PAY_POOL)
                .subjectId(f.alice().id()).providerId(cache.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.AMOUNT).value("2").build());
        drain(f.game());

        assertThat(cache.isInPlay()).isTrue();
        assertThat(cache.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(cache.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(f.alice().pool()).isEqualTo(19);
    }

    @Test
    void ravnosCarnivalEntersWithRavnosCountPaysActionBloodAndBurnsAtZero() {
        TwoPlayerFixture f = createFixture("200015", "200002"); // 1 Ravnos
        View carnival = addCardToHand(f.game(), f.alice(), "101553", 0);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("101553").subjectId(carnival.id()).providerId(carnival.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(carnival.isInPlay()).isTrue();
        assertThat(f.alice().pool()).isEqualTo(19);
        assertThat(carnival.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Pay 1 blood cost of Govern the Unaligned (100845) with Ravnos Carnival -> burns at 0 counters
        View govern = addCardToHand(f.game(), f.alice(), "100845", 0);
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
                .attribute(Attributes.COST_SOURCE_CARD, govern.id())
                .build();
        f.game().registerEntity(payCost);
        f.game().view().set(Attributes.GAME_ACTION, payCost.id());
        f.game().view().setWindow(GameWindow.PAY_COST);
        f.game().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.RAVNOS_CARNIVAL_PAY_BLOOD)
                .subjectId(f.alice().id()).providerId(carnival.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.AMOUNT).value("1").build());
        drain(f.game());

        assertThat(carnival.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void rumorMillLocksToChooseVampireWhoBurnsOneBloodForIntercept() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View rumorMill = addPermanentInPlay(f.game(), f.bob(), "101662");
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.aliceVamp().set(Attributes.STEALTH, 1);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        // Bob locks Rumor Mill choosing bobVamp
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.RUMOR_MILL_CHOOSE)
                .subjectId(f.bob().id()).providerId(rumorMill.id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());

        assertThat(rumorMill.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Bob's chosen vampire burns 1 blood for +1 intercept (Bob holds impulse in BLOCK_ATTEMPT)
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.RUMOR_MILL_INTERCEPT)
                .subjectId(f.bobVamp().id()).providerId(rumorMill.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
    }

    @Test
    void wasserschlossStoresBloodTransfersToUncontrolledAndMalkaviansGetStealthToBurn() {
        TwoPlayerFixture f = createFixture("201623", "201634"); // Alice Tremere, Bob Malkavian
        View wasserschloss = addPermanentInPlay(f.game(), f.alice(), "102152");
        Entity uncTremere = EntityUtils.card("201623", Region.UNCONTROLLED, f.alice().id());
        uncTremere.set(Attributes.BLOOD, "1");
        f.game().registerEntity(uncTremere);
        f.game().reconcile();

        // Master phase: move 1 blood from ready Tremere to Wasserschloss
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.WASSERSCHLOSS_ADD_BLOOD)
                .subjectId(f.alice().id()).providerId(wasserschloss.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(wasserschloss.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Influence phase: lock to move counters to uncontrolled Tremere
        f.game().view().setPhase(Phase.INFLUENCE);
        f.game().view().setWindow(GameWindow.INFLUENCE_PHASE);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.WASSERSCHLOSS_TO_UNCONTROLLED)
                .subjectId(f.alice().id()).providerId(wasserschloss.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(uncTremere.id().toString()).build());
        drain(f.game());

        assertThat(wasserschloss.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(wasserschloss.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(f.game().getView(uncTremere.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // Bob's Malkavian gets +1 stealth on burn action
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.WASSERSCHLOSS_BURN)
                .subjectId(f.bobVamp().id()).providerId(wasserschloss.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView burnAction = f.game().view().currentAction().orElseThrow();
        assertThat(burnAction.stealth()).isEqualTo(1);
    }

    @Test
    void powerbaseMunichMovesBloodWithOblivionAndIndependentCanBurnForOneBlood() {
        // 201725 is Hecata (obl, Independent)
        TwoPlayerFixture f = createFixture("201725", "201725");
        View munich = addPermanentInPlay(f.game(), f.alice(), "102301");

        // Move 1 blood from Oblivion vampire to pool (4 -> 3 blood, 20 -> 21 pool)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.POWERBASE_MUNICH_TO_POOL)
                .subjectId(f.alice().id()).providerId(munich.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.alice().pool()).isEqualTo(21);
        assertThat(munich.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Unlock and move 1 pool to ready Oblivion vampire (21 -> 20 pool, 3 -> 4 blood)
        munich.set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.POWERBASE_MUNICH_TO_VAMPIRE)
                .subjectId(f.alice().id()).providerId(munich.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        assertThat(f.alice().pool()).isEqualTo(20);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Bob's Independent vampire burns Powerbase: Munich for 1 blood
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.POWERBASE_MUNICH_BURN)
                .subjectId(f.bobVamp().id()).providerId(munich.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        while (f.game().view().currentAction().isPresent()) {
            UUID imp = f.game().view().currentAction().orElseThrow().impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }

        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(munich.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void cursedAbattoirGainsCounterWhenZombieBurnsAndBoostsZombieBleed() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View abattoir = addPermanentInPlay(f.game(), f.alice(), "102313");

        Entity zombie1 = EntityUtils.card("102293", Region.READY, f.alice().id());
        Entity zombie2 = EntityUtils.card("102293", Region.READY, f.alice().id());
        f.game().registerEntity(zombie1);
        f.game().registerEntity(zombie2);
        f.game().reconcile();

        // Burn zombie1 -> Cursed Abattoir gains 1 counter
        f.game().queue().push(Events.changeMinionRegion(zombie1.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        drain(f.game());
        assertThat(abattoir.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Zombie2 bleeds and uses Cursed Abattoir for +1 bleed (stays in play at 0 counters)
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(zombie2.id()).build());
        drain(f.game());

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CURSED_ABATTOIR_BLEED)
                .subjectId(zombie2.id()).providerId(abattoir.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(abattoir.isInPlay()).isTrue();
        assertThat(abattoir.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(2);
    }

    @Test
    void fleshforgeChamberStoresGhoulFromHandAndTzimisceCanPlayIt() {
        TwoPlayerFixture f = createFixture("201664", "200002"); // Tzimisce
        View chamber = addPermanentInPlay(f.game(), f.alice(), "102354");
        View szlachta = addCardToHand(f.game(), f.alice(), "102360", 0);

        // Master phase: store Szlachta Assistant on Fleshforge Chamber
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.FLESHFORGE_STORE)
                .subjectId(f.alice().id()).providerId(chamber.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(szlachta.id().toString()).build());
        drain(f.game());

        assertThat(szlachta.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(szlachta.attachedToId()).contains(chamber.id());

        // Minion phase: Tzimisce can use Szlachta Assistant from Fleshforge Chamber, non-Tzimisce cannot
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        GameActionDefinition szlachtaDef = f.game().cards().byId("102360").gameActions(f.game()).findFirst().orElseThrow();
        assertThat(szlachtaDef.isUsable(f.game(), szlachta, f.aliceVamp())).isTrue();

        Entity nonTzimisce = EntityUtils.card("200001", Region.READY, f.alice().id());
        f.game().registerEntity(nonTzimisce);
        assertThat(szlachtaDef.isUsable(f.game(), szlachta, f.game().getView(nonTzimisce.id()))).isFalse();
    }
}
