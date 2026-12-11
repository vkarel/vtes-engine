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
import net.vekn.vtes.messages.ChooseGameAction;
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
 * Tests Phase 1 GameLog invariants: unified logging of follow-up prompts,
 * master/dependent action parenting, human-readable argument enrichment,
 * hidden-region redaction, and JSON round-trip persistence.
 */
class ActionLogHierarchyAndArgumentsTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private static Table createTable(Phase phase, GameWindow window) {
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
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "2");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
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

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId) {
        Entity entity = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(owner.hand().size()));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnUncontrolled(Table t, PlayerView owner, String cardId, int blood) {
        Entity entity = EntityUtils.card(cardId, Region.UNCONTROLLED, owner.id(), owner.id());
        entity.set(Attributes.BLOOD, Integer.toString(blood));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static void passAllCancelPriority(Table t) {
        GameView gv = t.game().view();
        for (int i = 0; i < 6 && gv.currentWindow() == GameWindow.CANCEL_WINDOW; i++) {
            UUID prio = gv.priorityPlayerId().orElseThrow();
            UUID prioExt = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(prioExt, ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(prio)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .subjectId(prio)
                    .build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void masterCardEnrichesTargetMinionInLogAndDeliversDirtyUpdate() {
        Table t = createTable(Phase.MASTER, GameWindow.MASTER_PHASE);
        CardView vampire = spawnMinion(t, t.alice(), "201800", 4);
        CardView bloodDoll = spawnHandCard(t, t.alice(), "100199"); // Blood Doll
        t.game().clearDirty();

        // Alice plays Blood Doll -> pauses in GATHERING_ARGUMENTS (hidden from Bob)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100199")
                .subjectId(t.alice().id())
                .providerId(bloodDoll.id())
                .build());
        t.game().handleAllEvents();

        ClientGameUpdate bobHidden = t.env().clientStateSerializer()
                .project(t.game(), t.bob().id(), ClientSerializationMode.ALL);
        assertThat(bobHidden.actionLog()).isNullOrEmpty();
        t.game().clearDirty();

        // Alice chooses vampire as target -> enters CANCEL_WINDOW with enriched target name
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(vampire.id().toString())
                .build());
        t.game().handleAllEvents();

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        ClientGameUpdate bobDirty = t.env().clientStateSerializer()
                .project(t.game(), t.bob().id(), ClientSerializationMode.DIRTY);
        assertThat(bobDirty.actionLog()).hasSize(1);
        ClientActionLogEntry entry = bobDirty.actionLog().getFirst();
        assertThat(entry.parentId()).isNull();
        assertThat(entry.label()).isEqualTo("Blood Doll");
        assertThat(entry.detail()).contains("target: " + vampire.card().name());
        assertThat(entry.detail()).doesNotContain(vampire.id().toString());
    }

    @Test
    void dependentMasterFollowUpPromptNestsUnderMasterAndClearsBeforeNextMaster() {
        Table t = createTable(Phase.MASTER, GameWindow.MASTER_PHASE);
        CardView aliceVamp = spawnMinion(t, t.alice(), "201800", 4);
        CardView bobVamp = spawnMinion(t, t.bob(), "200083", 9); // capacity 9 (valid Golconda target)
        CardView golconda = spawnHandCard(t, t.alice(), "100842"); // Golconda: Inner Peace
        CardView bloodDoll = spawnHandCard(t, t.alice(), "100199"); // Blood Doll
        t.game().clearDirty();

        // 1. Alice plays Golconda targeting Bob's vampire -> opens GOLCONDA_CANCEL_PROMPT for Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100842")
                .subjectId(golconda.id())
                .providerId(golconda.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(bobVamp.id().toString())
                .build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.GOLCONDA_CANCEL_PROMPT);

        // Bob chooses to cancel Golconda (burn 2 pool)
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .argumentName(Attributes.GOLCONDA_CANCEL_CHOICE)
                .value("CANCEL")
                .build());
        t.game().handleAllEvents();

        // 2. Alice plays a second Master card (Blood Doll) -> must be a fresh root, NOT nested under Golconda
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100199")
                .subjectId(t.alice().id())
                .providerId(bloodDoll.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(aliceVamp.id().toString())
                .build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        ClientGameUpdate full = t.env().clientStateSerializer()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = full.actionLog();
        assertThat(log).hasSize(3);

        ClientActionLogEntry golcondaEntry = log.get(0);
        ClientActionLogEntry golcondaPromptEntry = log.get(1);
        ClientActionLogEntry bloodDollEntry = log.get(2);

        assertThat(golcondaEntry.parentId()).isNull();
        assertThat(golcondaEntry.label()).isEqualTo("Golconda: Inner Peace");
        assertThat(golcondaEntry.detail()).contains("target: " + bobVamp.card().name());

        assertThat(golcondaPromptEntry.parentId()).isEqualTo(golcondaEntry.id());
        assertThat(golcondaPromptEntry.gameActionId()).isEqualTo(StandardGameActions.GOLCONDA_CANCEL_PROMPT);
        assertThat(golcondaPromptEntry.playerName()).isEqualTo("Bob");
        assertThat(golcondaPromptEntry.detail()).isNotBlank();

        assertThat(bloodDollEntry.parentId()).isNull();
        assertThat(bloodDollEntry.label()).isEqualTo("Blood Doll");
        assertThat(bloodDollEntry.detail()).contains("target: " + aliceVamp.card().name());
    }

    @Test
    void followUpPromptsViaOpenFollowUpPromptNestUnderParentActionAndRedactHiddenCards() {
        Table t = createTable(Phase.MINION, GameWindow.MINION_PHASE_ACTION);
        // 201528 Boleslaw Gutowski (Anarch, ani/obf/pre) can play Break the Bonds (ani+obf+pre)
        CardView actor = spawnMinion(t, t.alice(), "201528", 7);
        CardView bobMinion = spawnMinion(t, t.bob(), "201803", 5);
        CardView uncontrolled = spawnUncontrolled(t, t.alice(), "201800", 0);
        CardView breakTheBonds = spawnHandCard(t, t.alice(), "102247");
        String btbActionId = breakTheBonds.card().gameActions(t.game())
                .filter(d -> d.isUsable(t.game(), actor))
                .toList()
                .getFirst()
                .id();

        // Declare Break the Bonds [ani][obf][pre] -> opens chained BREAK_THE_BONDS_LOCK then BREAK_THE_BONDS_BLOOD
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(btbActionId)
                .subjectId(actor.id())
                .providerId(breakTheBonds.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.EFFECT_DISCIPLINES)
                .value("ani,obf,pre")
                .build());
        t.game().handleAllEvents();
        passAllCancelPriority(t);

        // Pass action impulse -> Bob declines blocks -> both pass -> resolves Break the Bonds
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

        // Follow-up 1: lock a minion (Bob's minion)
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.BREAK_THE_BONDS_LOCK);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(bobMinion.id().toString())
                .build());
        t.game().handleAllEvents();

        // Follow-up 2: add 1 blood to uncontrolled vampire (must NOT leak vampire name!)
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.BREAK_THE_BONDS_BLOOD);
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(uncontrolled.id().toString())
                .build());
        t.game().handleAllEvents();

        // Inspect from Bob's perspective + verify JSON round-trip
        ClientGameUpdate bobFull = t.env().clientStateSerializer()
                .project(t.game(), t.bob().id(), ClientSerializationMode.ALL);
        List<ClientActionLogEntry> log = bobFull.actionLog();

        ClientActionLogEntry root = log.stream()
                .filter(e -> btbActionId.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();
        ClientActionLogEntry lockFollowUp = log.stream()
                .filter(e -> StandardGameActions.BREAK_THE_BONDS_LOCK.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();
        ClientActionLogEntry bloodFollowUp = log.stream()
                .filter(e -> StandardGameActions.BREAK_THE_BONDS_BLOOD.equals(e.gameActionId()))
                .findFirst()
                .orElseThrow();

        assertThat(root.parentId()).isNull();
        assertThat(lockFollowUp.parentId()).isEqualTo(root.id());
        assertThat(lockFollowUp.detail()).contains("target: " + bobMinion.card().name());

        assertThat(bloodFollowUp.parentId()).isEqualTo(root.id());
        assertThat(bloodFollowUp.detail()).contains("target: uncontrolled vampire");
        assertThat(bloodFollowUp.detail()).doesNotContain(uncontrolled.card().name());

        // Round-trip serialization preserves hierarchy & details
        Game reloaded = new Game.Builder()
                .environment(t.env())
                .id(t.game().id())
                .fromJson(t.game().toJson())
                .build();
        ClientGameUpdate reloadedUpdate = t.env().clientStateSerializer()
                .project(reloaded, t.bob().id(), ClientSerializationMode.ALL);
        assertThat(reloadedUpdate.actionLog())
                .extracting(ClientActionLogEntry::gameActionId, ClientActionLogEntry::parentId, ClientActionLogEntry::detail)
                .containsExactlyElementsOf(log.stream()
                        .map(e -> org.assertj.core.groups.Tuple.tuple(e.gameActionId(), e.parentId(), e.detail()))
                        .toList());
    }
}
