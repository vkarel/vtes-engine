package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for Batch R1 (9 cards) of the 2-Player Reaction cards.
 */
class TwoPlayerReactionsBatchR1Test {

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
                "100618", // Elder Intervention
                "100680", // Eyes of Argus
                "100762", // Forced Vigilance
                "101056", // Kine Resources Contested
                "101343", // Pack Tactics
                "101717", // Sense the Savage Way
                "102214", // Protected District
                "102219", // Deep Ecology
                "102231", // Party Out Of Bounds
                "102265", // Visions of Zapathasura
                "102339", // Sentry Signal
                "200011", // Adana (OBF, PRE, PRO, +2 bleed)
                "201663", // Abaddon (AUS, FOR)
                "201711", // Braden White
                "201733", // Aaradhya (ANI, FOR, PRE, cap 10, Cardinal)
                "201787", // Addison (Primogen, FOR, PRE)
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
                .referendumDefinitions(StandardGameActions.referendumDefinitions(repo))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(repo))
                .triggerDefinitions(StandardTriggers.create(repo))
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
        gv.set(Attributes.PHASE, Phase.MINION);
        gv.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);

        Entity aliceEntity = EntityUtils.player("Alice", UUID.randomUUID());
        Entity bobEntity = EntityUtils.player("Bob", UUID.randomUUID());
        game.registerEntity(aliceEntity);
        game.registerEntity(bobEntity);

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.POOL, 30);
        bob.set(Attributes.POOL, 30);
        alice.set(Attributes.HAND_SIZE, 7);
        bob.set(Attributes.HAND_SIZE, 7);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());
        gv.setActivePlayer(alice.id());

        View aliceVamp = createMinion(game, alice, aliceVampId, Region.READY, 4);
        View bobVamp = createMinion(game, bob, bobVampId, Region.READY, 4);
        game.reconcile();

        return new TwoPlayerFixture(game, alice, alice.playerExternalId(), bob, bob.playerExternalId(), aliceVamp, bobVamp);
    }

    private View createMinion(Game game, PlayerView owner, String cardId, Region region, int blood) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private View createCard(Game game, PlayerView owner, String cardId, Region region) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        if (region == Region.HAND || region == Region.LIBRARY || region == Region.ASH_HEAP || region == Region.CRYPT) {
            e.set(Attributes.INDEX, String.valueOf(owner.hand().size()));
        }
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private void drain(Game game) {
        int guard = 0;
        while (game.handleEvent() && guard++ < 100) {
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

    private void passUntilState(Game game, PlayerView first, PlayerView second, ActionState targetState) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null || current.state() == targetState) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            if (impulse.equals(first.id())) {
                game.input().receive(firstExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(first.id()).build());
            } else {
                game.input().receive(secondExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(second.id()).build());
            }
            drain(game);
            passAllCancel(game);
        }
    }

    private void passUntilPlayerHasImpulse(Game game, PlayerView first, PlayerView second, PlayerView targetPlayer) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null || targetPlayer.id().equals(impulse)) {
                return;
            }
            if (impulse.equals(first.id())) {
                game.input().receive(firstExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(first.id()).build());
            } else {
                game.input().receive(secondExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(second.id()).build());
            }
            drain(game);
            passAllCancel(game);
        }
    }

    private void passAllActionImpulse(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 16; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null
                    || current.state() == ActionState.IN_COMBAT
                    || current.state() == ActionState.RESOLVED) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            if (impulse.equals(first.id())) {
                game.input().receive(firstExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(first.id()).build());
            } else {
                game.input().receive(secondExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(second.id()).build());
            }
            drain(game);
            passAllCancel(game);
        }
    }

    private void passAllCombat(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 30; i++) {
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null) {
                return;
            }
            UUID impulse = combat.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            UUID extId = impulse.equals(first.id()) ? firstExt : secondExt;
            if (combat.step() == CombatStep.CHOOSE_STRIKES) {
                game.input().receive(extId, ChooseStrike.builder()
                        .gameId(game.id()).playerId(impulse).kind(StrikeKind.HAND_STRIKE).build());
            } else {
                game.input().receive(extId, PassCombatImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
            }
            drain(game);
            passAllCancel(game);
        }
    }

    private List<GameActionDefinition> usableDefinitions(Game game, View provider, View subject) {
        return provider.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> card.gameActions(game)
                        .filter(def -> def.isAssignable(game, subject) && def.isUsable(game, provider, subject))
                        .toList())
                .orElse(List.of());
    }

    private void startBleed(TwoPlayerFixture f) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        if (f.game().view().currentGameAction().isPresent()) {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
            drain(f.game());
        }
        passAllCancel(f.game());
        drain(f.game());
    }

    private void startHunt(TwoPlayerFixture f) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
    }

    @Test
    void elderInterventionGrantsInterceptDefersReplacementUntilActionEndsAndExcludesPackTactics() {
        TwoPlayerFixture f = createFixture("201711", "201711");
        for (int i = 0; i < 6; i++) {
            createCard(f.game(), f.bob(), "100618", Region.LIBRARY);
        }
        View ei = createCard(f.game(), f.bob(), "100618", Region.HAND);
        View pt = createCard(f.game(), f.bob(), "101343", Region.HAND);
        // Fill Bob's hand to 7 so playing Elder Intervention leaves 6 -> delayed replacement draws 1 after action
        for (int i = 0; i < 5; i++) {
            createCard(f.game(), f.bob(), "100618", Region.HAND);
        }

        // Not usable on undirected Hunt
        startHunt(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        assertThat(usableDefinitions(f.game(), ei, f.bobVamp())).isEmpty();
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Usable on bleed directed at Bob
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.aliceVamp().set(Attributes.STEALTH, 1);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), ei, f.bobVamp());
        assertThat(defs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(ei.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(2);
        // Delayed replacement: Bob's hand stays at 6 during the action
        assertThat(f.bob().hand()).hasSize(6);

        // Resolve action (Bob declines/passes -> bleed succeeds, then delayed replacement triggers)
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.bob().hand()).hasSize(7);
        assertThat(pt.region()).isEqualTo(Region.HAND);
    }

    @Test
    void eyesOfArgusGrantsInterceptOnDirectedActionOrWakesLockedVampire() {
        TwoPlayerFixture f = createFixture("201711", "201663"); // Abaddon (AUS)
        View eyesWake = createCard(f.game(), f.bob(), "100680", Region.HAND);
        View eyesInt = createCard(f.game(), f.bob(), "100680", Region.HAND);
        f.bobVamp().set(Attributes.LOCKED, true);
        f.aliceVamp().set(Attributes.STEALTH, 1);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        // [AUS] wakes locked vampire
        List<GameActionDefinition> wakeDefs = usableDefinitions(f.game(), eyesWake, f.bobVamp());
        assertThat(wakeDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(wakeDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(eyesWake.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        // Now Bob can declare block on action 1
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().blockingMinionId()).contains(f.bobVamp().id());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        // Action 2: unlocked Bob declares block and plays [aus] +2 intercept on directed action
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.bobVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        List<GameActionDefinition> intDefs = usableDefinitions(f.game(), eyesInt, f.bobVamp());
        assertThat(intDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(intDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(eyesInt.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(2);
    }

    @Test
    void forcedVigilanceUnlocksAfterBlockingOrDuringDirectedAction() {
        TwoPlayerFixture f = createFixture("201711", "201663"); // Abaddon (FOR)
        View fvPost = createCard(f.game(), f.bob(), "100762", Region.HAND);
        View fvDir = createCard(f.game(), f.bob(), "100762", Region.HAND);

        // Test [FOR] unlock during directed bleed
        f.bobVamp().set(Attributes.LOCKED, true);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> dirDefs = usableDefinitions(f.game(), fvDir, f.bobVamp());
        assertThat(dirDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(dirDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(fvDir.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Second bleed -> Bob blocks -> enters combat -> POST_BLOCK -> plays [for] to unlock after blocking
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        assertThat(f.game().view().currentAction().orElseThrow().state()).isEqualTo(ActionState.POST_BLOCK);
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        List<GameActionDefinition> postDefs = usableDefinitions(f.game(), fvPost, f.bobVamp());
        assertThat(postDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(postDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(fvPost.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void senseTheSavageWayGrantsInterceptOrUnlocksToAttemptBlock() {
        TwoPlayerFixture f = createFixture("201711", "201733"); // Aaradhya (ANI, cap 10)
        View ssw = createCard(f.game(), f.bob(), "101717", Region.HAND);
        f.bobVamp().set(Attributes.LOCKED, true);
        f.aliceVamp().set(Attributes.STEALTH, 1);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> defs = usableDefinitions(f.game(), ssw, f.bobVamp());
        assertThat(defs).hasSize(1); // [ANI] unlock + attempt block
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(ssw.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.game().view().currentAction().orElseThrow().blockingMinionId()).contains(f.bobVamp().id());
    }

    @Test
    void protectedDistrictReducesBleedByThreeOrGrantsThreeAgainstOnlyVotes() {
        TwoPlayerFixture f = createFixture("201787", "201787"); // Addison (Primogen, 1 vote)
        View pdBleed = createCard(f.game(), f.bob(), "102214", Region.HAND);
        View pdVote = createCard(f.game(), f.bob(), "102214", Region.HAND);
        View krc = createCard(f.game(), f.alice(), "101056", Region.HAND);

        // Mode 1: -3 bleed on bleed against Bob
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> bleedDefs = usableDefinitions(f.game(), pdBleed, f.bobVamp());
        assertThat(bleedDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(bleedDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(pdBleed.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bob().pool()).isEqualTo(30); // 1 - 3 -> 0

        // Mode 2: +3 votes AGAINST only during polling
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), krc, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(krc.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.ALLOCATIONS).value(f.alice().id() + "=1," + f.bob().id() + "=3").build());
        drain(f.game());
        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        while (ref.state() == ReferendumState.PRE_POLLING) {
            UUID imp = ref.impulsePlayerId().orElseThrow();
            UUID extId = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(extId, PassReferendumImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        // Pass referendum impulse to Bob so Bob plays Protected District
        f.game().input().receive(f.aliceExtId(), PassReferendumImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());

        List<GameActionDefinition> voteDefs = usableDefinitions(f.game(), pdVote, f.bobVamp());
        assertThat(voteDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(voteDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(pdVote.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Cannot cast 4 votes FOR (only 1 FOR), CAN cast 4 votes AGAINST (1 + 3)
        assertThat(ref.availableVotesForMinion(f.bobVamp(), VoteSide.FOR)).isEqualTo(1);
        assertThat(ref.availableVotesForMinion(f.bobVamp(), VoteSide.AGAINST)).isEqualTo(4);
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(), CastVotes.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .sourceId(f.bobVamp().id()).side(VoteSide.FOR).amount(4).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        f.game().input().receive(f.bobExtId(), CastVotes.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .sourceId(f.bobVamp().id()).side(VoteSide.AGAINST).amount(4).build());
        drain(f.game());
        assertThat(ref.castVotesAgainst()).isEqualTo(4);
    }

    @Test
    void deepEcologyGrantsInterceptReducesBleedOrUnlocksForOneBlood() {
        TwoPlayerFixture f = createFixture("201711", "201733"); // Aaradhya (ANI, FOR)
        f.bobVamp().set(Attributes.SECT, Sect.ANARCH.name());
        f.bobVamp().set(Disciplines.PROTEAN, DisciplineLevel.INFERIOR.name());
        View deUnlock = createCard(f.game(), f.bob(), "102219", Region.HAND);
        View deInt = createCard(f.game(), f.bob(), "102219", Region.HAND);
        View deBleed = createCard(f.game(), f.bob(), "102219", Region.HAND);

        f.bobVamp().set(Attributes.LOCKED, true);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        // [pro] unlock for 1 blood on action 1
        List<GameActionDefinition> unlockDefs = usableDefinitions(f.game(), deUnlock, f.bobVamp());
        assertThat(unlockDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(unlockDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(deUnlock.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // [ani] +2 intercept on action 2
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.aliceVamp().set(Attributes.STEALTH, 1);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        List<GameActionDefinition> intDefs = usableDefinitions(f.game(), deInt, f.bobVamp());
        assertThat(intDefs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(intDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(deInt.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(2);
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        // [for] -2 bleed on action 3
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.bobVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> bleedDefs = usableDefinitions(f.game(), deBleed, f.bobVamp());
        assertThat(bleedDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(bleedDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(deBleed.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isZero();
    }

    @Test
    void partyOutOfBoundsReducesBleedGrantsVotesOrGrantsIntercept() {
        TwoPlayerFixture f = createFixture("201711", "200011"); // Adana (OBF, PRE, PRO)
        f.bobVamp().set(Attributes.SECT, Sect.ANARCH.name());
        f.aliceVamp().set(Attributes.STEALTH, 1);
        View pobBleed = createCard(f.game(), f.bob(), "102231", Region.HAND);
        View pobInt = createCard(f.game(), f.bob(), "102231", Region.HAND);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        // [pro] +1 intercept and [obf] -2 bleed
        List<GameActionDefinition> defs = usableDefinitions(f.game(), pobInt, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // [pro] +1 intercept
                .subjectId(f.bobVamp().id()).providerId(pobInt.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        // [obf] -2 bleed on action 2
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.bobVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> bleedDefs = usableDefinitions(f.game(), pobBleed, f.bobVamp());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(bleedDefs.getFirst().id()) // [obf] -2 bleed
                .subjectId(f.bobVamp().id()).providerId(pobBleed.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isZero();
    }

    @Test
    void visionsOfZapathasuraReducesBleedByThreeOrLocksToZeroPreservingIncreases() {
        TwoPlayerFixture f = createFixture("200011", "200011"); // Alice +2 bleed (total 3), Bob OBF+PRE
        View vz = createCard(f.game(), f.bob(), "102265", Region.HAND);

        startBleed(f);
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(3);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        // Bob plays [OBF][PRE]: locks Bob's vampire and reduces current bleed (3) to 0
        List<GameActionDefinition> defs = usableDefinitions(f.game(), vz, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // superior [OBF][PRE]
                .subjectId(f.bobVamp().id()).providerId(vz.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isZero();
    }

    @Test
    void sentrySignalUnlocksToAttemptBlockOrReducesBleedByThree() {
        TwoPlayerFixture f = createFixture("200011", "201733"); // Aaradhya (ANI)
        f.bobVamp().set(Card.PATH, "Caine");
        View ssBlock = createCard(f.game(), f.bob(), "102339", Region.HAND);
        View ssBleed = createCard(f.game(), f.bob(), "102339", Region.HAND);

        f.bobVamp().set(Attributes.LOCKED, true);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        // [ani] unlocks to attempt block
        List<GameActionDefinition> blockDefs = usableDefinitions(f.game(), ssBlock, f.bobVamp());
        assertThat(blockDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(blockDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(ssBlock.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.game().view().currentAction().orElseThrow().blockingMinionId()).contains(f.bobVamp().id());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        // [ANI] reduces bleed by 3 on action 2
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.bobVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> bleedDefs = usableDefinitions(f.game(), ssBleed, f.bobVamp());
        assertThat(bleedDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(bleedDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(ssBleed.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isZero();
    }
}
