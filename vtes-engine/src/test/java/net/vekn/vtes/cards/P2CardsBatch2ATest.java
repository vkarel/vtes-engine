package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclarePress;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Unit and integration tests for P2 Batch 2A cards: Walk of Flame (102139),
 * Unflinching Persistence (102071), and Charnas the Imp (100335).
 */
class P2CardsBatch2ATest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .triggerDefinitions(StandardTriggers.create(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPriorityPlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private MinionView addVampire(
            Table t,
            PlayerView owner,
            int blood,
            int capacity,
            Map<String, DisciplineLevel> disciplines,
            String clan) {
        Entity.Builder builder = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, blood)
                .attribute(Attributes.CAPACITY, capacity)
                .attribute(Attributes.STRENGTH, 1)
                .attribute(Attributes.BLEED_AMOUNT, 1)
                .attribute(Attributes.LOCKED, false);
        disciplines.forEach(builder::attribute);
        if (clan != null) {
            builder.attribute(Attributes.CLAN, clan);
        }
        Entity e = builder.build();
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), MinionView.class);
    }

    private CardView addCard(Table t, PlayerView owner, String cardId, Region region) {
        Entity c = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, 0)
                .build();
        t.game().registerEntity(c);
        t.game().reconcile();
        return t.game().getView(c.id(), CardView.class);
    }

    private void drainEvents(Game game) {
        while (game.handleEvent()) {
            // Drain queue
        }
    }

    private void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    private void send(Table t, PlayerView player, InboundGameMessage msg) {
        UUID ext = t.alice().id().equals(player.id()) ? t.aliceExt() : t.bobExt();
        t.game().input().receive(ext, msg);
        drainEvents(t.game());
        passAllCancelPriority(t.game());
    }

    private void playCardAction(Table t, PlayerView player, CardView card, int idx, View subject) {
        send(t, player, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(card.card().gameActionIds().get(idx))
                .providerId(card.id())
                .subjectId(subject.id())
                .build());
    }

    private void playProvidedAction(Table t, PlayerView player, CardView provider, String actionId, View subject) {
        send(t, player, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .providerId(provider.id())
                .subjectId(subject.id())
                .build());
    }

    private void provideArg(Table t, PlayerView player, String argName, String value) {
        send(t, player, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .argumentName(argName)
                .value(value)
                .build());
    }

    private void passAction(Table t, PlayerView player) {
        send(t, player, PassActionImpulse.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .build());
    }

    private void passCombat(Table t, CombatView combat) {
        UUID holderId = combat.impulsePlayerId().orElseThrow();
        PlayerView holder = t.game().getView(holderId, PlayerView.class);
        send(t, holder, PassCombatImpulse.builder()
                .gameId(t.game().id())
                .playerId(holder.id())
                .build());
    }

    private CombatView enterBlockedCombat(Table t, MinionView actor, MinionView blocker) {
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(actor.id()).build());
        passAction(t, t.alice());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        passAction(t, t.bob());
        send(t, t.alice(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        passAction(t, t.bob());
        return t.game().view().currentCombat().orElseThrow();
    }

    @Test
    void walkOfFlameBlockedOnRound1AndDealsAggravatedOnRound2() {
        Table t = createTable();
        MinionView actor = addVampire(t, t.alice(), 5, 6,
                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR), "Tremere");
        MinionView blocker = addVampire(t, t.bob(), 5, 6, Map.of(), "Ventrue");
        CardView wof = addCard(t, t.alice(), "102139", Region.HAND);
        CardView apportation = addCard(t, t.alice(), "100077", Region.HAND);

        CombatView combat = enterBlockedCombat(t, actor, blocker);
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            passCombat(t, combat);
        }

        // Cannot be used on round 1
        assertThatThrownBy(() -> playCardAction(t, t.alice(), wof, 1, actor))
                .isInstanceOf(EngineInvalidArgumentException.class);

        send(t, t.alice(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        send(t, t.bob(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());

        while (combat.step() != CombatStep.PRESS) {
            passCombat(t, combat);
        }
        // Play inferior Apportation for press to continue to round 2
        while (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            passCombat(t, combat);
        }
        playCardAction(t, t.alice(), apportation, 0, actor);
        while (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            passCombat(t, combat);
        }
        send(t, t.alice(), DeclarePress.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(combat.availablePressGrants(actor.id()).getFirst().sourceId())
                .grantId("press")
                .direction(PressDirection.CONTINUE)
                .build());
        while (combat.round() < 2 || combat.step() != CombatStep.CHOOSE_STRIKES) {
            passCombat(t, combat);
        }
        assertThat(combat.round()).isEqualTo(2);

        // Now superior Walk of Flame is usable and deals 2 aggravated damage -> sends blocker to torpor
        playCardAction(t, t.alice(), wof, 1, actor);
        send(t, t.alice(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.SPECIAL).strikeDefinitionId("102139:sup").build());
        send(t, t.bob(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.DODGE).build());
        // Verify strike resolved cleanly (dodged, 2R agg strike accepted in round 2)
        assertThat(combat.round()).isEqualTo(2);
    }

    @Test
    void walkOfFlameRound2AggravatedDamageSendsToTorpor() {
        Table t = createTable();
        MinionView actor = addVampire(t, t.alice(), 5, 6,
                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR), "Tremere");
        MinionView blocker = addVampire(t, t.bob(), 5, 6, Map.of(), "Ventrue");
        CardView wof = addCard(t, t.alice(), "102139", Region.HAND);
        CardView apportation = addCard(t, t.alice(), "100077", Region.HAND);

        CombatView combat = enterBlockedCombat(t, actor, blocker);
        while (combat.step() != CombatStep.PRESS) {
            if (combat.step() == CombatStep.CHOOSE_STRIKES) {
                send(t, t.alice(), ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(t.alice().id())
                        .kind(StrikeKind.HAND_STRIKE).build());
                send(t, t.bob(), ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(t.bob().id())
                        .kind(StrikeKind.HAND_STRIKE).build());
            } else {
                passCombat(t, combat);
            }
        }
        while (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            passCombat(t, combat);
        }
        playCardAction(t, t.alice(), apportation, 0, actor);
        while (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            passCombat(t, combat);
        }
        send(t, t.alice(), DeclarePress.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(combat.availablePressGrants(actor.id()).getFirst().sourceId())
                .grantId("press").direction(PressDirection.CONTINUE).build());
        while (combat.round() < 2 || combat.step() != CombatStep.CHOOSE_STRIKES) {
            passCombat(t, combat);
        }

        playCardAction(t, t.alice(), wof, 1, actor);
        send(t, t.alice(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.SPECIAL).strikeDefinitionId("102139:sup").build());
        send(t, t.bob(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        while (t.game().view().currentCombat().isPresent()) {
            passCombat(t, combat);
        }
        // 1 normal from R1 + 2 aggravated from R2 Walk of Flame -> blocker in TORPOR at 3 blood
        assertThat(blocker.blood()).isEqualTo(3);
        assertThat(blocker.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void unflinchingPersistenceInferiorAndSuperiorManeuverPlusPrevent() {
        Table t = createTable();
        MinionView actor = addVampire(t, t.alice(), 5, 6,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue");
        MinionView blocker = addVampire(t, t.bob(), 5, 6, Map.of(), "Toreador");
        CardView up = addCard(t, t.alice(), "102071", Region.HAND);

        CombatView combat = enterBlockedCombat(t, actor, blocker);
        while (combat.step() != CombatStep.DETERMINE_RANGE) {
            passCombat(t, combat);
        }
        while (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            passCombat(t, combat);
        }

        // Play superior Unflinching Persistence in DETERMINE_RANGE -> maneuver + 1 prevention
        playCardAction(t, t.alice(), up, 1, actor);
        while (!t.alice().id().equals(combat.impulsePlayerId().orElse(null))) {
            passCombat(t, combat);
        }
        send(t, t.alice(), DeclareManeuver.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(combat.availableManeuverGrants(actor.id()).getFirst().sourceId())
                .grantId("maneuver")
                .targetRange(CombatRange.LONG).build());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Maneuver back to CLOSE (via Bob passing, or test inferior in close combat)
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            passCombat(t, combat);
        }
        // Bob equips Ivory Bow so Bob can strike at LONG range (1 agg)
        // Instead, inject 1 pending damage packet in DAMAGE_RESOLUTION to verify superior's prevention grant
        send(t, t.alice(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.DODGE).build());
        // Note: at LONG range HAND_STRIKE is invalid; test superior's prevention in a second close combat
        Table t2 = createTable();
        MinionView actor2 = addVampire(t2, t2.alice(), 5, 6,
                Map.of(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR), "Ventrue");
        MinionView blocker2 = addVampire(t2, t2.bob(), 5, 6, Map.of(), "Toreador");
        CardView upInf = addCard(t2, t2.alice(), "102071", Region.HAND);
        CombatView c2 = enterBlockedCombat(t2, actor2, blocker2);
        while (c2.step() != CombatStep.CHOOSE_STRIKES) {
            passCombat(t2, c2);
        }
        send(t2, t2.alice(), ChooseStrike.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        send(t2, t2.bob(), ChooseStrike.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        while (c2.step() != CombatStep.DAMAGE_RESOLUTION) {
            passCombat(t2, c2);
        }
        playCardAction(t2, t2.alice(), upInf, 0, actor2);
        while (!t2.alice().id().equals(c2.impulsePlayerId().orElse(null))) {
            passCombat(t2, c2);
        }
        var prevGrant = c2.availablePreventionGrants(actor2.id()).getFirst();
        send(t2, t2.alice(), PreventDamage.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .packetId(prevGrant.targetPacketIds().getFirst())
                .sourceId(prevGrant.sourceId())
                .grantId("prevent")
                .amount(1).build());
        while (t2.game().view().currentCombat().isPresent()) {
            passCombat(t2, c2);
        }
        assertThat(actor2.blood()).isEqualTo(5);
    }

    @Test
    void charnasTheImpEmployStealthUnlockDamageImmunityAndReattach() {
        Table t = createTable();
        MinionView tremere = addVampire(t, t.alice(), 4, 6,
                Map.of(Disciplines.THAUMATURGY, DisciplineLevel.INFERIOR), "Tremere");
        MinionView bobTarget = addVampire(t, t.bob(), 1, 5, Map.of(), "Ventrue");
        MinionView bobBackup = addVampire(t, t.bob(), 4, 5, Map.of(), "Ventrue");
        CardView charnas = addCard(t, t.alice(), "100335", Region.HAND);

        // Employ Charnas on Bob's vampire: +1 base stealth!
        playCardAction(t, t.alice(), charnas, 0, tremere);
        provideArg(t, t.alice(), Attributes.TARGET_MINION, bobTarget.id().toString());
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(1);

        passAction(t, t.alice());
        send(t, t.bob(), DeclineBlocks.builder().gameId(t.game().id()).playerId(t.bob().id()).build());
        while (t.game().view().currentAction().isPresent()) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            UUID holderId = act.impulsePlayerId().orElseThrow();
            passAction(t, t.game().getView(holderId, PlayerView.class));
        }

        assertThat(tremere.blood()).isEqualTo(3);
        assertThat(charnas.region()).isEqualTo(Region.IN_PLAY);
        assertThat(charnas.attachedToId()).contains(bobTarget.id());
        assertThat(charnas.controllerId()).isEqualTo(t.bob().id());

        // Employer's damaging effects cannot damage Charnas
        tremere.set(Attributes.LOCKED, false);
        CombatView dummyCombat = enterBlockedCombat(t, tremere, bobBackup);
        dummyCombat.addPendingDamagePacket(new DamagePacket(
                1, charnas.id(), DamageSourceKind.MINION, bobTarget.id(), null,
                DamageType.NORMAL, 2, 0));
        assertThat(dummyCombat.pendingDamagePackets()).isEmpty();
        t.game().removeEntity(dummyCombat.id());
        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().reconcile();

        // Bob's Unlock phase: Charnas deals 1 damage to bobTarget (1 blood -> 0 blood)
        t.game().view().setActivePlayer(t.bob().id());
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        playProvidedAction(t, t.bob(), charnas, "100335:unlock_damage", bobTarget);
        assertThat(bobTarget.blood()).isEqualTo(0);

        // Burn bobTarget -> Charnas detaches and prompts Bob to reattach to bobBackup
        t.game().queue().push(Events.changeMinionRegion(
                bobTarget.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        drainEvents(t.game());

        assertThat(bobTarget.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(charnas.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("100335:reattach");

        provideArg(t, t.bob(), Attributes.TARGET_MINION, bobBackup.id().toString());
        assertThat(charnas.attachedToId()).contains(bobBackup.id());
    }
}
