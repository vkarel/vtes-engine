package net.vekn.vtes.views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinitionsRepository;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantObligation;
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
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameMessageHandler;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

/**
 * Tests for {@link PassCombatImpulse}, {@link GameMessageHandler#handlePassCombatImpulse},
 * and {@link CombatView} core round loop, impulse passing, maneuvers, presses, and additional-strike looping.
 */
class CombatRoundLoopTest {

    private record Fixture(
            Game game,
            PlayerView p1,
            UUID p1ExtId,
            PlayerView p2,
            UUID p2ExtId,
            MinionView actor,
            MinionView defender,
            ActionView parentAction,
            CombatView combat) {
    }

    private Fixture createFixture(
            Cards cards,
            List<CombatEffectDefinition> extraCombatDefs) {
        ActionDefinition enterCombat = ActionDefinition.builder("rush")
                .enterCombat()
                .build();

        CombatEffectDefinitionsRepository combatRepo = new CombatEffectDefinitionsRepository(
                concatDefs(StandardCards.create().combatEffectDefinitions(), extraCombatDefs));

        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(List.of(enterCombat)))
                .combatEffectDefinitions(combatRepo)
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
        p1.reconcile();
        p2.reconcile();

        MinionView actor = game.getView(actorId, MinionView.class);
        MinionView defender = game.getView(defenderId, MinionView.class);

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("rush")
                .actionKind(ActionKind.ENTER_COMBAT)
                .actingMinionId(actorId)
                .actingPlayerId(p1.id())
                .build();
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        CombatView combat = CombatView.createFromAction(game, action, defenderId, false);
        return new Fixture(game, p1, p1Ext, p2, p2Ext, actor, defender, action, combat);
    }

    private Fixture createSimpleFixture() {
        return createFixture(StandardCards.create(), List.of());
    }

    private static List<CombatEffectDefinition> concatDefs(
            List<CombatEffectDefinition> base,
            List<CombatEffectDefinition> extras) {
        List<CombatEffectDefinition> combined = new ArrayList<>(base);
        combined.addAll(extras);
        return combined;
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private UUID externalIdForImpulse(Fixture f) {
        UUID impulse = f.combat().impulsePlayerId().orElseThrow();
        return impulse.equals(f.p1().id()) ? f.p1ExtId() : f.p2ExtId();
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
    void shouldBuildValidateSerializeAndRejectInvalidPassCombatImpulse() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        PassCombatImpulse pass = PassCombatImpulse.builder()
                .gameId(gameId)
                .playerId(playerId)
                .build();
        assertThat(pass.gameId()).isEqualTo(gameId);
        assertThat(pass.playerId()).isEqualTo(playerId);

        assertThatThrownBy(() -> PassCombatImpulse.builder().playerId(playerId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("GameId is null");
        assertThatThrownBy(() -> PassCombatImpulse.builder().gameId(gameId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");

        JsonSubTypes subTypes = GameMessage.class.getAnnotation(JsonSubTypes.class);
        assertThat(subTypes).isNotNull();
        List<String> typeNames = Arrays.stream(subTypes.value()).map(JsonSubTypes.Type::name).toList();
        assertThat(typeNames).contains("PASS_COMBAT_IMPULSE");

        ObjectMapper mapper = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build()
                .objectMapper();
        assertThat(mapper.writeValueAsString(pass)).contains("PASS_COMBAT_IMPULSE");

        Fixture f = createSimpleFixture();
        GameMessageHandler handler = new GameMessageHandler(f.game());

        assertThatThrownBy(() -> handler.handlePassCombatImpulse(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        // Wrong impulse player
        assertThatThrownBy(() -> f.game().input().receive(f.p2ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold combat impulse");

        // Blocked by open CANCEL_WINDOW
        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");
        f.game().view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);

        // Non-interactive step CHOOSE_STRIKES
        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().isInteractiveImpulseStep(CombatStep.CHOOSE_STRIKES)).isFalse();
        assertThat(f.combat().isInteractiveImpulseStep(CombatStep.RESOLVE_STRIKES)).isFalse();
        assertThat(f.combat().isInteractiveImpulseStep(null)).isFalse();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Cannot pass combat impulse in step CHOOSE_STRIKES");

        // Missing active combat throws EngineNoSuchElementException
        f.game().view().clearCurrentCombat();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active combat");
    }

    @Test
    void shouldAdvanceFullCombatRoundViaMessagesAndFinalizeActionAtEndOfCombat() {
        Fixture f = createSimpleFixture();
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(f.combat().round()).isEqualTo(1);
        assertThat(f.combat().range()).isEqualTo(CombatRange.CLOSE);
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());

        // Single pass flips impulse to p2 and keeps BEFORE_RANGE
        f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build());
        drainEvents(f.game());
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(f.combat().consecutivePasses()).isEqualTo(1);
        assertThat(f.combat().impulsePlayerId()).contains(f.p2().id());

        // Second pass advances to DETERMINE_RANGE with p1 impulse
        f.game().input().receive(f.p2ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .build());
        drainEvents(f.game());
        assertThat(f.combat().step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_DETERMINE_RANGE);
        assertThat(f.combat().consecutivePasses()).isZero();
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_BEFORE_STRIKES);

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_CHOOSE_STRIKES);

        // Simulate entering GAIN_ADDITIONAL_STRIKE directly after strike resolution
        f.combat().setImpulsePlayer(f.p1().id());
        f.combat().setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.PRESS);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_PRESS);

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_END_OF_ROUND);

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_END_OF_COMBAT);

        passBothPlayers(f);
        assertThat(f.game().view().currentCombat()).isEmpty();
        assertThat(f.game().view().currentAction()).isEmpty();
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }

    @Test
    void shouldHandleGainAdditionalStrikeLoopsForActingDefendingAndBoth() {
        Fixture f = createSimpleFixture();

        // Acting-only additional strikes: defender gets StrikeKind.NONE, acting holds impulse
        f.combat().setImpulsePlayer(f.p1().id());
        f.combat().setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().addAdditionalStrikes(f.actor().id(), 1);
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().strikePass()).isEqualTo(1);
        assertThat(f.combat().additionalStrikes(f.actor().id())).isZero();
        assertThat(f.combat().actingDeclaredStrike()).isEmpty();
        assertThat(f.combat().defendingDeclaredStrike()).contains(DeclaredStrike.none());
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());

        // Defending-only additional strikes: acting gets StrikeKind.NONE, defender holds impulse
        f.combat().setImpulsePlayer(f.p1().id());
        f.combat().setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().addAdditionalStrikes(f.defender().id(), 2);
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().strikePass()).isEqualTo(2);
        assertThat(f.combat().additionalStrikes(f.defender().id())).isEqualTo(1);
        assertThat(f.combat().actingDeclaredStrike()).contains(DeclaredStrike.none());
        assertThat(f.combat().defendingDeclaredStrike()).isEmpty();
        assertThat(f.combat().impulsePlayerId()).contains(f.p2().id());

        // Both have additional strikes: neither pre-filled, acting holds impulse
        f.combat().setImpulsePlayer(f.p1().id());
        f.combat().setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().addAdditionalStrikes(f.actor().id(), 1);
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().strikePass()).isEqualTo(3);
        assertThat(f.combat().additionalStrikes(f.actor().id())).isZero();
        assertThat(f.combat().additionalStrikes(f.defender().id())).isZero();
        assertThat(f.combat().actingDeclaredStrike()).isEmpty();
        assertThat(f.combat().defendingDeclaredStrike()).isEmpty();
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());
    }

    @Test
    void shouldEnforceManeuverPingPongUsageTrackingCarryoverRemovalAndMandatoryBlocking() {
        CombatEffectDefinition spiritsCarryover = CombatEffectDefinition.builder("spirits:carryover")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
        CombatEffectDefinition mandatoryLong = CombatEffectDefinition.builder("mandatory:long")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("mand-long")
                        .mandatory()
                        .direction(CombatRangeDirection.LONG)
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
        Card magnumCardDef = CardBuilder.create("magnum-test")
                .name("Magnum Test")
                .type("Equipment")
                .weapon(magnumDef)
                .build();

        Cards customCards = new CardsRepository(Map.of(magnumCardDef.id(), magnumCardDef));
        Fixture f = createFixture(customCards, List.of(spiritsCarryover, mandatoryLong));

        // Equip magnum on p2 defender
        Entity magnumEntity = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, f.p2().id())
                .attribute(Attributes.CONTROLLER, f.p2().id())
                .attribute(Attributes.ATTACHED_TO, f.defender().id())
                .attribute(Attributes.CARD_ID, magnumCardDef.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build();
        f.game().registerEntity(magnumEntity);
        f.defender().reconcile();

        // Attach mandatory long maneuver to p1 actor, and UNTIL_USED carryover to p2 defender
        CombatEffectView mandEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId(mandatoryLong.id())
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        CombatEffectView spiritsEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId(spiritsCarryover.id())
                .duration(CombatEffectDuration.UNTIL_USED)
                .usesRemaining(1)
                .subjectId(f.defender().id())
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        f.combat().setStep(CombatStep.DETERMINE_RANGE);
        f.combat().setImpulsePlayer(f.p1().id());

        // Mandatory maneuver to LONG at CLOSE range blocks p1 from passing
        assertThat(f.combat().hasUnfulfilledMandatoryManeuver(f.actor().id())).isTrue();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("unfulfilled mandatory maneuver");

        // p1 declares mandatory maneuver to LONG -> range=LONG, lastManeuverMinion=actor, impulse=p2
        f.combat().declareManeuver(f.p1().id(), mandEffect.id(), "mand-long", CombatRange.LONG);
        assertThat(f.combat().range()).isEqualTo(CombatRange.LONG);
        assertThat(f.combat().lastManeuverMinionId()).contains(f.actor().id());
        assertThat(f.combat().impulsePlayerId()).contains(f.p2().id());

        // p2 uses Magnum maneuver to set CLOSE (ping-pong allows opposing minion; keeps Spirit's Touch carryover!)
        f.combat().declareManeuver(f.p2().id(), magnumEntity.id(), "magnum-maneuver", CombatRange.CLOSE);
        assertThat(f.combat().range()).isEqualTo(CombatRange.CLOSE);
        assertThat(f.combat().lastManeuverMinionId()).contains(f.defender().id());
        assertThat(f.combat().hasCombatUsedAction(f.defender().id() + ":" + magnumEntity.id() + ":magnum-maneuver"))
                .isTrue();

        // Range is CLOSE again, so p1's ONCE_PER_ROUND mandatory maneuver was already spent this round -> p1 can pass
        assertThat(f.combat().hasUnfulfilledMandatoryManeuver(f.actor().id())).isFalse();

        // p2 cannot maneuver twice in a row with Spirit's Touch carryover before p1 maneuvers
        f.combat().setImpulsePlayer(f.p2().id());
        assertThatThrownBy(() -> f.combat().declareManeuver(
                f.p2().id(), spiritsEffect.id(), "maneuver", CombatRange.LONG))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("two maneuvers in a row");

        // Simulate opponent maneuvering or next round, and first verify direction mismatch on Magnum if unused
        f.combat().getEntity().set(Attributes.LAST_MANEUVER_MINION, f.actor().id().toString());
        f.combat().markDirty();
        assertThatThrownBy(() -> f.combat().declareManeuver(
                f.p2().id(), magnumEntity.id(), "magnum-maneuver", CombatRange.CLOSE))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("differ from current range");

        // Test p2 consuming Spirit's Touch carryover directly once not blocked by consecutive rule
        f.combat().declareManeuver(f.p2().id(), spiritsEffect.id(), "maneuver", CombatRange.LONG);
        assertThat(f.combat().range()).isEqualTo(CombatRange.LONG);
        // Self-deleted because duration == UNTIL_USED and usesRemaining hit 0
        assertThat(f.combat().attachedEffects()).containsExactly(mandEffect);
        assertThat(f.game().views().anyMatch(v -> v.id().equals(spiritsEffect.id()))).isFalse();

        // Magnum ONCE_PER_COMBAT is now exhausted for Round 2 as well
        f.combat().getEntity().set(Attributes.LAST_MANEUVER_MINION, f.actor().id().toString());
        f.combat().markDirty();
        f.combat().setImpulsePlayer(f.p2().id());
        assertThatThrownBy(() -> f.combat().declareManeuver(
                f.p2().id(), magnumEntity.id(), "magnum-maneuver", CombatRange.CLOSE))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("usage exhausted");

        // Once p2 maneuvered (LAST_MANEUVER_MINION = defender), p1 passing immediately ends DETERMINE_RANGE
        f.combat().getEntity().set(Attributes.LAST_MANEUVER_MINION, f.defender().id().toString());
        f.combat().markDirty();
        f.combat().setImpulsePlayer(f.p1().id());
        f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build());
        drainEvents(f.game());
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_STRIKES);
    }

    @Test
    void shouldHandleMandatoryPressesRoundHooksRound2ResetAndPendingRegionChangeAbort() {
        List<String> roundHooks = new ArrayList<>();

        CombatEffectDefinition roundBuff = CombatEffectDefinition.builder("round-buff")
                .duration(CombatEffectDuration.ROUND)
                .onRoundEnd((g, c, e) -> roundHooks.add("round_end:" + c.round()))
                .build();
        CombatEffectDefinition combatPressCarryover = CombatEffectDefinition.builder("combat-press")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .pressGrant(PressGrant.builder("opt-press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
        CombatEffectDefinition mandatoryContinue = CombatEffectDefinition.builder("mand-continue")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("mand-press")
                        .obligation(CombatGrantObligation.MANDATORY)
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .build();

        Fixture f = createFixture(
                StandardCards.create(),
                List.of(roundBuff, combatPressCarryover, mandatoryContinue));

        CombatEffectView roundEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId(roundBuff.id())
                .duration(CombatEffectDuration.ROUND)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        CombatEffectView mandEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId(mandatoryContinue.id())
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        CombatEffectView optEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId(combatPressCarryover.id())
                .duration(CombatEffectDuration.UNTIL_USED)
                .usesRemaining(1)
                .subjectId(f.defender().id())
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        f.combat().markCombatUsedAction("persisted-combat-token");
        f.combat().markRoundUsedAction("round-only-token");
        f.combat().setRange(CombatRange.LONG);
        f.combat().setStep(CombatStep.PRESS);
        f.combat().setImpulsePlayer(f.p1().id());

        // Mandatory press CONTINUE blocks p1 while pressContinues is false
        assertThat(f.combat().hasUnfulfilledMandatoryPress(f.actor().id())).isTrue();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("unfulfilled mandatory press");

        // Rejects PressDirection.EITHER ambiguity
        assertThatThrownBy(() -> f.combat().declarePress(
                f.p1().id(), mandEffect.id(), "mand-press", PressDirection.EITHER))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("CONTINUE or END");

        // p1 uses mandatory press CONTINUE -> pressContinues=true, impulse=p2
        f.combat().declarePress(f.p1().id(), mandEffect.id(), "mand-press", PressDirection.CONTINUE);
        assertThat(f.combat().pressContinues()).isTrue();
        assertThat(f.combat().lastPressMinionId()).contains(f.actor().id());
        assertThat(f.combat().impulsePlayerId()).contains(f.p2().id());

        // p2 passes, then p1 passes -> enters END_OF_ROUND & fires onRoundEnd
        f.game().input().receive(f.p2ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id()).playerId(f.p2().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).build());
        drainEvents(f.game());

        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(roundHooks).containsExactly("round_end:1");

        // Both pass END_OF_ROUND -> Round 2 starts: range=CLOSE, ROUND effect removed, COMBAT & UNTIL_USED kept
        passBothPlayers(f);
        assertThat(f.combat().round()).isEqualTo(2);
        assertThat(f.combat().step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(f.combat().range()).isEqualTo(CombatRange.CLOSE);
        assertThat(f.combat().pressContinues()).isFalse();
        assertThat(f.combat().lastPressMinionId()).isEmpty();
        assertThat(f.combat().hasRoundUsedAction("round-only-token")).isFalse();
        assertThat(f.combat().hasCombatUsedAction("persisted-combat-token")).isTrue();
        assertThat(f.combat().attachedEffects()).containsExactly(mandEffect, optEffect);
        assertThat(f.game().views().anyMatch(v -> v.id().equals(roundEffect.id()))).isFalse();

        // In Round 2, p1 mandatory CONTINUE applies again; p2 cancels with END press via optEffect
        f.combat().setStep(CombatStep.PRESS);
        f.combat().setImpulsePlayer(f.p1().id());
        f.combat().declarePress(f.p1().id(), mandEffect.id(), "mand-press", PressDirection.CONTINUE);
        assertThat(f.combat().pressContinues()).isTrue();

        f.combat().declarePress(f.p2().id(), optEffect.id(), "opt-press", PressDirection.END);
        assertThat(f.combat().pressContinues()).isFalse();
        assertThat(f.combat().attachedEffects()).containsExactly(mandEffect);

        // Even if pressContinues is later true, a pending region change prevents continuing to Round 3
        f.combat().setPressContinues(true);
        f.combat().recordPendingRegionChange(
                new PendingRegionChange(f.defender().id(), Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
        // After p2 pressed, p1 passing immediately ends PRESS -> END_OF_ROUND
        f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .build());
        drainEvents(f.game());
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(f.combat().round()).isEqualTo(2);
        assertThat(externalIdForImpulse(f)).isEqualTo(f.p1ExtId());
    }
}
