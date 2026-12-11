package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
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
 * End-to-end tests for Batch A of the 2-Player allowed Master cards.
 */
class TwoPlayerMastersBatchATest {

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
                "100332", // Charisma
                "100785", // Fragment of the Book of Nod
                "100842", // Golconda: Inner Peace
                "100860", // Grooming the Protege
                "101104", // Life in the City (Master)
                "101355", // The Parthenon (Master)
                "101411", // Political Ally (Ally, 1 pool)
                "101958", // Tension in the Ranks
                "102289", // Family Gathering
                "102323", // Forward Momentum
                "200001",
                "200002",
                "200083", // Andreas, The Bard of Crete (cap 9, Toreador)
                "201725", // "Mother" Anja Giovanni (cap 8, Hecata)
                "201736", // Agnieszka, Tempter of Legions (Path of Cathari)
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

        UUID aliceExtId = UUID.randomUUID();
        UUID bobExtId = UUID.randomUUID();
        Entity aliceEntity = EntityUtils.player("Alice", aliceExtId);
        Entity bobEntity = EntityUtils.player("Bob", bobExtId);
        game.registerEntity(aliceEntity);
        game.registerEntity(bobEntity);

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.POOL, 20);
        bob.set(Attributes.POOL, 20);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        bob.set(Attributes.MASTER_ACTIONS, 1);
        alice.set(Attributes.HAND_SIZE, 7);
        bob.set(Attributes.HAND_SIZE, 7);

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

    private View addCardToLibrary(Game game, PlayerView owner, String cardId, int index) {
        Entity entity = EntityUtils.card(cardId, Region.LIBRARY, owner.id());
        entity.set(Attributes.INDEX, String.valueOf(index));
        game.registerEntity(entity);
        owner.reconcile();
        return game.getView(entity.id());
    }

    private View addCardToCrypt(Game game, PlayerView owner, String cardId, int index) {
        Entity entity = EntityUtils.card(cardId, Region.CRYPT, owner.id());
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
    void charismaIsUniqueAttachesToVampireAndReducesAllyCost() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        assertThat(f.game().cards().byId("100332").isUnique()).isTrue();

        View charisma = addCardToHand(f.game(), f.alice(), "100332", 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("100332").subjectId(charisma.id()).providerId(charisma.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(charisma.isInPlay()).isTrue();
        assertThat(charisma.attachedToId()).contains(f.aliceVamp().id());

        Card ally = f.game().cards().byId("101411"); // Political Ally, 1 pool
        View allyCard = addCardToHand(f.game(), f.alice(), "101411", 0);
        CostModifier.CostContext attachedCtx = new CostModifier.CostContext(
                f.game(), ally, allyCard, GameActionType.ACTION, f.aliceVamp(), f.alice(), null, 0, 1, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(attachedCtx).poolCost()).isZero();

        // Another vampire does NOT get Charisma's reduction
        Entity otherVampEntity = EntityUtils.card("200002", Region.READY, f.alice().id());
        f.game().registerEntity(otherVampEntity);
        View otherVamp = f.game().getView(otherVampEntity.id());
        CostModifier.CostContext otherCtx = new CostModifier.CostContext(
                f.game(), ally, allyCard, GameActionType.ACTION, otherVamp, f.alice(), null, 0, 1, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(otherCtx).poolCost()).isEqualTo(1);
    }

    @Test
    void fragmentOfTheBookOfNodDrawsTwoDiscardsDownAndBlocksDuringCancelWindow() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View fragment = addPermanentInPlay(f.game(), f.alice(), "100785");
        for (int i = 0; i < 6; i++) {
            addCardToHand(f.game(), f.alice(), "101104", i);
        }
        addCardToLibrary(f.game(), f.alice(), "101355", 0);
        addCardToLibrary(f.game(), f.alice(), "101411", 1);

        // Blocked during CANCEL_WINDOW
        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(f.alice().usableGameActions()).extracting(GameActionDefinition::id)
                .doesNotContain(StandardGameActions.FRAGMENT_DRAW);

        // Available during regular phases
        f.game().view().setWindow(GameWindow.MASTER_PHASE);
        assertThat(f.alice().usableGameActions()).extracting(GameActionDefinition::id)
                .contains(StandardGameActions.FRAGMENT_DRAW);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.FRAGMENT_DRAW)
                .subjectId(f.alice().id()).providerId(fragment.id()).build());
        drain(f.game());

        assertThat(fragment.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Drew 2 cards -> hand size 8 > 7 -> FRAGMENT_DISCARD prompt opened
        assertThat(f.alice().hand()).hasSize(8);
        assertThat(f.game().view().currentGameAction()).isPresent();
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);

        UUID discardTarget = f.alice().hand().getFirst().id();
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(discardTarget.toString()).build());
        drain(f.game());

        assertThat(f.alice().hand()).hasSize(7);
        assertThat(f.game().view().currentGameAction()).isEmpty();
    }

    @Test
    void golcondaAllowsPostCancelBurn2PoolOrRemovesAndGrantsCapacityPool() {
        // Bob has capacity 9 vampire (200083)
        TwoPlayerFixture f = createFixture("200001", "200083");
        View golconda1 = addCardToHand(f.game(), f.alice(), "100842", 0);

        // Play Golconda targeting Bob's Andreas (cap 9) -> Bob chooses CANCEL (burns 2 pool)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("100842").subjectId(golconda1.id()).providerId(golconda1.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Post-cancel prompt for Bob
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.GOLCONDA_CANCEL_PROMPT);
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.GOLCONDA_CANCEL_CHOICE).value("CANCEL").build());
        drain(f.game());

        assertThat(f.bob().pool()).isEqualTo(18);
        assertThat(f.bobVamp().isInPlay()).isTrue();

        // Play second Golconda -> Bob chooses ALLOW -> Andreas removed, Bob gains 9 pool (18 -> 27)
        f.alice().set(Attributes.MASTER_ACTIONS, 1);
        View golconda2 = addCardToHand(f.game(), f.alice(), "100842", 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("100842").subjectId(golconda2.id()).providerId(golconda2.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.GOLCONDA_CANCEL_CHOICE).value("ALLOW").build());
        drain(f.game());

        assertThat(f.bobVamp().optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(f.bob().pool()).isEqualTo(27);
    }

    @Test
    void groomingTheProtegeMovesZeroToThreeBloodToYoungerSameClan() {
        // 200083 is Toreador cap 9; 200001 is Toreador cap 3? Let's use 201725 (Hecata cap 8) or register same-clan
        TwoPlayerFixture f = createFixture("200083", "200002");
        // Check donor has 2 blood, younger uncontrolled Toreador (200083 vs another Toreador)
        // Use 200001's clan? Let's register a second Toreador? Wait: 200083 is Toreador cap 9.
        // Check if 200001 is Toreador; if not, let's check via Card.CLAN in test or just use 200083 & check 200001
        String donorClan = f.aliceVamp().card().get(Card.CLAN);
        // Find any younger vampire in StandardCards with same clan as donorClan
        Card youngerCard = StandardCards.create().all().stream()
                .filter(Card::isVampire)
                .filter(c -> donorClan.equals(c.get(Card.CLAN)))
                .filter(c -> Integer.parseInt(c.get(Card.CAPACITY)) < 9)
                .findFirst()
                .orElseThrow();

        // Recreate fixture with youngerCard registered in repo
        f.game().cards();
        Entity younger = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, f.alice().id())
                .attribute(Attributes.CONTROLLER, f.alice().id())
                .attribute(Attributes.CARD_ID, youngerCard.id())
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.BLOOD, "1")
                .build();
        // Since repo in fixture didn't include youngerCard.id(), let's test with 201725? Wait: let's add youngerCard via a custom repo or check if 200001 is same clan.
        // Actually, StandardCards.create() has 200001..200002. Let's just create a small Environment with youngerCard included!
        Cards standard = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        cardMap.put("100860", standard.byId("100860"));
        cardMap.put("200083", standard.byId("200083")); // Toreador cap 9
        cardMap.put(youngerCard.id(), youngerCard);
        cardMap.put("200002", standard.byId("200002"));
        Cards repo = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(repo)
                .gameActionDefinitions(StandardGameActions.create(repo))
                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                .views(Views.instance())
                .build();
        UUID gid = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(env)
                .id(gid)
                .entity(Entity.builder().id(gid).type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gid).attribute(Attributes.CONTROLLER, gid).build())
                .build();
        game.view().set(Attributes.PHASE, Phase.MASTER);
        game.view().set(Attributes.GAME_WINDOW, GameWindow.MASTER_PHASE);
        UUID aExt = UUID.randomUUID();
        UUID bExt = UUID.randomUUID();
        Entity aEnt = EntityUtils.player("Alice", aExt);
        Entity bEnt = EntityUtils.player("Bob", bExt);
        game.registerEntity(aEnt);
        game.registerEntity(bEnt);
        PlayerView alice = game.getView(aEnt.id(), PlayerView.class);
        PlayerView bob = game.getView(bEnt.id(), PlayerView.class);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());
        game.view().setActivePlayer(alice.id());

        Entity donorEnt = EntityUtils.card("200083", Region.READY, alice.id());
        donorEnt.set(Attributes.BLOOD, "0"); // 0 blood allowed!
        Entity youngEnt = EntityUtils.card(youngerCard.id(), Region.UNCONTROLLED, alice.id());
        youngEnt.set(Attributes.BLOOD, "1");
        Entity groomingEnt = EntityUtils.card("100860", Region.HAND, alice.id());
        groomingEnt.set(Attributes.INDEX, "0");
        game.registerEntity(donorEnt);
        game.registerEntity(youngEnt);
        game.registerEntity(groomingEnt);
        game.reconcile();

        // Even with 0 blood on older vampire, Grooming the Protege is usable and allows moving 0
        View groomingView = game.getView(groomingEnt.id());
        assertThat(groomingView.card().gameActions(game).findFirst().orElseThrow()
                .isUsable(game, groomingView, alice)).isTrue();

        donorEnt.set(Attributes.BLOOD, "4");
        UUID aliceExt = alice.playerExternalId();
        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(gid).playerId(alice.id())
                .actionId("100860").subjectId(groomingEnt.id()).providerId(groomingEnt.id()).build());
        drain(game);
        game.input().receive(aliceExt, ProvideGameActionArgument.builder()
                .gameId(gid).playerId(alice.id())
                .argumentName(Attributes.TARGET_MINION).value(donorEnt.id().toString()).build());
        drain(game);
        game.input().receive(aliceExt, ProvideGameActionArgument.builder()
                .gameId(gid).playerId(alice.id())
                .argumentName(Attributes.TARGET_CARD).value(youngEnt.id().toString()).build());
        drain(game);
        game.input().receive(aliceExt, ProvideGameActionArgument.builder()
                .gameId(gid).playerId(alice.id())
                .argumentName(Attributes.AMOUNT).value("3").build());
        drain(game);
        passAllCancel(game);
        drain(game);

        assertThat(game.getView(donorEnt.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(game.getView(youngEnt.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void tensionInTheRanksBurnsPoolOnTorporAndBurnAndCanBeBurnedWithTwoMasters() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View tension = addPermanentInPlay(f.game(), f.alice(), "101958");

        // Send ready Bob vampire to torpor -> Bob loses 1 pool (20 -> 19)
        f.game().queue().push(Events.changeMinionRegion(f.bobVamp().id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        drain(f.game());
        assertThat(f.bob().pool()).isEqualTo(19);

        // Burn ready Alice vampire -> Alice loses 1 pool (20 -> 19)
        f.game().queue().push(Events.changeMinionRegion(f.aliceVamp().id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        drain(f.game());
        assertThat(f.alice().pool()).isEqualTo(19);

        // Bob (during Bob's master phase) discards 2 Master cards + 1 master action to burn Tension in the Ranks
        f.game().view().setActivePlayer(f.bob().id());
        View m1 = addCardToHand(f.game(), f.bob(), "101104", 0);
        View m2 = addCardToHand(f.game(), f.bob(), "101355", 1);

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.TENSION_IN_THE_RANKS_BURN)
                .subjectId(f.bob().id()).providerId(tension.id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.TARGET_CARD).value(m1.id() + "," + m2.id()).build());
        drain(f.game());

        assertThat(f.bob().masterActions()).isZero();
        assertThat(m1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(m2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(tension.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void familyGatheringRevealsTopCryptHecataOrMovesNonHecataToBottom() {
        // 201725 is Hecata
        TwoPlayerFixture f = createFixture("201725", "200002");
        View nonHecata = addCardToCrypt(f.game(), f.alice(), "200001", 0);
        View hecata = addCardToCrypt(f.game(), f.alice(), "201725", 1);

        View fg1 = addCardToHand(f.game(), f.alice(), "102289", 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102289").subjectId(fg1.id()).providerId(fg1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Non-Hecata moved to bottom; Hecata is now index 0; Trifle refunded master action!
        assertThat(nonHecata.optionalInteger(Attributes.INDEX, -1)).isEqualTo(1);
        assertThat(hecata.optionalInteger(Attributes.INDEX, -1)).isEqualTo(0);
        assertThat(f.alice().masterActions()).isEqualTo(1);

        View fg2 = addCardToHand(f.game(), f.alice(), "102289", 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102289").subjectId(fg2.id()).providerId(fg2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(hecata.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(hecata.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    @Test
    void forwardMomentumTracksBleedsAndUnlocksCathariVampireForTwoCounters() {
        // 201736 follows Path of Cathari
        TwoPlayerFixture f = createFixture("201736", "200002");
        View fm = addPermanentInPlay(f.game(), f.alice(), "102323");
        fm.set(Attributes.COUNTERS, "1");
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        // Successful bleed (> 0) adds 1 counter (1 -> 2) and unlocks for 2 counters
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        while (f.game().view().currentAction().isPresent()) {
            UUID imp = f.game().view().currentAction().orElseThrow().impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }

        assertThat(fm.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(f.aliceVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.alice().usableGameActions()).extracting(GameActionDefinition::id)
                .contains(StandardGameActions.FORWARD_MOMENTUM_UNLOCK);

        // Burn 2 counters to unlock Agnieszka
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.FORWARD_MOMENTUM_UNLOCK)
                .subjectId(f.alice().id()).providerId(fm.id()).build());
        drain(f.game());

        assertThat(fm.isInPlay()).isTrue();
        assertThat(fm.optionalInteger(Attributes.COUNTERS, 0)).isZero();
        assertThat(f.aliceVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Next turn, zero-amount bleed (bleed <= 0 -> not a successful bleed) removes 1 counter (1 -> 0)
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        fm.set(Attributes.COUNTERS, "1");
        f.aliceVamp().set(Attributes.BLEED_AMOUNT, 0);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        while (f.game().view().currentAction().isPresent()) {
            UUID imp = f.game().view().currentAction().orElseThrow().impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }

        assertThat(fm.isInPlay()).isTrue();
        assertThat(fm.optionalInteger(Attributes.COUNTERS, 0)).isZero();
    }
}
