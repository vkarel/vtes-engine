package net.vekn.vtes.messages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinitionsRepository;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.DeclareManeuverEvent;
import net.vekn.vtes.events.DeclarePressEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Tests for {@link DeclareManeuver}, {@link DeclarePress}, their corresponding events,
 * {@link GameMessageHandler} validation, and end-to-end multi-round interactive combat flow.
 */
class CombatManeuverAndPressMessagesTest {

    private record Fixture(
            Game game,
            PlayerView p1,
            UUID p1ExtId,
            PlayerView p2,
            UUID p2ExtId,
            MinionView actor,
            MinionView defender,
            CombatView combat,
            UUID magnumEntityId,
            CombatEffectView spiritsEffect,
            CombatEffectView bumsRushEffect,
            CombatEffectView mandatoryContinueEffect) {
    }

    private Fixture createFixture() {
        CombatEffectDefinition spiritsCarryover = CombatEffectDefinition.builder("spirits:carryover")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
        CombatEffectDefinition bumsRushPress = CombatEffectDefinition.builder("bums:press")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .pressGrant(PressGrant.builder("rush-press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
        CombatEffectDefinition mandatoryContinue = CombatEffectDefinition.builder("mand:continue")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("mand-press")
                        .mandatory()
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .build();
        WeaponDefinition magnumDef = WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                "magnum-shot",
                                StrikeKind.WEAPON_STRIKE,
                                2,
                                DamageType.NORMAL,
                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                false))
                .maneuverGrant(ManeuverGrant.builder("magnum-maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .build();
        Card magnumCard = CardBuilder.create("magnum-test")
                .name(".44 Magnum Test")
                .type("Equipment")
                .weapon(magnumDef)
                .build();

        ActionDefinition rushDef = ActionDefinition.builder("rush-msg-test")
                .enterCombat()
                .build();

        List<CombatEffectDefinition> combatDefs = new ArrayList<>(StandardCards.create().combatEffectDefinitions());
        combatDefs.addAll(List.of(spiritsCarryover, bumsRushPress, mandatoryContinue));

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of(magnumCard.id(), magnumCard)))
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(List.of(rushDef)))
                .combatEffectDefinitions(new CombatEffectDefinitionsRepository(combatDefs))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Ext = UUID.randomUUID();
        UUID p2Ext = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity p1E = EntityUtils.player("P1", gameId, p1Ext);
        Entity p2E = EntityUtils.player("P2", gameId, p2Ext);
        p1E.set(Attributes.PREY, p2E.id().toString());
        p1E.set(Attributes.PREDATOR, p2E.id().toString());
        p2E.set(Attributes.PREY, p1E.id().toString());
        p2E.set(Attributes.PREDATOR, p1E.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(p1E)
                .entity(p2E)
                .build();
        game.reconcile();
        game.view().setActivePlayer(p1E.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        PlayerView p1 = game.getView(p1E.id(), PlayerView.class);
        PlayerView p2 = game.getView(p2E.id(), PlayerView.class);

        UUID actorId = UUID.randomUUID();
        UUID defenderId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(actorId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        game.registerEntity(Entity.builder()
                .id(defenderId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        UUID magnumEntityId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(magnumEntityId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.ATTACHED_TO, defenderId)
                .attribute(Attributes.CARD_ID, magnumCard.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build());
        game.reconcile();

        MinionView actor = game.getView(actorId, MinionView.class);
        MinionView defender = game.getView(defenderId, MinionView.class);

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("rush-msg-test")
                .actionKind(ActionKind.ENTER_COMBAT)
                .actingMinionId(actorId)
                .actingPlayerId(p1.id())
                .build();
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        CombatView combat = CombatView.createFromAction(game, action, defenderId, false);
        CombatEffectView spiritsEffect = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(spiritsCarryover.id())
                .duration(CombatEffectDuration.UNTIL_USED)
                .usesRemaining(1)
                .subjectId(defenderId)
                .index(combat.nextEffectSequence())
                .build();
        CombatEffectView bumsRushEffect = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(bumsRushPress.id())
                .duration(CombatEffectDuration.UNTIL_USED)
                .usesRemaining(1)
                .subjectId(actorId)
                .index(combat.nextEffectSequence())
                .build();
        CombatEffectView mandatoryContinueEffect = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(mandatoryContinue.id())
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(defenderId)
                .index(combat.nextEffectSequence())
                .build();
        combat.reconcile();

        return new Fixture(
                game, p1, p1Ext, p2, p2Ext,
                actor, defender, combat,
                magnumEntityId, spiritsEffect, bumsRushEffect, mandatoryContinueEffect);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private void passImpulse(Fixture f, PlayerView player, UUID extId) {
        f.game().input().receive(extId, PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(player.id())
                .build());
        drainEvents(f.game());
    }

    private void passBothPlayers(Fixture f) {
        for (int i = 0; i < 2; i++) {
            UUID holder = f.combat().impulsePlayerId().orElseThrow();
            UUID extId = holder.equals(f.p1().id()) ? f.p1ExtId() : f.p2ExtId();
            f.game().input().receive(extId, PassCombatImpulse.builder()
                    .gameId(f.game().id())
                    .playerId(holder)
                    .build());
            drainEvents(f.game());
        }
    }

    @Test
    void shouldBuildValidateSerializeManeuverAndPressMessagesAndEvents() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID sourceId = UUID.randomUUID();

        DeclareManeuver maneuver = DeclareManeuver.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(sourceId)
                .grantId("  magnum-maneuver ")
                .targetRange(CombatRange.LONG)
                .build();
        assertThat(maneuver.gameId()).isEqualTo(gameId);
        assertThat(maneuver.playerId()).isEqualTo(playerId);
        assertThat(maneuver.sourceId()).isEqualTo(sourceId);
        assertThat(maneuver.grantId()).isEqualTo("magnum-maneuver");
        assertThat(maneuver.targetRange()).isEqualTo(CombatRange.LONG);

        DeclarePress press = DeclarePress.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(sourceId)
                .grantId(" rush-press ")
                .direction(PressDirection.CONTINUE)
                .build();
        assertThat(press.gameId()).isEqualTo(gameId);
        assertThat(press.playerId()).isEqualTo(playerId);
        assertThat(press.sourceId()).isEqualTo(sourceId);
        assertThat(press.grantId()).isEqualTo("rush-press");
        assertThat(press.direction()).isEqualTo(PressDirection.CONTINUE);

        assertThatThrownBy(() -> DeclareManeuver.builder().gameId(gameId).playerId(playerId).grantId("m")
                .targetRange(CombatRange.LONG).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("SourceId is null");
        assertThatThrownBy(() -> DeclareManeuver.builder().gameId(gameId).playerId(playerId).sourceId(sourceId)
                .grantId("   ").targetRange(CombatRange.LONG).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("GrantId must not be blank");
        assertThatThrownBy(() -> new DeclareManeuverEvent(playerId, sourceId, " ", CombatRange.LONG))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("GrantId must not be blank");

        assertThatThrownBy(() -> DeclarePress.builder().gameId(gameId).playerId(playerId).sourceId(sourceId)
                .grantId("p").direction(PressDirection.EITHER).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("PressDirection must be CONTINUE or END");
        assertThatThrownBy(() -> new DeclarePressEvent(playerId, sourceId, "p", PressDirection.EITHER))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("PressDirection must be CONTINUE or END");
        assertThatThrownBy(() -> new DeclarePressEvent(playerId, sourceId, "  ", PressDirection.END))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("GrantId must not be blank");

        JsonSubTypes subTypes = GameMessage.class.getAnnotation(JsonSubTypes.class);
        assertThat(subTypes).isNotNull();
        List<String> typeNames = Arrays.stream(subTypes.value()).map(JsonSubTypes.Type::name).toList();
        assertThat(typeNames).contains("DECLARE_MANEUVER", "DECLARE_PRESS");

        ObjectMapper mapper = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build()
                .objectMapper();
        assertThat(mapper.writeValueAsString(maneuver)).contains("DECLARE_MANEUVER");
        assertThat(mapper.writeValueAsString(press)).contains("DECLARE_PRESS");
    }

    @Test
    void shouldRejectInvalidHandlerPreconditionsForDeclareManeuverAndDeclarePress() {
        Fixture f = createFixture();
        GameMessageHandler handler = new GameMessageHandler(f.game());

        assertThatThrownBy(() -> handler.handleDeclareManeuver(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handleDeclarePress(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        // Wrong step (currently BEFORE_RANGE)
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.magnumEntityId()).grantId("magnum-maneuver").targetRange(CombatRange.LONG).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside DETERMINE_RANGE");
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclarePress.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.bumsRushEffect().id()).grantId("rush-press").direction(PressDirection.CONTINUE).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside PRESS");

        // DETERMINE_RANGE: wrong impulse player, CANCEL_WINDOW open, no-op target range
        f.combat().setStep(CombatStep.DETERMINE_RANGE);
        f.combat().setImpulsePlayer(f.p1().id());
        assertThatThrownBy(() -> f.game().input().receive(f.p2ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.p2().id())
                .sourceId(f.magnumEntityId()).grantId("magnum-maneuver").targetRange(CombatRange.LONG).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold combat impulse");

        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.bumsRushEffect().id()).grantId("any").targetRange(CombatRange.LONG).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");
        f.game().view().setWindow(GameWindow.COMBAT_DETERMINE_RANGE);

        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.magnumEntityId()).grantId("magnum-maneuver").targetRange(CombatRange.CLOSE).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("differ from current range");

        // Consecutive maneuver ping-pong check at handler level
        f.combat().set(Attributes.LAST_MANEUVER_MINION, f.actor().id());
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.magnumEntityId()).grantId("magnum-maneuver").targetRange(CombatRange.LONG).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("two maneuvers in a row");

        // PRESS: wrong impulse, no-op END while not continuing, consecutive press check
        f.combat().setStep(CombatStep.PRESS);
        f.combat().setImpulsePlayer(f.p1().id());
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclarePress.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.bumsRushEffect().id()).grantId("rush-press").direction(PressDirection.END).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not alter current press state");

        f.combat().set(Attributes.LAST_PRESS_MINION, f.actor().id());
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclarePress.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.bumsRushEffect().id()).grantId("rush-press").direction(PressDirection.CONTINUE).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("two presses in a row");

        // Missing combat fails fast with EngineNoSuchElementException
        f.game().view().clearCurrentCombat();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.magnumEntityId()).grantId("magnum-maneuver").targetRange(CombatRange.LONG).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active combat");
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), DeclarePress.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.bumsRushEffect().id()).grantId("rush-press").direction(PressDirection.CONTINUE).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active combat");
    }

    @Test
    void shouldDriveMultiRoundInteractiveManeuverAndPressCombatViaMessages() {
        Fixture f = createFixture();

        // Round 1: BEFORE_RANGE -> DETERMINE_RANGE
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.DETERMINE_RANGE);

        // Acting passes, defender activates Magnum ONCE_PER_COMBAT maneuver to LONG (keeping Spirit's Touch carryover)
        passImpulse(f, f.p1(), f.p1ExtId());
        f.game().input().receive(f.p2ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .sourceId(f.magnumEntityId())
                .grantId("magnum-maneuver")
                .targetRange(CombatRange.LONG)
                .build());
        drainEvents(f.game());

        assertThat(f.combat().range()).isEqualTo(CombatRange.LONG);
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());
        assertThat(f.combat().attachedEffects()).contains(f.spiritsEffect());

