package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for Batch A (10 cards) of the 2-Player Action Modifier cards.
 */
class TwoPlayerActionModifiersBatchATest {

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
                "100298", // Carlton Van Wyk (Ally, life 2)
                "100687", // Faceless Night
                "101008", // Iron Glare
                "101056", // Kine Resources Contested
                "101318", // Old Friends
                "101387", // Perfect Paragon
                "101411", // Political Ally
                "102278", // Ominous Chorus
                "102285", // Where the Veil Thins
                "102308", // Absolute Tyranny
                "102331", // Magnetic Authority
                "102341", // Subversion
                "102346", // Unthinkable Humiliation
                "200003", // Aaron Duggan (Lasombra)
                "201711", // Braden White (cap 4)
                "201733", // Aaradhya (Sabbat Cardinal, DOM POT PRE, Power & Inner Voice, cap 10)
                "201734", // Abderrahim (Sabbat, OBL DOM POT, cap 9)
                "201736", // Agnieszka (Sabbat, OBF PRE, Cathari, cap 10)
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
        if (region == Region.UNCONTROLLED) {
            e.set(Attributes.INDEX, "0");
        }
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

    private void passActionDeclarationImpulse(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null || current.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            UUID ext = impulse.equals(first.id()) ? firstExt : secondExt;
            if (current.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS
                    && current.canPlayerDeclineBlocks(impulse)) {
                game.input().receive(ext, net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(game.id()).playerId(impulse).build());
            } else if (current.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT && current.blockingMinionId().isPresent()) {
                if (impulse.equals(current.actingPlayerId()) && current.intercept() >= current.stealth()) {
                    game.input().receive(ext, net.vekn.vtes.messages.DeclareBlocked.builder()
                            .gameId(game.id()).playerId(impulse).build());
                } else if (current.canPlayerCeaseBlock(impulse)) {
                    game.input().receive(ext, net.vekn.vtes.messages.CeaseBlock.builder()
                            .gameId(game.id()).playerId(impulse).build());
                } else {
                    game.input().receive(ext, PassActionImpulse.builder()
                            .gameId(game.id()).playerId(impulse).build());
                }
            } else {
                game.input().receive(ext, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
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
            UUID ext = impulse.equals(first.id()) ? firstExt : secondExt;
            if (current.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS
                    && current.canPlayerDeclineBlocks(impulse)) {
                game.input().receive(ext, net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(game.id()).playerId(impulse).build());
            } else if (current.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT && current.blockingMinionId().isPresent()) {
                if (impulse.equals(current.actingPlayerId()) && current.intercept() >= current.stealth()) {
                    game.input().receive(ext, net.vekn.vtes.messages.DeclareBlocked.builder()
                            .gameId(game.id()).playerId(impulse).build());
                } else if (current.canPlayerCeaseBlock(impulse)) {
                    game.input().receive(ext, net.vekn.vtes.messages.CeaseBlock.builder()
                            .gameId(game.id()).playerId(impulse).build());
                } else {
                    game.input().receive(ext, PassActionImpulse.builder()
                            .gameId(game.id()).playerId(impulse).build());
                }
            } else {
                game.input().receive(ext, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(impulse).build());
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

    private void startPoliticalAction(TwoPlayerFixture f) {
        View krc = createCard(f.game(), f.alice(), "101056", Region.HAND);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), krc, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(krc.id()).build());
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

    private void playModifier(TwoPlayerFixture f, View card, GameActionDefinition def) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(def.id())
                .subjectId(f.aliceVamp().id()).providerId(card.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
    }

    @Test
    void ironGlareGrantsVotesAtInferiorAndLimitedBleedAtSuperior() {
        TwoPlayerFixture f = createFixture("201733", "201711"); // Aaradhya (POT, PRE)
        View ig1 = createCard(f.game(), f.alice(), "101008", Region.HAND);
        startBleed(f);
        List<GameActionDefinition> bleedDefs = usableDefinitions(f.game(), ig1, f.aliceVamp());
        assertThat(bleedDefs).hasSize(1); // Only superior bleed is usable during bleed
        playModifier(f, ig1, bleedDefs.getFirst());
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(4); // base 2 + 2

        TwoPlayerFixture f2 = createFixture("201733", "201711");
        View ig2 = createCard(f2.game(), f2.alice(), "101008", Region.HAND);
        startPoliticalAction(f2);
        // Only usable during POLLING (not PRE_POLLING)
        assertThat(usableDefinitions(f2.game(), ig2, f2.aliceVamp())).isEmpty();
        ReferendumView ref2 = f2.game().view().currentReferendum().orElseThrow();
        ref2.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref2.set(Attributes.IMPULSE_PLAYER, f2.alice().id());
        List<GameActionDefinition> voteDefs = usableDefinitions(f2.game(), ig2, f2.aliceVamp());
        assertThat(voteDefs).hasSize(1); // Only inferior votes usable during polling
        int beforeVotes = ref2.totalVotesForMinion(f2.aliceVamp());
        playModifier(f2, ig2, voteDefs.getFirst());
        int afterVotes = ref2.totalVotesForMinion(f2.aliceVamp());
        assertThat(afterVotes).isEqualTo(beforeVotes + 2);
    }

    @Test
    void oldFriendsDelaysReplacementUntilUnlockPhaseAndGrantsBleedOrVotes() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (OBF, cap 10)
        for (int i = 0; i < 6; i++) {
            createCard(f.game(), f.alice(), "100687", Region.HAND);
        }
        createCard(f.game(), f.alice(), "100687", Region.LIBRARY);
        View of = createCard(f.game(), f.alice(), "101318", Region.HAND);
        startBleed(f);
        GameActionDefinition def = usableDefinitions(f.game(), of, f.aliceVamp()).getFirst();
        playModifier(f, of, def);

        // Card is not replaced immediately; delayed replacement is queued until UNLOCK
        assertThat(f.alice().hand()).hasSize(6);
        assertThat(f.alice().library()).hasSize(1);
        assertThat(f.alice().delayedReplacementCount()).isEqualTo(1);
        assertThat(f.alice().effectiveHandSize()).isEqualTo(6);
        assertThat(f.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(3); // base 2 + 1

        // Next turn back to Alice -> UNLOCK releases the delayed replacement
        f.game().view().nextTurn(); // Bob
        drain(f.game());
        f.game().view().nextTurn(); // Alice UNLOCK
        drain(f.game());
        assertThat(f.alice().delayedReplacementCount()).isZero();
        assertThat(f.alice().hand()).hasSize(7);
        assertThat(f.alice().library()).isEmpty();

        // Superior [OBF] gives +2 votes during referendum polling
        TwoPlayerFixture f2 = createFixture("201736", "201711");
        View of2 = createCard(f2.game(), f2.alice(), "101318", Region.HAND);
        startPoliticalAction(f2);
        ReferendumView ref2 = f2.game().view().currentReferendum().orElseThrow();
        ref2.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref2.set(Attributes.IMPULSE_PLAYER, f2.alice().id());
        int before = ref2.totalVotesForMinion(f2.aliceVamp());
        playModifier(f2, of2, usableDefinitions(f2.game(), of2, f2.aliceVamp()).getFirst());
        assertThat(ref2.totalVotesForMinion(f2.aliceVamp()))
                .isEqualTo(before + 2);
    }

    @Test
    void perfectParagonReducesInterceptForAlliesAndYoungerVampiresOnly() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (PRE, cap 10) vs Braden (cap 4)
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        View bobAlly = createCard(f.game(), f.bob(), "101411", Region.READY); // Political Ally (0 innate intercept)
        bobAlly.set(Attributes.INTERCEPT, 1);
        View bobOlder = createMinion(f.game(), f.bob(), "201733", Region.READY, 4); // cap 10
        bobOlder.set(Attributes.INTERCEPT, 1);
        View pp = createCard(f.game(), f.alice(), "101387", Region.HAND);
        startBleed(f);
        playModifier(f, pp, usableDefinitions(f.game(), pp, f.aliceVamp()).getFirst());

        ActionView action = f.game().view().currentAction().orElseThrow();
        action.set(Attributes.STEALTH, 1); // ensure stealth > 0 so penalized blockers (intercept 0) can cease block
        passActionDeclarationImpulse(f.game(), f.alice(), f.bob());
        // Younger vampire (cap 4 < 10) gets -1 intercept (1 - 1 = 0)
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        assertThat(action.intercept()).isZero();

        // Withdraw via ceaseBlock, Alice passes impulse back to Bob, test Ally -> -1 intercept (1 - 1 = 0)
        action.ceaseBlock(f.bob().id());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobAlly.id()).build());
        drain(f.game());
        assertThat(action.intercept()).isZero();

        // Withdraw, Alice passes impulse back to Bob, test equal-capacity vampire (cap 10) -> 0 penalty (1 - 0 = 1)
        action.ceaseBlock(f.bob().id());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobOlder.id()).build());
        drain(f.game());
        assertThat(action.intercept()).isEqualTo(1);
    }

    @Test
    void ominousChorusGrantsLasombraThreeVotesAsModifierAndReaction() {
        TwoPlayerFixture f = createFixture("200003", "200003"); // Aaron Duggan (Lasombra)
        View ocMod = createCard(f.game(), f.alice(), "102278", Region.HAND);
        View ocReact = createCard(f.game(), f.bob(), "102278", Region.HAND);
        startPoliticalAction(f);

        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        // Only usable during POLLING (not PRE_POLLING)
        assertThat(usableDefinitions(f.game(), ocMod, f.aliceVamp())).isEmpty();
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref.set(Attributes.IMPULSE_PLAYER, f.alice().id());
        int aliceBefore = ref.totalVotesForMinion(f.aliceVamp());
        playModifier(f, ocMod, usableDefinitions(f.game(), ocMod, f.aliceVamp()).getFirst());
        assertThat(ref.totalVotesForMinion(f.aliceVamp())).isEqualTo(aliceBefore + 3);

        // Pass POLLING impulse from Alice to Bob so Bob can play Ominous Chorus as a Reaction
        f.game().queue().push(Events.passReferendumImpulse(f.alice().id()));
        drain(f.game());
        int bobBefore = ref.totalVotesForMinion(f.bobVamp());
        GameActionDefinition reactDef = usableDefinitions(f.game(), ocReact, f.bobVamp()).getFirst();
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(reactDef.id())
                .subjectId(f.bobVamp().id()).providerId(ocReact.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(ref.totalVotesForMinion(f.bobVamp())).isEqualTo(bobBefore + 3);
    }

    @Test
    void absoluteTyrannyPenalizesNonPathVampiresAndProjectsToClientUi() {
        TwoPlayerFixture f = createFixture("201733", "201711"); // Aaradhya (Power & Inner Voice, POT PRE)
        f.bobVamp().set(Attributes.TITLE, Title.PRINCE.name()); // 2 votes, non-Path
        f.bobVamp().set(Attributes.VOTES, 0);
        View bobPriscus = createMinion(f.game(), f.bob(), "201711", Region.READY, 4);
        bobPriscus.set(Attributes.TITLE, Title.PRISCUS.name()); // 1 ballot, unaffected
        View at = createCard(f.game(), f.alice(), "102308", Region.HAND);
        startPoliticalAction(f);
        // Only usable during POLLING (not PRE_POLLING)
        assertThat(usableDefinitions(f.game(), at, f.aliceVamp())).isEmpty();
        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref.set(Attributes.IMPULSE_PLAYER, f.alice().id());

        List<GameActionDefinition> defs = usableDefinitions(f.game(), at, f.aliceVamp());
        assertThat(defs).hasSize(2); // inferior (+3 votes) & superior (non-Path -1 vote)
        int aliceBefore = ref.totalVotesForMinion(f.aliceVamp());
        playModifier(f, at, defs.get(1)); // play superior

        assertThat(ref.totalVotesForMinion(f.aliceVamp())).isEqualTo(aliceBefore); // Path follower unaffected
        assertThat(ref.totalVotesForMinion(f.bobVamp())).isEqualTo(1); // 2 - 1 = 1
        assertThat(ref.totalBallotsForMinion(bobPriscus)).isEqualTo(1); // ballots unaffected

        ClientGameUpdate update = ClientStateSerializer.builder().build().project(f.game(), f.bob().id());
        assertThat(update.referendum().arguments())
                .containsEntry(Attributes.NON_PATH_VOTE_PENALTIES, "Power and the Inner Voice:1");
    }

    @Test
    void subversionSupportsStealthAndBleedOptions() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (Cathari, PRE)
        View sub = createCard(f.game(), f.alice(), "102341", Region.HAND);
        startBleed(f);
        // Before any block attempt, only +1 bleed (limited) is usable (stealth options require stealth need)
        assertThat(usableDefinitions(f.game(), sub, f.aliceVamp())).hasSize(1);
        passActionDeclarationImpulse(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        List<GameActionDefinition> defs = usableDefinitions(f.game(), sub, f.aliceVamp());
        // All 3 options usable during BLOCK_ATTEMPT: +1 stealth, +1 bleed (limited), +1 stealth & +1 bleed (limited)
        assertThat(defs).hasSize(3);
        playModifier(f, sub, defs.get(2));
        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.bleedAmount()).isEqualTo(3); // base 2 + 1
    }

    @Test
    void whereTheVeilThinsEnforcesBlockAttemptCostAndMidBlockDecision() {
        TwoPlayerFixture f = createFixture("201734", "201733"); // Abderrahim (OBL) vs Aaradhya (no OBL)
        View bobAlly = createCard(f.game(), f.bob(), "100298", Region.READY);
        View bobObl = createMinion(f.game(), f.bob(), "201734", Region.READY, 4);
        View wvt = createCard(f.game(), f.alice(), "102285", Region.HAND);

        startBleed(f);
        passActionDeclarationImpulse(f.game(), f.alice(), f.bob());

        // Bob declares Braden (no OBL, 4 blood) as blocker BEFORE Where the Veil Thins is played
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        // Bob passes BLOCK_ATTEMPT impulse to Alice
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Alice plays superior Where the Veil Thins during BLOCK_ATTEMPT
        List<GameActionDefinition> defs = usableDefinitions(f.game(), wvt, f.aliceVamp());
        playModifier(f, wvt, defs.get(1));

        // Mandatory block_cost_decision prompt opens for Bob; UI action exposes BLOCK_ATTEMPT_COSTS
        assertThat(f.game().view().currentGameAction()).isPresent();
        assertThat(f.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.BLOCK_COST_DECISION);
        ClientGameUpdate ui = ClientStateSerializer.builder().build().project(f.game(), f.bob().id());
        assertThat(ui.action().arguments()).containsEntry(Attributes.BLOCK_ATTEMPT_COSTS, "BLOOD_NO_OBL:1");

        // Bob chooses WITHDRAW -> returns to SELECT_BLOCKERS with impulse on Bob
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.BLOCK_COST_CHOICE).value("WITHDRAW").build());
        drain(f.game());
        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.state()).isEqualTo(net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS);
        assertThat(action.blockingMinionId()).isEmpty();
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Allies cannot attempt to block under Where the Veil Thins [OBL]
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobAlly.id()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);

        // Vampire with [obl] can block without burning blood
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobObl.id()).build());
        drain(f.game());
        assertThat(bobObl.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void unthinkableHumiliationChargesBloodOrLifeAndReducesIntercept() {
        TwoPlayerFixture f = createFixture("201733", "201711"); // Aaradhya (Power & Inner Voice, POT PRE)
        View bobAlly = createCard(f.game(), f.bob(), "101411", Region.READY); // Political Ally (0 innate intercept)
        bobAlly.set(Attributes.LIFE, 2);
        bobAlly.set(Attributes.INTERCEPT, 1);
        View uh = createCard(f.game(), f.alice(), "102346", Region.HAND);

        startBleed(f);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), uh, f.aliceVamp());
        GameActionDefinition supUh = defs.stream()
                .filter(d -> d.name().startsWith("[POT]"))
                .findFirst()
                .orElseThrow();
        playModifier(f, uh, supUh); // superior [POT]

        passActionDeclarationImpulse(f.game(), f.alice(), f.bob());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobAlly.id()).build());
        drain(f.game());

        assertThat(bobAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isZero(); // 1 - 1 = 0
    }

    @Test
    void facelessNightLocksFailedBlockersBeforeResolution() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (OBF)
        View fn = createCard(f.game(), f.alice(), "100687", Region.HAND);

        startBleed(f);
        passActionDeclarationImpulse(f.game(), f.alice(), f.bob());

        // Bob attempts to block with 0 intercept
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        // Bob passes BLOCK_ATTEMPT impulse to Alice
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Alice plays superior Faceless Night (+1 stealth, failed blockers lock before resolution)
        List<GameActionDefinition> defs = usableDefinitions(f.game(), fn, f.aliceVamp());
        playModifier(f, fn, defs.get(1));

        // Block fails when BLOCK_ATTEMPT impulse passes (stealth 1 > intercept 0), then action resolves
        passAllActionImpulse(f.game(), f.alice(), f.bob());
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void magneticAuthorityAddsBloodToUncontrolledSabbatAfterPassedReferendum() {
        TwoPlayerFixture f = createFixture("201733", "201711"); // Aaradhya (Power & Inner Voice, DOM POT)
        View uncSabbat1 = createMinion(f.game(), f.alice(), "201734", Region.UNCONTROLLED, 1);
        View uncSabbat2 = createMinion(f.game(), f.alice(), "201736", Region.UNCONTROLLED, 2);
        View ma = createCard(f.game(), f.alice(), "102331", Region.HAND);

        startPoliticalAction(f);
        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        // Pass PRE_POLLING -> POLLING -> cast votes -> POST_REFERENDUM
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());
        int allVotes = ref.totalVotesForMinion(f.aliceVamp());
        f.game().queue().push(Events.castVotes(f.alice().id(), f.aliceVamp().id(), net.vekn.vtes.enums.VoteSide.FOR, allVotes, false));
        drain(f.game());
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());
        f.game().queue().push(Events.passReferendumImpulse(ref.impulsePlayerId().orElseThrow()));
        drain(f.game());

        assertThat(ref.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), ma, f.aliceVamp());
        assertThat(defs).hasSize(2);
        // Play superior [DOM]/[POT] -> +1 blood to each uncontrolled Sabbat vampire
        playModifier(f, ma, defs.get(1));

        assertThat(uncSabbat1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(uncSabbat2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }
}
