package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.PassActionImpulse;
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
 * End-to-end tests for Batch B1 (7 cards) of the 2-Player Action Modifier cards.
 */
class TwoPlayerActionModifiersBatchB1Test {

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
                "100146", // Beast Meld
                "100298", // Carlton Van Wyk (Ally)
                "100501", // Dawn Operation
                "101056", // Kine Resources Contested
                "101223", // Mirror Walk
                "101805", // The Sleeping Mind
                "101951", // Telepathic Vote Counting
                "102041", // True Love's Face
                "102338", // Seeds of Terror
                "201623", // Abraham DuSable (AUS DOM FOR THA)
                "201664", // Adrino Manauara (pot ANI DOM PRO)
                "201711", // Braden White (dom obl pot)
                "201733", // Aaradhya (ANI DOM FOR POT PRE)
                "201736", // Agnieszka (AUS OBF PRE PRO, Cathari)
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
            e.set(Attributes.INDEX, "0");
        } else if (region == Region.IN_PLAY || region == Region.READY) {
            e.set(Attributes.LOCKED, "false");
        }
        game.registerEntity(e);
        if (region == Region.IN_PLAY) {
            owner.attachView(game.getView(e.id()));
        }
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

    private void passUntilSelectBlockers(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null || current.state() == ActionState.SELECT_BLOCKERS) {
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
        }
    }

    private void passAllActionImpulse(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null) {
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
                .actionId(StandardGameActions.BLEED)
                .subjectId(f.aliceVamp().id()).build());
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
                .actionId(StandardGameActions.HUNT)
                .subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
    }

    private void startPoliticalAction(TwoPlayerFixture f, View card) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), card, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(card.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.ALLOCATIONS)
                .value(f.alice().id() + "=2," + f.bob().id() + "=2").build());
        drain(f.game());
    }

    @Test
    void beastMeldCarriesOverPreventAtInferiorAndForbidsVampireBlocksAtSuperior() {
        // Inferior [ani][pro] on bleed -> +1 stealth + 1-use prevent 1 damage carryover on block
        TwoPlayerFixture f = createFixture("201664", "201711"); // Adrino (ANI DOM PRO)
        View bm = createCard(f.game(), f.alice(), "100146", Region.HAND);
        startBleed(f);
        assertThat(usableDefinitions(f.game(), bm, f.aliceVamp())).isEmpty(); // +1 stealth not needed yet
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        passUntilSelectBlockers(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        List<GameActionDefinition> bleedDefs = usableDefinitions(f.game(), bm, f.aliceVamp());
        assertThat(bleedDefs).hasSize(1); // Superior [ANI][PRO] not usable on bleed
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(bleedDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(bm.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        assertThat(combat.attachedEffects()).anyMatch(ce ->
                StandardGameActions.BEAST_MELD_PREVENT_CARRYOVER.equals(ce.definitionId()));

        // Superior [ANI][PRO] on non-bleed action (Hunt) as announced -> vampires cannot block
        TwoPlayerFixture f2 = createFixture("201664", "201711");
        View bm2 = createCard(f2.game(), f2.alice(), "100146", Region.HAND);
        startHunt(f2);
        List<GameActionDefinition> huntDefs = usableDefinitions(f2.game(), bm2, f2.aliceVamp());
        assertThat(huntDefs).hasSize(1); // Only Superior [ANI][PRO] usable as announced; [ani][pro] requires stealth need
        f2.game().input().receive(f2.aliceExtId(), ChooseGameAction.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .actionId(huntDefs.getFirst().id())
                .subjectId(f2.aliceVamp().id()).providerId(bm2.id()).build());
        drain(f2.game());
        passAllCancel(f2.game());
        drain(f2.game());
        passUntilSelectBlockers(f2.game(), f2.alice(), f2.bob());
        assertThatThrownBy(() -> {
            f2.game().input().receive(f2.bobExtId(), DeclareBlock.builder()
                    .gameId(f2.game().id()).playerId(f2.bob().id()).minionId(f2.bobVamp().id()).build());
            drain(f2.game());
        }).isInstanceOf(RuntimeException.class);
    }

    @Test
    void dawnOperationMakesVampireDamageAggravatedAndInferiorAllowsCancellingBlock() {
        TwoPlayerFixture f = createFixture("201623", "201711"); // Abraham (FOR)
        View doCard = createCard(f.game(), f.alice(), "100501", Region.HAND);
        startBleed(f);
        passUntilSelectBlockers(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Play inferior [for] -> opens DAWN_OPERATION_DECISION for Bob
        List<GameActionDefinition> defs = usableDefinitions(f.game(), doCard, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(doCard.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.DAWN_OPERATION_DECISION);

        // Bob chooses CANCEL_BLOCK -> returns to SELECT_BLOCKERS
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.DAWN_OPERATION_CHOICE).value("CANCEL_BLOCK").build());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().state()).isEqualTo(ActionState.SELECT_BLOCKERS);

        // Bob blocks again and enters combat -> normal damage on vampire is upgraded to AGGRAVATED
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

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.addPendingDamagePacket(new DamagePacket(
                0, f.bobVamp().id(), DamageSourceKind.MINION, f.aliceVamp().id(), null, DamageType.NORMAL, 1, 0));
        assertThat(combat.pendingDamagePackets().getFirst().damageType()).isEqualTo(DamageType.AGGRAVATED);
    }

    @Test
    void mirrorWalkDelaysReplacementUntilDiscardAndSuperiorSkipsCombat() {
        TwoPlayerFixture f = createFixture("201623", "201711"); // Abraham (THA)
        for (int i = 0; i < 6; i++) {
            createCard(f.game(), f.alice(), "100501", Region.HAND);
        }
        createCard(f.game(), f.alice(), "100501", Region.LIBRARY);
        View mw = createCard(f.game(), f.alice(), "101223", Region.HAND);
        startBleed(f);
        // Bob blocks with +1 intercept -> Mirror Walk [THA] becomes usable during BLOCK_ATTEMPT
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        passUntilSelectBlockers(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        List<GameActionDefinition> defs = usableDefinitions(f.game(), mw, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id()) // superior [THA]
                .subjectId(f.aliceVamp().id()).providerId(mw.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Delayed until DISCARD
        assertThat(f.alice().hand()).hasSize(6);
        assertThat(f.alice().delayedReplacementCount()).isEqualTo(1);

        // Mirror Walk [THA] locks Bob's blocker and ends action without combat when blocked
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThat(f.game().view().currentCombat()).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Advance to DISCARD -> delayed replacement triggers draw
        f.game().view().setPhase(Phase.DISCARD);
        drain(f.game());
        assertThat(f.alice().delayedReplacementCount()).isZero();
        assertThat(f.alice().hand()).hasSize(7);
    }

    @Test
    void sleepingMindForbidsLockedVampireAtInferiorAndPreventsUnlockAtSuperior() {
        TwoPlayerFixture f = createFixture("201623", "201711"); // Abraham (DOM)
        f.bobVamp().set(Attributes.LOCKED, true);
        View sm = createCard(f.game(), f.alice(), "101805", Region.HAND);
        startBleed(f);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), sm, f.aliceVamp());
        assertThat(defs).hasSize(2);
        // Play superior [DOM] -> minions cannot unlock during this action
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(sm.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        f.bobVamp().set(Attributes.LOCKED, false);
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue(); // Unlock prevented!
    }

    @Test
    void telepathicVoteCountingCancelsReferendumAtInferiorAndForcesAbstainAtSuperior() {
        TwoPlayerFixture f = createFixture("201736", "201733"); // Agnieszka (AUS), Aaradhya (Cardinal)
        View krc = createCard(f.game(), f.alice(), "101056", Region.HAND);
        View tvc = createCard(f.game(), f.alice(), "101951", Region.HAND);
        startPoliticalAction(f, krc);

        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        // Move to POLLING and have Bob cast votes, then Alice plays superior TVC to force Bob to abstain
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());
        int bobVotes = ref.totalVotesForMinion(f.bobVamp());
        f.game().queue().push(Events.castVotes(f.bob().id(), f.bobVamp().id(), VoteSide.AGAINST, bobVotes, false));
        drain(f.game());
        assertThat(ref.castVotesAgainst()).isEqualTo(bobVotes);

        f.game().queue().push(Events.passReferendumImpulse(f.bob().id()));
        drain(f.game());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), tvc, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id()) // superior [AUS]
                .subjectId(f.aliceVamp().id()).providerId(tvc.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(ref.isMinionAbstaining(f.bobVamp().id())).isTrue();
        assertThat(ref.castVotesAgainst()).isZero();

        // Inferior [aus] cancels referendum and returns political action card to owner's hand
        TwoPlayerFixture f2 = createFixture("201736", "201733");
        View krc2 = createCard(f2.game(), f2.alice(), "101056", Region.HAND);
        View tvc2 = createCard(f2.game(), f2.alice(), "101951", Region.HAND);
        startPoliticalAction(f2, krc2);
        List<GameActionDefinition> defs2 = usableDefinitions(f2.game(), tvc2, f2.aliceVamp());
        f2.game().input().receive(f2.aliceExtId(), ChooseGameAction.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .actionId(defs2.getFirst().id())
                .subjectId(f2.aliceVamp().id()).providerId(tvc2.id()).build());
        drain(f2.game());
        passAllCancel(f2.game());
        drain(f2.game());
        assertThat(krc2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void trueLovesFaceCanBeCancelledForOnePoolInCancelWindowByBlockingPlayer() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (OBF PRE)
        View tlf = createCard(f.game(), f.alice(), "102041", Region.HAND);
        startBleed(f);
        passUntilSelectBlockers(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Alice plays superior True Love's Face [OBF][PRE]
        List<GameActionDefinition> defs = usableDefinitions(f.game(), tlf, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id())
                .subjectId(f.aliceVamp().id()).providerId(tlf.id()).build());
        drain(f.game());

        // Bob holds first cancel priority in CANCEL_WINDOW and can burn 1 pool to cancel
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.TRUE_LOVES_FACE_CANCEL)
                .subjectId(f.bob().id()).build());
        drain(f.game());

        assertThat(f.bob().pool()).isEqualTo(29);
        assertThat(f.game().view().currentAction().orElseThrow().blockingMinionId()).contains(f.bobVamp().id());
    }

    @Test
    void seedsOfTerrorChargesOneBloodToBlockAndForbidsChosenVampire() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (PRE, Cathari)
        View bobAlly = createCard(f.game(), f.bob(), "100298", Region.READY);
        View sot = createCard(f.game(), f.alice(), "102338", Region.HAND);
        startBleed(f);

        List<GameActionDefinition> defs = usableDefinitions(f.game(), sot, f.aliceVamp());
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.get(1).id()) // superior
                .subjectId(f.aliceVamp().id()).providerId(sot.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        passUntilSelectBlockers(f.game(), f.alice(), f.bob());
        // Chosen vampire cannot block; Ally cannot pay 1 blood
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobAlly.id()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);
    }
}
