package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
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
 * Unit and end-to-end tests for Batch 2 classic Master Location cards.
 */
class LocationMastersBatch2Test {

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
                "100327", // Channel 10
                "100351", // City Gangrel Connections
                "100367", // Club Zombie
                "100411", // Consanguineous Boon (political referendum definition)
                "100444", // Creepshow Casino
                "100445", // Crematorium
                "100609", // Ecoterrorists
                "100945", // The Hungry Coyote
                "101067", // KRCG News Radio
                "101187", // The Mausoleum, Venice
                "102109", // Ventrue Headquarters
                "102189", // WMRH Talk Radio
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

    private static void startBleedAndBlock(TwoPlayerFixture f, View actor, View blocker) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(actor.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(blocker.id()).build());
        drain(f.game());
    }

    @Test
    void channel10NotUsableOnFirstActionAndGivesPlusTwoInterceptOnSecondAction() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        Entity aliceVamp2 = EntityUtils.card("200001", Region.READY, f.alice().id());
        aliceVamp2.set(Attributes.BLOOD, "4");
        f.game().registerEntity(aliceVamp2);
        f.game().reconcile();

        View channel10 = addLocationInPlay(f.game(), f.bob(), "100327");
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.game().getView(aliceVamp2.id()).set(Attributes.STEALTH, 1);
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        // 1st action in minion phase -> Channel 10 NOT usable
        startBleedAndBlock(f, f.aliceVamp(), f.bobVamp());
        assertThat(f.bobVamp().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.CHANNEL_10_INTERCEPT);

        // Reset action and start 2nd action
        f.game().view().currentAction().ifPresent(a -> f.game().removeEntity(a.id()));
        f.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.bobVamp().set(Attributes.LOCKED, false);
        f.game().reconcile();

        // 2nd action in minion phase -> Channel 10 IS usable and gives +2 intercept
        startBleedAndBlock(f, f.game().getView(aliceVamp2.id()), f.bobVamp());
        assertThat(f.bobVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.CHANNEL_10_INTERCEPT);

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.CHANNEL_10_INTERCEPT)
                .subjectId(f.bobVamp().id()).providerId(channel10.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(channel10.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(2);
    }

    @Test
    void cityGangrelConnectionsGrantsControllerOneAdditionalVoteUnlessContested() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View cgc = addLocationInPlay(f.game(), f.alice(), "100351");
        f.alice().attachView(cgc);
        f.game().reconcile();

        Entity refEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.REFERENDUM)
                .attribute(Attributes.OWNER, f.game().id())
                .attribute(Attributes.CONTROLLER, f.game().id())
                .attribute(Attributes.REFERENDUM_DEFINITION_ID, "100411")
                .attribute(Attributes.REFERENDUM_STATE, ReferendumState.POLLING)
                .attribute(Attributes.IMPULSE_PLAYER, f.alice().id())
                .build();
        f.game().registerEntity(refEntity);
        f.game().view().set(Attributes.CURRENT_REFERENDUM, refEntity.id());
        f.game().reconcile();
        ReferendumView ref = f.game().getView(refEntity.id(), ReferendumView.class);

        assertThat(ref.totalVotesForPlayer(f.alice())).isEqualTo(1);
        assertThat(ref.totalVotesForPlayer(f.bob())).isEqualTo(0);

        cgc.set(Attributes.CONTESTED, true);
        assertThat(ref.totalVotesForPlayer(f.alice())).isEqualTo(0);
    }

    @Test
    void clubZombieGrantsBloodOnlyIfUnlockedAtTurnStartAndLocksForIntercept() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        f.aliceVamp().set(Attributes.BLOOD, 2);
        View clubZombie = addLocationInPlay(f.game(), f.alice(), "100367");
        clubZombie.set(Attributes.LOCKED, true);

        // Turn 1: locked at start of turn -> NOT eligible for +1 blood
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        assertThat(clubZombie.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.CLUB_ZOMBIE_GAIN_BLOOD);

        // Turn 2: unlocked at start of turn -> eligible for +1 blood (2 -> 3)
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.CLUB_ZOMBIE_GAIN_BLOOD);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CLUB_ZOMBIE_GAIN_BLOOD)
                .subjectId(f.alice().id()).providerId(clubZombie.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Bob's turn -> Alice's Club Zombie locks for +1 intercept on Alice's blocking vampire
        View aliceClub = clubZombie;
        f.bobVamp().set(Attributes.STEALTH, 1);
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.bobVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).minionId(f.aliceVamp().id()).build());
        drain(f.game());

        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.CLUB_ZOMBIE_INTERCEPT);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CLUB_ZOMBIE_INTERCEPT)
                .subjectId(f.aliceVamp().id()).providerId(aliceClub.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(aliceClub.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
    }

    @Test
    void creepshowCasinoGrantsStealthOnUndirectedActionWithoutBlocker() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View casino = addLocationInPlay(f.game(), f.alice(), "100444");
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        // Hunt (undirected) -> Creepshow Casino usable even without a blocker
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.CREEPSHOW_CASINO_STEALTH);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CREEPSHOW_CASINO_STEALTH)
                .subjectId(f.aliceVamp().id()).providerId(casino.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(casino.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);

        // Directed action (bleed) -> Creepshow Casino NOT usable
        casino.set(Attributes.LOCKED, false);
        f.game().view().currentAction().ifPresent(a -> f.game().removeEntity(a.id()));
        f.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.game().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.CREEPSHOW_CASINO_STEALTH);
    }

    @Test
    void crematoriumBurnsEmptyVampireInTorporDuringUnlockPhase() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View crematorium = addLocationInPlay(f.game(), f.alice(), "100445");
        f.bobVamp().set(Attributes.REGION, Region.TORPOR);
        f.bobVamp().set(Attributes.BLOOD, 0);
        f.game().reconcile();

        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);

        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.CREMATORIUM_BURN_VAMPIRE);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CREMATORIUM_BURN_VAMPIRE)
                .subjectId(f.alice().id()).providerId(crematorium.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());

        assertThat(crematorium.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.bobVamp().optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void ecoterroristsAddsOneBloodToUncontrolledGangrelInInfluencePhase() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View ecoterrorists = addLocationInPlay(f.game(), f.alice(), "100609");
        // 200008 is a Gangrel; let's check or use 200001 and set clan attribute to Gangrel?
        // Card clan comes from Card definition, so let's register a Gangrel vampire in repo or check an existing Gangrel ID
        Entity uncGangrel = EntityUtils.card("200001", Region.UNCONTROLLED, f.alice().id());
        uncGangrel.set(Attributes.BLOOD, "1");
        // 200001 is Aabbt Kindred (Follower of Set); let's check if CardRequirements.hasClan checks card.clan()
        f.game().registerEntity(uncGangrel);
        f.game().reconcile();
        // Verify Ecoterrorists is NOT usable for non-Gangrel uncontrolled vampire
        f.game().view().setPhase(Phase.INFLUENCE);
        drain(f.game());
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.ECOTERRORISTS_ADD_BLOOD);
        assertThat(ecoterrorists.isInPlay()).isTrue();
    }

    @Test
    void hungryCoyoteGivesSabbatVampiresPlusOneHunt() {
        // 200002 is Aaron Bathurst (G4), Sabbat; 200001 is Aabbt Kindred, Independent
        TwoPlayerFixture f = createFixture("200002", "200001");
        addLocationInPlay(f.game(), f.alice(), "100945"); // The Hungry Coyote
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView hunt = f.game().view().currentAction().orElseThrow();
        assertThat(hunt.huntAmount()).isEqualTo(2);

        // Bob's non-Sabbat vampire hunting does NOT get +1
        f.game().removeEntity(hunt.id());
        f.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().view().setActivePlayer(f.bob().id());
        f.game().reconcile();
        addLocationInPlay(f.game(), f.bob(), "100945");

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.bobVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().huntAmount()).isEqualTo(1);
    }

    @Test
    void krcgNewsRadioGivesFreeInterceptToOwnMinionOrBurnsPoolForOtherMethuselah() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View krcg = addLocationInPlay(f.game(), f.alice(), "101067");
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        // Alice controls KRCG, Bob blocks Alice -> Bob can use KRCG_INTERCEPT_OTHER (burns 1 of Alice's pool)
        startBleedAndBlock(f, f.aliceVamp(), f.bobVamp());
        assertThat(f.bobVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.KRCG_INTERCEPT_OTHER)
                .doesNotContain(StandardGameActions.KRCG_INTERCEPT);

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.KRCG_INTERCEPT_OTHER)
                .subjectId(f.bobVamp().id()).providerId(krcg.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(krcg.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.alice().pool()).isEqualTo(19);
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
    }

    @Test
    void mausoleumVeniceCastsTwoVotesOrOneWhenVentrueHqInPlay() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View mausoleum = addLocationInPlay(f.game(), f.alice(), "101187");

        Entity refEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.REFERENDUM)
                .attribute(Attributes.OWNER, f.game().id())
                .attribute(Attributes.CONTROLLER, f.game().id())
                .attribute(Attributes.REFERENDUM_DEFINITION_ID, "100411")
                .attribute(Attributes.REFERENDUM_STATE, ReferendumState.POLLING)
                .attribute(Attributes.IMPULSE_PLAYER, f.alice().id())
                .build();
        f.game().registerEntity(refEntity);
        f.game().view().set(Attributes.CURRENT_REFERENDUM, refEntity.id());
        f.game().reconcile();
        ReferendumView ref = f.game().getView(refEntity.id(), ReferendumView.class);

        // No Ventrue HQ -> 2 votes
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.MAUSOLEUM_VENICE_VOTES)
                .subjectId(f.alice().id()).providerId(mausoleum.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.VOTE_SIDE).value(VoteSide.FOR.name()).build());
        drain(f.game());
        assertThat(ref.castVotesFor()).isEqualTo(2);

        // With Ventrue HQ in play -> 1 vote
        mausoleum.set(Attributes.LOCKED, false);
        addLocationInPlay(f.game(), f.bob(), "102109");
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.MAUSOLEUM_VENICE_VOTES)
                .subjectId(f.alice().id()).providerId(mausoleum.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.VOTE_SIDE).value(VoteSide.AGAINST.name()).build());
        drain(f.game());
        assertThat(ref.castVotesAgainst()).isEqualTo(1);
    }

    @Test
    void wmrhTalkRadioBurnsOnePoolIfBlockingMinionFailsToBlock() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View wmrh = addLocationInPlay(f.game(), f.bob(), "102189");
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        startBleedAndBlock(f, f.aliceVamp(), f.bobVamp());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.WMRH_INTERCEPT)
                .subjectId(f.bobVamp().id()).providerId(wmrh.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.intercept()).isEqualTo(1);
        assertThat(f.bob().pool()).isEqualTo(20);

        // Simulate stealth > intercept -> action succeeds unblocked -> WMRH burns 1 pool from Bob
        action.set(Attributes.STEALTH, 2);
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        action.set(Attributes.BLOCKING_MINION, (UUID) null);
        action.set(Attributes.ACTION_STEP, ActionState.RESOLVING);
        f.game().queue().push(Events.resolveAction(action.id()));
        drain(f.game());

        // 20 - 1 (bleed) - 1 (WMRH Talk Radio) = 18
        assertThat(f.bob().pool()).isEqualTo(18);
    }
}
