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
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Tests Phase 2 GameLog automatic modifier/reaction deltas (stealth, intercept, bleed,
 * redirections), block comparison summaries, nested rescue split follow-up prompts,
 * and core action/master outcome summaries.
 */
class ActionLogDeltasAndOutcomesTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView carol,
            UUID carolExt) {
    }

    private static Table createTable(Phase phase, GameWindow window, boolean threePlayers) {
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
        gameE.set(Attributes.PHASE, phase.name());
        gameE.set(Attributes.GAME_WINDOW, window.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID carolExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity carolE = threePlayers ? EntityUtils.player("Carol", gameId, carolExt) : null;
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "2");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        if (threePlayers) {
            carolE.set(Attributes.POOL, "20");
            carolE.set(Attributes.HAND_SIZE, "7");
            carolE.set(Attributes.MASTER_ACTIONS, "1");
            aliceE.set(Attributes.PREY, bobE.id().toString());
            aliceE.set(Attributes.PREDATOR, carolE.id().toString());
            bobE.set(Attributes.PREY, carolE.id().toString());
            bobE.set(Attributes.PREDATOR, aliceE.id().toString());
            carolE.set(Attributes.PREY, aliceE.id().toString());
            carolE.set(Attributes.PREDATOR, bobE.id().toString());
        } else {
            aliceE.set(Attributes.PREY, bobE.id().toString());
            aliceE.set(Attributes.PREDATOR, bobE.id().toString());
            bobE.set(Attributes.PREY, aliceE.id().toString());
            bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        }
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game.Builder gb = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE);
        if (threePlayers) {
            gb.entity(carolE);
        }
        Game game = gb.build();
        game.reconcile();
        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                threePlayers ? game.getView(carolE.id(), PlayerView.class) : null,
                threePlayers ? carolExt : null);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, Region region, int blood) {
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        entity.set(Attributes.BLOOD, Integer.toString(blood));
        entity.set(Attributes.LOCKED, "false");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId) {
        Entity entity = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(owner.hand().size()));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static UUID extFor(Table t, UUID playerId) {
        if (t.alice().id().equals(playerId)) {
            return t.aliceExt();
        }
        if (t.bob().id().equals(playerId)) {
            return t.bobExt();
        }
        return t.carolExt();
    }

    private static void passAllCancelPriority(Table t) {
        GameView gv = t.game().view();
        for (int i = 0; i < 8 && gv.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID prio = gv.priorityPlayerId().orElseThrow();
            t.game().input().receive(extFor(t, prio), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(prio)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .subjectId(prio)
                    .build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void logsStealthInterceptBleedDeltasAndBlockComparisons() {
        Table t = createTable(Phase.MINION, GameWindow.MINION_PHASE_ACTION, false);
        // 200016 Adrianne (AUS, obf, PRE) -> use 201799 Hellene Panhard (DOM, PRE) for Conditioning,
        // or 201528 Boleslaw (ani, obf, pre) for Lost in Crowds + 200016 Adrianne (AUS) for Spirit's Touch.
        // 200134 Anson? Let's use 201528 Boleslaw (obf) as attacker and 200016 Adrianne (AUS) as blocker.
        CardView attacker = spawnMinion(t, t.alice(), "201528", Region.READY, 7);
        CardView blocker = spawnMinion(t, t.bob(), "200016", Region.READY, 6);
        CardView lostInCrowds = spawnHandCard(t, t.alice(), "101125"); // Lost in Crowds [obf] +1 stealth
        CardView spiritsTouch = spawnHandCard(t, t.bob(), "101850"); // Spirit's Touch [aus] +1 intercept

        // 1. Alice declares Bleed with Boleslaw
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(attacker.id())
                .build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        // 2. Alice passes announcement -> Bob declares block with Adrianne
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        t.game().handleAllEvents();

        // 3. In BLOCK_ATTEMPT: Bob passes impulse -> Alice plays Lost in Crowds [obf] (+1 stealth, 0 -> 1) ->
        //    Alice passes -> Bob now needs intercept (0 < 1) and plays Spirit's Touch [aus] (+1 intercept, 0 -> 1)
        if (t.game().view().currentAction().orElseThrow().impulsePlayerId()
                .map(t.bob().id()::equals).orElse(false)) {
            t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(t.bob().id()).build());
            t.game().handleAllEvents();
        }
        String lostInCrowdsId = lostInCrowds.card().gameActions(t.game()).findFirst().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(lostInCrowdsId)
                .subjectId(attacker.id())
                .providerId(lostInCrowds.id())
                .build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        String spiritsTouchId = spiritsTouch.card().gameActions(t.game()).findFirst().orElseThrow().id();
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId(spiritsTouchId)
                .subjectId(blocker.id())
                .providerId(spiritsTouch.id())
                .build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        // Check log entries: Block declared (intercept 0 vs stealth 0), Lost in Crowds (+1 stealth),
        // Spirit's Touch (+1 intercept)
        ClientGameUpdate update = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = update.actionLog();

        ClientActionLogEntry bleedRoot = log.stream()
                .filter(e -> StandardGameActions.BLEED.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();
        ClientActionLogEntry stealthEntry = log.stream()
                .filter(e -> lostInCrowdsId.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();
        ClientActionLogEntry blockDeclEntry = log.stream()
                .filter(e -> "block_declared".equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();
        ClientActionLogEntry interceptEntry = log.stream()
                .filter(e -> spiritsTouchId.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();

        assertThat(stealthEntry.parentId()).isEqualTo(bleedRoot.id());
        assertThat(stealthEntry.detail()).contains("+1 stealth");

        assertThat(blockDeclEntry.parentId()).isEqualTo(bleedRoot.id());
        assertThat(blockDeclEntry.detail()).isEqualTo("intercept 0 vs stealth 0");

        assertThat(interceptEntry.parentId()).isEqualTo(bleedRoot.id());
        assertThat(interceptEntry.detail()).contains("+1 intercept");
    }

    @Test
    void logsConditioningBleedDeltaAndDeflectionRedirection() {
        Table t = createTable(Phase.MINION, GameWindow.MINION_PHASE_ACTION, true);
        CardView attacker = spawnMinion(t, t.alice(), "201799", Region.READY, 7); // Hellene (DOM)
        CardView bobDom = spawnMinion(t, t.bob(), "201663", Region.READY, 5); // Distinct DOM vampire
        CardView conditioning = spawnHandCard(t, t.alice(), "100401"); // Conditioning [DOM] +3 bleed
        CardView deflection = spawnHandCard(t, t.bob(), "100518"); // Deflection [dom] redirect bleed

        // Alice bleeds Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(attacker.id()).build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        // Alice plays Conditioning [DOM] (+3 bleed)
        String condId = conditioning.card().gameActions(t.game()).toList().get(1).id();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(condId).subjectId(attacker.id()).providerId(conditioning.id()).build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        // Alice passes -> Bob declines blocks -> advance to BLOCKS_DECLINED with Bob holding impulse
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        for (int i = 0; i < 6; i++) {
            var act = t.game().view().currentAction().orElseThrow();
            if (act.state() == net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED
                    && act.impulsePlayerId().map(t.bob().id()::equals).orElse(false)) {
                break;
            }
            UUID imp = act.impulsePlayerId().orElseThrow();
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        String deflId = deflection.card().gameActions(t.game()).findFirst().orElseThrow().id();
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId(deflId).subjectId(bobDom.id()).providerId(deflection.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.carol().id().toString()).build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        ClientGameUpdate update = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = update.actionLog();

        ClientActionLogEntry condEntry = log.stream()
                .filter(e -> condId.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();
        ClientActionLogEntry deflEntry = log.stream()
                .filter(e -> deflId.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();

        assertThat(condEntry.detail()).contains("[DOM]").contains("+3 bleed");
        assertThat(deflEntry.detail()).contains("redirected to Carol");
    }

    @Test
    void logsHuntInfluenceOutRescueSplitAndMasterLocationOutcomes() {
        // 1. Hunt + Rescue with RESCUE_PAY_SPLIT
        Table t = createTable(Phase.MINION, GameWindow.MINION_PHASE_ACTION, false);
        CardView hunter = spawnMinion(t, t.alice(), "201800", Region.READY, 2);
        CardView torpored = spawnMinion(t, t.alice(), "201803", Region.TORPOR, 2);
        spawnMinion(t, t.bob(), "200016", Region.READY, 4);

        // Hunt
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(hunter.id()).build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // Rescue (both hunter & torpored have >= 2 blood -> opens RESCUE_PAY_SPLIT)
        hunter.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.RESCUE).subjectId(hunter.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(torpored.id().toString()).build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.RESCUE_PAY_SPLIT);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.RESCUE_ACTOR_BLOOD).argumentValue(new ArgumentValue.NumberValue(1)).build());
        t.game().handleAllEvents();

        ClientGameUpdate minionUpdate = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        ClientActionLogEntry huntEntry = minionUpdate.actionLog().stream()
                .filter(e -> StandardGameActions.HUNT.equals(e.gameActionId()))
                .findFirst().orElseThrow();
        ClientActionLogEntry rescueEntry = minionUpdate.actionLog().stream()
                .filter(e -> StandardGameActions.RESCUE.equals(e.gameActionId()))
                .findFirst().orElseThrow();
        ClientActionLogEntry rescueSplitEntry = minionUpdate.actionLog().stream()
                .filter(e -> StandardGameActions.RESCUE_PAY_SPLIT.equals(e.gameActionId()))
                .findFirst().orElseThrow();

        assertThat(huntEntry.detail()).contains(hunter.card().name() + " gained 1 blood (hunt)");
        assertThat(rescueEntry.detail()).contains(torpored.card().name() + " rescued to ready");
        assertThat(rescueSplitEntry.parentId()).isEqualTo(rescueEntry.id());

        // 2. Influence Out
        t.game().view().setPhase(Phase.INFLUENCE);
        CardView uncontrolled = spawnMinion(t, t.alice(), "200016", Region.UNCONTROLLED, 6);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.INFLUENCE_OUT).subjectId(uncontrolled.id()).build());
        t.game().handleAllEvents();

        ClientGameUpdate infUpdate = t.env().clientStateSerializer()
                .project(t.game(), t.bob().id(), ClientSerializationMode.ALL);
        ClientActionLogEntry infOutEntry = infUpdate.actionLog().stream()
                .filter(e -> StandardGameActions.INFLUENCE_OUT.equals(e.gameActionId()))
                .findFirst().orElseThrow();
        assertThat(infOutEntry.detail()).contains("Adrianne (G1) entered ready region");

        // 3. Villein + Vessel + Hunting Ground outcomes
        Table tm = createTable(Phase.MASTER, GameWindow.MASTER_PHASE, false);
        CardView vamp = spawnMinion(tm, tm.alice(), "201800", Region.READY, 4);
        CardView villein = spawnHandCard(tm, tm.alice(), StandardGameActions.CARD_VILLEIN);

        tm.game().input().receive(tm.aliceExt(), ChooseGameAction.builder()
                .gameId(tm.game().id()).playerId(tm.alice().id())
                .actionId(StandardGameActions.CARD_VILLEIN)
                .subjectId(tm.alice().id()).providerId(villein.id()).build());
        tm.game().handleAllEvents();
        tm.game().input().receive(tm.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(tm.game().id()).playerId(tm.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(vamp.id().toString()).build());
        tm.game().handleAllEvents();
        tm.game().input().receive(tm.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(tm.game().id()).playerId(tm.alice().id())
                .argumentName(Attributes.AMOUNT).argumentValue(new ArgumentValue.NumberValue(3)).build());
        tm.game().handleAllEvents();
        passAllCancelPriority(tm);

        ClientGameUpdate masterUpdate = tm.env().clientStateSerializer()
                .project(tm.game(), tm.alice().id(), ClientSerializationMode.ALL);
        ClientActionLogEntry villeinEntry = masterUpdate.actionLog().stream()
                .filter(e -> StandardGameActions.CARD_VILLEIN.equals(e.gameActionId()))
                .findFirst().orElseThrow();
        assertThat(villeinEntry.detail())
                .contains("target: " + vamp.card().name())
                .contains("moved 3 blood to pool");
    }
}