        // Both pass DETERMINE_RANGE -> BEFORE_STRIKES
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        assertThat(f.combat().range()).isEqualTo(CombatRange.LONG);

        // Advance directly to PRESS for Round 1 after strikes
        f.combat().setStep(CombatStep.PRESS);
        f.combat().setImpulsePlayer(f.p1().id());

        // Acting uses Bum's Rush UNTIL_USED press carryover to CONTINUE (self-deletes!)
        f.game().input().receive(f.p1ExtId(), DeclarePress.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .sourceId(f.bumsRushEffect().id())
                .grantId("rush-press")
                .direction(PressDirection.CONTINUE)
                .build());
        drainEvents(f.game());

        assertThat(f.combat().pressContinues()).isTrue();
        assertThat(f.combat().attachedEffects()).doesNotContain(f.bumsRushEffect());
        assertThat(f.game().views().anyMatch(v -> v.id().equals(f.bumsRushEffect().id()))).isFalse();
        assertThat(f.combat().impulsePlayerId()).contains(f.p2().id());

        // After p1 pressed, p2 passing immediately ends PRESS -> END_OF_ROUND -> both pass -> Round 2 BEFORE_RANGE (range reset to CLOSE)
        passImpulse(f, f.p2(), f.p2ExtId());
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);
        passBothPlayers(f);
        assertThat(f.combat().round()).isEqualTo(2);
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(f.combat().range()).isEqualTo(CombatRange.CLOSE);

        // Round 2 DETERMINE_RANGE: acting passes, Magnum is exhausted, defender uses Spirit's Touch carryover
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        passImpulse(f, f.p1(), f.p1ExtId());

        f.game().input().receive(f.p2ExtId(), DeclareManeuver.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .sourceId(f.spiritsEffect().id())
                .grantId("maneuver")
                .targetRange(CombatRange.LONG)
                .build());
        drainEvents(f.game());

        assertThat(f.combat().range()).isEqualTo(CombatRange.LONG);
        assertThat(f.combat().attachedEffects()).doesNotContain(f.spiritsEffect());
        assertThat(f.game().views().anyMatch(v -> v.id().equals(f.spiritsEffect().id()))).isFalse();

        // Advance to Round 2 PRESS where defender has mandatory CONTINUE press
        f.combat().setStep(CombatStep.PRESS);
        f.combat().setImpulsePlayer(f.p1().id());
        passImpulse(f, f.p1(), f.p1ExtId());

        assertThatThrownBy(() -> passImpulse(f, f.p2(), f.p2ExtId()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("unfulfilled mandatory press");

        f.game().input().receive(f.p2ExtId(), DeclarePress.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .sourceId(f.mandatoryContinueEffect().id())
                .grantId("mand-press")
                .direction(PressDirection.CONTINUE)
                .build());
        drainEvents(f.game());
        assertThat(f.combat().pressContinues()).isTrue();
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());

        // Clear PRESS_CONTINUES for clean termination; p1 passing after p2's press immediately ends PRESS -> END_OF_ROUND
        f.combat().setPressContinues(false);
        passImpulse(f, f.p1(), f.p1ExtId());
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_COMBAT);
        passBothPlayers(f);
        assertThat(f.game().view().currentCombat()).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }
}
