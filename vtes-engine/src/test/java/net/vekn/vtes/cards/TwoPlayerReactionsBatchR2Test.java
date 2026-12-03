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
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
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

/**
 * End-to-end tests for Batch R2 (8 cards) of the 2-Player Reaction cards.
 */
class TwoPlayerReactionsBatchR2Test {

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
                "100567", // Dodge
                "101056", // Kine Resources Contested
                "101156", // Malkavian Rider Clause
                "101195", // Melange
                "102222", // Eyes of the Wild
                "102256", // One With the Land
                "102284", // Truth in Darkness
                "102286", // Zombie ally
                "102294", // Shadow Sentinel
                "102319", // Ensnare a Beast
                "102353", // Dogged Pursuit
                "200077", // Gangrel
                "200097", // Ravnos (ANI)
                "201634", // Abraham (Malkavian)
                "201663", // Abaddon (AUS)
                "201664", // Adrino (Tzimisce, PRO)
                "201711", // Braden White
                "201733", // Aaradhya (ANI, Cardinal)
                "201734", // Abderrahim (OBL)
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

    private View createAlly(Game game, PlayerView owner, String cardId, Region region, int life) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        e.set(Attributes.LIFE, String.valueOf(life));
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

    private void startBleed(TwoPlayerFixture f, PlayerView actorPlayer, UUID actorExt, View actor, PlayerView target) {
        f.game().input().receive(actorExt, ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(actorPlayer.id())
                .actionId(StandardGameActions.BLEED).subjectId(actor.id()).build());
        drain(f.game());
        if (f.game().view().currentGameAction().isPresent()) {
            f.game().input().receive(actorExt, ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(actorPlayer.id())
                    .argumentName(Attributes.TARGET_PLAYER).value(target.id().toString()).build());
            drain(f.game());
        }
        passAllCancel(f.game());
        drain(f.game());
    }

    private void startBleed(TwoPlayerFixture f) {
        startBleed(f, f.alice(), f.aliceExtId(), f.aliceVamp(), f.bob());
    }

