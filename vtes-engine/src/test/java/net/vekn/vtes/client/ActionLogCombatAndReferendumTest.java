package net.vekn.vtes.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Tests Phase 3 GameLog bridging for combat encounters (nested under blocked actions and
 * standalone combats) and referendums (terms, votes, Edge burns, and standalone Blood Hunts),
 * including JSON round-trip persistence.
 */
class ActionLogCombatAndReferendumTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private static Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, int blood) {
        Entity entity = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        entity.set(Attributes.BLOOD, Integer.toString(blood));
        entity.set(Attributes.LOCKED, "false");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static UUID extFor(Table t, UUID playerId) {
        return t.alice().id().equals(playerId) ? t.aliceExt() : t.bobExt();
    }

    @Test
    void combatEventsNestUnderBlockedActionLogAndSurviveJsonRoundTrip() {
        Table t = createTable();
        CardView attacker = spawnMinion(t, t.alice(), "201800", 4);
        CardView blocker = spawnMinion(t, t.bob(), "201803", 5);

        // Alice bleeds Bob -> Bob blocks -> Alice declares blocked -> enters combat
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(attacker.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // Advance combat through BEFORE_RANGE, DETERMINE_RANGE, CHOOSE_STRIKES, RESOLVE_STRIKES, PRESS, END
        for (int i = 0; i < 30 && t.game().view().currentCombat().isPresent(); i++) {
            CombatView combat = t.game().view().currentCombat().orElseThrow();
            UUID imp = combat.impulsePlayerId().orElse(t.alice().id());
            if (combat.step() == CombatStep.CHOOSE_STRIKES) {
                t.game().input().receive(extFor(t, imp), ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(imp).kind(StrikeKind.HAND_STRIKE).build());
            } else {
                t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            }
            t.game().handleAllEvents();
        }

        assertThat(t.game().view().currentCombat()).isEmpty();
        ClientGameUpdate update = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = update.actionLog();

        ClientActionLogEntry bleedRoot = log.stream()
                .filter(e -> StandardGameActions.BLEED.equals(e.gameActionId()))
                .findFirst().orElseThrow();
        List<ClientActionLogEntry> combatChildren = log.stream()
                .filter(e -> e.actionType() == GameActionType.COMBAT)
                .toList();

        assertThat(combatChildren).isNotEmpty();
        assertThat(combatChildren).allSatisfy(c -> assertThat(c.parentId()).isEqualTo(bleedRoot.id()));
        assertThat(combatChildren).anyMatch(c -> "combat_strike".equals(c.gameActionId()));
        assertThat(combatChildren).anyMatch(c -> "combat_damage".equals(c.gameActionId()));
        assertThat(combatChildren).anyMatch(c -> "combat_combat_end".equals(c.gameActionId()));

        // JSON round-trip preserves all combat child entries
        Game reloaded = new Game.Builder()
                .environment(t.env())
                .id(t.game().id())
                .fromJson(t.game().toJson())
                .build();
        ClientGameUpdate reloadedUpdate = t.env().clientStateSerializer()
                .project(reloaded, t.alice().id(), ClientSerializationMode.ALL);
        assertThat(reloadedUpdate.actionLog()).hasSize(log.size());
    }

    @Test
    void standaloneCombatCreatesRootAndNestsCombatEvents() {
        Table t = createTable();
        CardView v1 = spawnMinion(t, t.alice(), "201800", 4);
        CardView v2 = spawnMinion(t, t.bob(), "201803", 5);

        CombatView combat = CombatView.createStandalone(t.game(), v1.id(), v2.id());
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        combat.setRange(CombatRange.CLOSE);
        combat.recordCombatLog("STRIKE", v1.id(), "Hand strike for 1");
        combat.recordCombatLog("DAMAGE", v1.id(), "Deals 1 normal damage");

        ClientGameUpdate update = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = update.actionLog();
        assertThat(log).hasSize(3);

        ClientActionLogEntry root = log.get(0);
        assertThat(root.parentId()).isNull();
        assertThat(root.label()).isEqualTo("Combat");
        assertThat(root.detail()).contains(v1.card().name()).contains(v2.card().name());

        assertThat(log.get(1).parentId()).isEqualTo(root.id());
        assertThat(log.get(1).label()).isEqualTo("Strike");
        assertThat(log.get(1).detail()).isEqualTo("Hand strike for 1");

        assertThat(log.get(2).parentId()).isEqualTo(root.id());
        assertThat(log.get(2).label()).isEqualTo("Combat damage");
        assertThat(log.get(2).detail()).isEqualTo("Deals 1 normal damage");
    }

    @Test
    void standaloneBloodHuntLogsRootVotesEdgeBurnAndOutcome() {
        Table t = createTable();
        CardView diablerist = spawnMinion(t, t.alice(), "201800", 4);
        CardView bobPrince = spawnMinion(t, t.bob(), "200427", 8); // Epikasta (Prince, 2 votes)
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());

        // Start a standalone Blood Hunt referendum on Alice's vampire
        StandardGameActions.startBloodHuntReferendum(t.game(), diablerist, t.alice().id());
        t.game().handleAllEvents();

        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref.isBloodHunt()).isTrue();

        // Pass PRE_POLLING -> POLLING
        for (int i = 0; i < 4 && t.game().view().currentWindow() == GameWindow.REFERENDUM_PRE_POLLING; i++) {
            UUID imp = ref.impulsePlayerId().orElseThrow();
            t.game().input().receive(extFor(t, imp), PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        // Alice burns The Edge AGAINST; Bob casts Epikasta's 2 votes FOR; both pass -> Blood Hunt passes
        if (ref.impulsePlayerId().map(t.alice().id()::equals).orElse(false)) {
            t.game().input().receive(t.aliceExt(), CastVotes.builder()
                    .gameId(t.game().id()).playerId(t.alice().id())
                    .side(VoteSide.AGAINST).amount(1).burnEdge(true).build());
            t.game().handleAllEvents();
            t.game().input().receive(t.aliceExt(), PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(t.alice().id()).build());
            t.game().handleAllEvents();
        }
        t.game().input().receive(t.bobExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .sourceId(bobPrince.id()).side(VoteSide.FOR).amount(2).build());
        t.game().handleAllEvents();

        for (int i = 0; i < 6 && t.game().view().currentReferendum().isPresent(); i++) {
            UUID imp = t.game().view().currentReferendum().orElseThrow().impulsePlayerId().orElseThrow();
            t.game().input().receive(extFor(t, imp), PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        ClientGameUpdate update = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = update.actionLog();

        ClientActionLogEntry root = log.stream()
                .filter(e -> e.parentId() == null && "Blood Hunt".equals(e.label()))
                .findFirst().orElseThrow();
        assertThat(root.detail())
                .contains("target: " + diablerist.card().name())
                .contains("Referendum passed (2 for, 1 against)");

        ClientActionLogEntry edgeEntry = log.stream()
                .filter(e -> "referendum_burn_edge".equals(e.gameActionId()))
                .findFirst().orElseThrow();
        assertThat(edgeEntry.parentId()).isEqualTo(root.id());
        assertThat(edgeEntry.label()).isEqualTo("Burned The Edge");
        assertThat(edgeEntry.detail()).contains("1 vote AGAINST");

        ClientActionLogEntry voteEntry = log.stream()
                .filter(e -> "referendum_vote".equals(e.gameActionId()))
                .findFirst().orElseThrow();
        assertThat(voteEntry.parentId()).isEqualTo(root.id());
        assertThat(voteEntry.detail()).contains("2 votes FOR (2 for, 1 against)");
    }
}
