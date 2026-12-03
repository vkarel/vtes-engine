package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for the remaining 2-Player allowed Political Action cards.
 */
class TwoPlayerPoliticalActionsTest {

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
                "100001", // .44 Magnum (Equipment)
                "100056", // Anarch Salon
                "100135", // The Barrens (Location)
                "100294", // Cardinal Benediction
                "100557", // Disputed Territory
                "100570", // Domain Challenge
                "101631", // Revolutionary Council
                "102312", // Cold War
                "102318", // Empires Fall
                "201576", // Aline Gadeke (Anarch)
                "201664", // Adrino Manauara (Anarch Baron)
                "201702", // Marcos Belegrad (Camarilla Prince)
                "201711", // Braden White (cap 4)
                "201733", // Aaradhya (Sabbat Cardinal, cap 10)
                "201734", // Abderrahim (Sabbat untitled, cap 9)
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
        if (region == Region.HAND || region == Region.ASH_HEAP || region == Region.CRYPT) {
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

    private void passReferendumToEnd(Game game, PlayerView voter, View votingVamp, int votesFor) {
        for (int i = 0; i < 2; i++) {
            ReferendumView ref = game.view().currentReferendum().orElse(null);
            if (ref == null) {
                return;
            }
            UUID imp = ref.impulsePlayerId().orElseThrow();
            game.queue().push(Events.passReferendumImpulse(imp));
            drain(game);
        }
        if (votesFor > 0 && votingVamp != null) {
            ReferendumView ref = game.view().currentReferendum().orElseThrow();
            int allVotes = ref.totalVotesForMinion(votingVamp);
            game.queue().push(Events.castVotes(voter.id(), votingVamp.id(), VoteSide.FOR, allVotes, false));
            drain(game);
        }
        for (int i = 0; i < 4; i++) {
            ReferendumView ref = game.view().currentReferendum().orElse(null);
            if (ref == null) {
                return;
            }
            UUID imp = ref.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            game.queue().push(Events.passReferendumImpulse(imp));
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

    @Test
    void anarchSalonGivesReadyAnarchsOneBloodAndControllersOnePool() {
        TwoPlayerFixture f = createFixture("201664", "201576"); // Adrino (Anarch Baron, 2 votes), Aline (Anarch)
        f.aliceVamp().set(Attributes.BLOOD, 2);
        f.bobVamp().set(Attributes.BLOOD, 2);
        f.bobVamp().set(Attributes.CONTESTED, true); // Contested Anarch must not gain blood or grant pool
        View salon = createCard(f.game(), f.alice(), "100056", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), salon, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(salon.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(f.alice().pool()).isEqualTo(31);
        assertThat(f.bob().pool()).isEqualTo(30);
    }

    @Test
    void cardinalBenedictionBlocksNonSabbatVotesAndGrantsCardinalTitle() {
        TwoPlayerFixture f = createFixture("201733", "201702"); // Aaradhya (Sabbat Cardinal), Marcos (Camarilla Prince)
        f.bobVamp().set(Attributes.TITLE, Title.PRISCUS.name()); // verify ballots also blocked for non-Sabbat
        View targetSabbat = createMinion(f.game(), f.alice(), "201734", Region.READY, 4); // cap 9
        targetSabbat.set(Attributes.TITLE, Title.BISHOP.name()); // existing title will be replaced
        View cb = createCard(f.game(), f.alice(), "100294", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), cb, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cb.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(targetSabbat.id().toString()).build());
        drain(f.game());

        ReferendumView ref = f.game().view().currentReferendum().orElseThrow();
        // Camarilla vampire cannot cast votes or ballots during Cardinal Benediction
        assertThat(ref.totalVotesForMinion(f.bobVamp())).isZero();
        assertThat(ref.totalBallotsForMinion(f.bobVamp())).isZero();
        assertThat(ref.totalVotesForMinion(f.aliceVamp())).isGreaterThanOrEqualTo(3);
        // Dynamic PRE_POLLING restriction can also prohibit a sect
        ref.prohibitVoterSect(Sect.INDEPENDENT);
        assertThat(ref.isMinionEligibleToVote(f.aliceVamp())).isTrue();

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);

        assertThat(cb.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cb.attachedToId()).contains(targetSabbat.id());
        assertThat(targetSabbat.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.CARDINAL);
    }

    @Test
    void disputedTerritoryTransfersLocationControl() {
        TwoPlayerFixture f = createFixture("201702", "201711"); // Marcos (Prince, 2 votes)
        View bobLoc = createCard(f.game(), f.bob(), "100135", Region.IN_PLAY);
        View contestedLoc = createCard(f.game(), f.bob(), "100135", Region.IN_PLAY);
        contestedLoc.set(Attributes.CONTESTED, true);
        View dt = createCard(f.game(), f.alice(), "100557", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), dt, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(dt.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_CARD).value(contestedLoc.id().toString()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(bobLoc.id().toString()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(f.alice().id().toString()).build());
        drain(f.game());

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);
        assertThat(bobLoc.controllerId()).isEqualTo(f.alice().id());
    }

    @Test
    void domainChallengeBurnsOnePoolPerLockedMinion() {
        TwoPlayerFixture f = createFixture("201702", "201711"); // Marcos (Prince, 2 votes)
        View bobLockedTorpor = createMinion(f.game(), f.bob(), "201711", Region.TORPOR, 0);
        bobLockedTorpor.set(Attributes.LOCKED, true); // Locked in torpor counts!
        View aliceContestedLocked = createMinion(f.game(), f.alice(), "201711", Region.READY, 4);
        aliceContestedLocked.set(Attributes.LOCKED, true);
        aliceContestedLocked.set(Attributes.CONTESTED, true); // Contested does not count!
        f.bobVamp().set(Attributes.LOCKED, true); // Bob has 2 locked minions (1 ready + 1 torpor), Alice has 1 (Marcos)
        View dc = createCard(f.game(), f.alice(), "100570", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), dc, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(dc.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);

        assertThat(f.alice().pool()).isEqualTo(29);
        assertThat(f.bob().pool()).isEqualTo(28);
    }

    @Test
    void revolutionaryCouncilLocksAnarchsAndBurnsAllocatedTargets() {
        TwoPlayerFixture f = createFixture("201664", "201711"); // Adrino (Anarch Baron, 2 votes)
        View aliceAnarch2 = createMinion(f.game(), f.alice(), "201576", Region.READY, 4);
        View aliceAnarch3 = createMinion(f.game(), f.alice(), "201576", Region.READY, 4);
        View bobLoc = createCard(f.game(), f.bob(), "100135", Region.IN_PLAY);
        View bobEquip = createCard(f.game(), f.bob(), "100001", Region.IN_PLAY);
        f.bobVamp().attachView(bobEquip);
        View rc = createCard(f.game(), f.alice(), "101631", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), rc, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(rc.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Choose X = 2 ready unlocked Anarchs (aliceAnarch2 + aliceAnarch3) -> 2X = 4 points
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINIONS)
                .value(aliceAnarch2.id() + "," + aliceAnarch3.id()).build());
        drain(f.game());

        // Allocate 2 to Bob (pool), 1 to bobLoc, 1 to bobEquip (total 4)
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.ALLOCATIONS)
                .value(f.bob().id() + "=2," + bobLoc.id() + "=1," + bobEquip.id() + "=1").build());
        drain(f.game());

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);

        assertThat(aliceAnarch2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.bob().pool()).isEqualTo(28);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobEquip.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.bobVamp().attachedViews()).doesNotContain(bobEquip);

        // X = 0 ("NONE", "NONE") is legal even when Baron is the only Anarch
        TwoPlayerFixture fZero = createFixture("201664", "201711");
        View rcZero = createCard(fZero.game(), fZero.alice(), "101631", Region.HAND);
        fZero.game().input().receive(fZero.aliceExtId(), ChooseGameAction.builder()
                .gameId(fZero.game().id()).playerId(fZero.alice().id())
                .actionId(usableDefinitions(fZero.game(), rcZero, fZero.aliceVamp()).getFirst().id())
                .subjectId(fZero.aliceVamp().id()).providerId(rcZero.id()).build());
        drain(fZero.game());
        passAllCancel(fZero.game());
        drain(fZero.game());
        passAllActionImpulse(fZero.game(), fZero.alice(), fZero.bob());
        fZero.game().input().receive(fZero.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(fZero.game().id()).playerId(fZero.alice().id())
                .argumentName(Attributes.TARGET_MINIONS).value("NONE").build());
        drain(fZero.game());
        fZero.game().input().receive(fZero.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(fZero.game().id()).playerId(fZero.alice().id())
                .argumentName(Attributes.ALLOCATIONS).value("NONE").build());
        drain(fZero.game());
        passReferendumToEnd(fZero.game(), fZero.alice(), fZero.aliceVamp(), 1);
        assertThat(fZero.bob().pool()).isEqualTo(30);
    }

    @Test
    void coldWarBurnsPoolAndOrLocationDependingOnTitle() {
        TwoPlayerFixture f = createFixture("201733", "201711"); // Aaradhya (Sabbat Cardinal)
        View bobLoc = createCard(f.game(), f.bob(), "100135", Region.IN_PLAY);
        View contestedLoc = createCard(f.game(), f.bob(), "100135", Region.IN_PLAY);
        contestedLoc.set(Attributes.CONTESTED, true);
        View cw = createCard(f.game(), f.alice(), "102312", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), cw, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cw.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        // Cardinal can choose both a Methuselah and a non-contested location
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
        drain(f.game());
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_CARD).value(contestedLoc.id().toString()).build());
            drain(f.game());
        }).isInstanceOf(RuntimeException.class);
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(bobLoc.id().toString()).build());
        drain(f.game());

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);

        assertThat(f.bob().pool()).isEqualTo(27);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Non-Cardinal/Regent titled Sabbat (e.g. Bishop) cannot choose both
        TwoPlayerFixture f2 = createFixture("201734", "201711");
        f2.aliceVamp().set(Attributes.TITLE, Title.BISHOP.name());
        View bobLoc2 = createCard(f2.game(), f2.bob(), "100135", Region.IN_PLAY);
        View cw2 = createCard(f2.game(), f2.alice(), "102312", Region.HAND);

        f2.game().input().receive(f2.aliceExtId(), ChooseGameAction.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .actionId(usableDefinitions(f2.game(), cw2, f2.aliceVamp()).getFirst().id())
                .subjectId(f2.aliceVamp().id()).providerId(cw2.id()).build());
        drain(f2.game());
        passAllCancel(f2.game());
        drain(f2.game());
        passAllActionImpulse(f2.game(), f2.alice(), f2.bob());

        f2.game().input().receive(f2.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .argumentName(Attributes.TARGET_PLAYER).value("NONE").build());
        drain(f2.game());
        f2.game().input().receive(f2.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(bobLoc2.id().toString()).build());
        drain(f2.game());

        ReferendumView ref2 = f2.game().view().currentReferendum().orElseThrow();
        assertThat(ref2.targetPlayerId()).isEmpty();
        passReferendumToEnd(f2.game(), f2.alice(), f2.aliceVamp(), 1);
        assertThat(bobLoc2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f2.bob().pool()).isEqualTo(30);
    }

    @Test
    void empiresFallBurnsOneOrFourPoolBasedOnCapEightVampire() {
        TwoPlayerFixture f = createFixture("201733", "201734"); // Alice Cardinal (cap 10), Bob (cap 9)
        View ef = createCard(f.game(), f.alice(), "102318", Region.HAND);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(usableDefinitions(f.game(), ef, f.aliceVamp()).getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(ef.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_PLAYERS).value(f.bob().id().toString()).build());
        drain(f.game());

        passReferendumToEnd(f.game(), f.alice(), f.aliceVamp(), 1);

        // Bob controls cap 9 ready vampire -> 1 + 3 = 4 pool burned
        assertThat(f.bob().pool()).isEqualTo(26);

        // Contested cap 8+ vampire does not trigger +3 pool burn
        TwoPlayerFixture f2 = createFixture("201733", "201734");
        f2.bobVamp().set(Attributes.CONTESTED, true);
        View ef2 = createCard(f2.game(), f2.alice(), "102318", Region.HAND);
        f2.game().input().receive(f2.aliceExtId(), ChooseGameAction.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .actionId(usableDefinitions(f2.game(), ef2, f2.aliceVamp()).getFirst().id())
                .subjectId(f2.aliceVamp().id()).providerId(ef2.id()).build());
        drain(f2.game());
        passAllCancel(f2.game());
        drain(f2.game());
        passAllActionImpulse(f2.game(), f2.alice(), f2.bob());
        f2.game().input().receive(f2.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f2.game().id()).playerId(f2.alice().id())
                .argumentName(Attributes.TARGET_PLAYERS).value(f2.bob().id().toString()).build());
        drain(f2.game());
        passReferendumToEnd(f2.game(), f2.alice(), f2.aliceVamp(), 1);
        assertThat(f2.bob().pool()).isEqualTo(29);
    }
}