    @Test
    void malkavianRiderClauseMakesNextCalledReferendumAutoPass() {
        TwoPlayerFixture f = createFixture("201733", "201634"); // Bob is Abraham (Malkavian)
        View krc1 = createCard(f.game(), f.alice(), "101056", Region.HAND);
        View krc2 = createCard(f.game(), f.bob(), "101056", Region.HAND);
        View mrc = createCard(f.game(), f.bob(), "101156", Region.HAND);

        // Alice calls Kine Resources Contested
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), krc1, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(krc1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.BLOCKS_DECLINED);
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.ALLOCATIONS).value(f.alice().id() + "=2," + f.bob().id() + "=2").build());
        drain(f.game());

        ReferendumView ref1 = f.game().view().currentReferendum().orElseThrow();
        while (ref1.state() == ReferendumState.PRE_POLLING) {
            UUID imp = ref1.impulsePlayerId().orElseThrow();
            UUID extId = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(extId, PassReferendumImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        assertThat(ref1.state()).isEqualTo(ReferendumState.POLLING);

        // Alice passes impulse to Bob before any votes are cast -> Bob plays Malkavian Rider Clause
        f.game().input().receive(f.aliceExtId(), PassReferendumImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        List<GameActionDefinition> mrcDefs = usableDefinitions(f.game(), mrc, f.bobVamp());
        assertThat(mrcDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(mrcDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(mrc.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Pass referendum impulse back to Alice so Alice casts 3 votes FOR
        if (f.bob().id().equals(ref1.impulsePlayerId().orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassReferendumImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        f.game().input().receive(f.aliceExtId(), CastVotes.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(f.aliceVamp().id()).side(VoteSide.FOR).amount(3).build());
        drain(f.game());
        while (f.game().view().currentReferendum().isPresent()) {
            ReferendumView r = f.game().view().currentReferendum().get();
            UUID imp = r.impulsePlayerId().orElseThrow();
            UUID extId = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(extId, PassReferendumImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        assertThat(f.bob().optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM, 0)).isEqualTo(1);

        // Next turn -> Bob calls KRC -> passes PRE_POLLING -> skips POLLING and passes automatically
        f.game().view().nextTurn();
        drain(f.game());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(usableDefinitions(f.game(), krc2, f.bobVamp()).getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(krc2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passUntilState(f.game(), f.bob(), f.alice(), ActionState.BLOCKS_DECLINED);
        passAllActionImpulse(f.game(), f.bob(), f.alice());
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.ALLOCATIONS).value(f.alice().id() + "=3," + f.bob().id() + "=1").build());
        drain(f.game());

        ReferendumView ref2 = f.game().view().currentReferendum().orElseThrow();
        while (ref2.state() == ReferendumState.PRE_POLLING) {
            UUID imp = ref2.impulsePlayerId().orElseThrow();
            UUID extId = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(extId, PassReferendumImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        assertThat(ref2.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        assertThat(ref2.outcome()).contains(ReferendumOutcome.PASSED);
        assertThat(f.alice().pool()).isEqualTo(25); // 28 - 3
    }

    @Test
    void melangeGrantsInterceptAndAttachesOnBlockToBurnForPlusOneBleed() {
        TwoPlayerFixture f = createFixture("201711", "201663"); // Abaddon (AUS)
        View melange = createCard(f.game(), f.bob(), "101195", Region.HAND);
        f.aliceVamp().set(Attributes.STEALTH, 1);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), melange, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // [AUS]
                .subjectId(f.bobVamp().id()).providerId(melange.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);

        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        passAllCombat(f.game(), f.alice(), f.bob());

        assertThat(melange.region()).isEqualTo(Region.IN_PLAY);
        assertThat(melange.attachedToId()).contains(f.aliceVamp().id());

        // Bob's turn: Bob's reacting vampire bleeds Alice and burns Melange for +1 bleed
        f.game().view().nextTurn();
        drain(f.game());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());
        f.bobVamp().set(Attributes.LOCKED, false);
        startBleed(f, f.bob(), f.bobExtId(), f.bobVamp(), f.alice());

        List<GameActionDefinition> bleedMods = usableDefinitions(f.game(), melange, f.bobVamp());
        assertThat(bleedMods).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(bleedMods.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(melange.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(melange.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(2);
    }

    @Test
    void eyesOfTheWildUnlocksToBlockLocksIfNotBlockedAndBuysInterceptForOneBlood() {
        TwoPlayerFixture f = createFixture("201711", "200077"); // Bob is Gangrel
        View eow1 = createCard(f.game(), f.bob(), "102222", Region.HAND);
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.bobVamp().set(Attributes.LOCKED, true);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> defs = usableDefinitions(f.game(), eow1, f.bobVamp());
        assertThat(defs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(eow1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Bob has EYES_OF_THE_WILD_INTERCEPT usable for 1 blood
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        GameActionDefinition intDef = f.game().gameActionDefinitions()
                .findById(StandardGameActions.EYES_OF_THE_WILD_INTERCEPT).orElseThrow();
        assertThat(intDef.isUsable(f.game(), f.bobVamp())).isTrue();
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(intDef.id()).subjectId(f.bobVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Bob withdraws / declines block -> action resolves unblocked -> Gangrel locks after resolution
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void oneWithTheLandUnlocksToBlockAndForbidsStrikesInRoundOne() {
        TwoPlayerFixture f = createFixture("201711", "201664"); // Adrino (Tzimisce, PRO)
        View owl = createCard(f.game(), f.bob(), "102256", Region.HAND);
        f.bobVamp().set(Attributes.LOCKED, true);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), owl, f.bobVamp());
        assertThat(defs).hasSize(1); // [PRO] unlock+block
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(owl.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.alice());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID extId = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(extId, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
            passAllCancel(f.game());
        }
        assertThat(combat.legalStrikeCandidates(f.aliceVamp().id()))
                .allMatch(c -> c.kind() == StrikeKind.NONE);
        assertThat(combat.legalStrikeCandidates(f.bobVamp().id()))
                .allMatch(c -> c.kind() == StrikeKind.NONE);
    }

    @Test
    void truthInDarknessGrantsInterceptAndUnlocksInPostBlockForOneBlood() {
        TwoPlayerFixture f = createFixture("201711", "201734"); // Abderrahim (OBL)
        View tid = createCard(f.game(), f.bob(), "102284", Region.HAND);
        f.aliceVamp().set(Attributes.STEALTH, 1);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), tid, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // [OBL]
                .subjectId(f.bobVamp().id()).providerId(tid.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);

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
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.TRUTH_IN_DARKNESS_UNLOCK)
                .subjectId(f.bobVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 4 - 1 combat - 1 unlock
    }

    @Test
    void shadowSentinelWakesVampireOrLockedZombieAllyOncePerUnlockPhase() {
        TwoPlayerFixture f = createFixture("201711", "201734"); // Abderrahim (OBL)
        View zombie = createAlly(f.game(), f.bob(), "102286", Region.READY, 3);
        View ss1 = createCard(f.game(), f.bob(), "102294", Region.HAND);
        View ss2 = createCard(f.game(), f.bob(), "102294", Region.HAND);
        f.bobVamp().set(Attributes.LOCKED, true);
        zombie.set(Attributes.LOCKED, true);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());

        // Locked vampire with [OBL] has both [obl] (wake self) and [OBL] (wake locked zombie ally)
        List<GameActionDefinition> defs = usableDefinitions(f.game(), ss1, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // [OBL] wake ally
                .subjectId(f.bobVamp().id()).providerId(ss1.id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(zombie.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.game().view().currentAction().orElseThrow().isAwakeForAction(zombie.id())).isTrue();
        // Vampire can play only one Shadow Sentinel between unlock phases
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        f.aliceVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        assertThat(usableDefinitions(f.game(), ss2, f.bobVamp())).isEmpty();
    }

    @Test
    void ensnareABeastGrantsInterceptAndIncreasesActingMinionStrikeCardCostByOne() {
        TwoPlayerFixture f = createFixture("201711", "201733"); // Aaradhya (ANI)
        f.bobVamp().set(Card.PATH, "Caine");
        View eab = createCard(f.game(), f.bob(), "102319", Region.HAND);
        View dodge = createCard(f.game(), f.alice(), "100567", Region.HAND);
        f.aliceVamp().set(Attributes.STEALTH, 1);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), eab, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // [ANI]
                .subjectId(f.bobVamp().id()).providerId(eab.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);

        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID extId = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(extId, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
            passAllCancel(f.game());
        }

        // Alice plays Dodge (0 printed blood cost) -> costs 1 blood because of Ensnare a Beast
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), dodge, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(dodge.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void doggedPursuitUnlocksToBlockAndAttachesWhenNotBlockedToBurnForIntercept() {
        TwoPlayerFixture f = createFixture("201711", "200097"); // Ravnos (ANI)
        View dp = createCard(f.game(), f.bob(), "102353", Region.HAND);
        f.bobVamp().set(Attributes.LOCKED, true);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        List<GameActionDefinition> defs = usableDefinitions(f.game(), dp, f.bobVamp());
        assertThat(defs).hasSize(2);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(defs.get(1).id()) // [ANI]
                .subjectId(f.bobVamp().id()).providerId(dp.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Bob declines block -> action resolves unblocked -> vampire locks and Dogged Pursuit attaches
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(dp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(dp.attachedToId()).contains(f.bobVamp().id());

        // Next bleed -> Bob unlocks, declares block, and burns Dogged Pursuit for +1 intercept
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.aliceVamp().set(Attributes.STEALTH, 1);
        f.bobVamp().set(Attributes.LOCKED, false);
        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        passUntilPlayerHasImpulse(f.game(), f.alice(), f.bob(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        List<GameActionDefinition> attachedDefs = usableDefinitions(f.game(), dp, f.bobVamp());
        assertThat(attachedDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(attachedDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(dp.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(dp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);
    }
}
