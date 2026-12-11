package net.vekn.vtes.messages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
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
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.PreventDamageEvent;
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
 * Tests for {@link PreventDamage}, {@link PreventDamageEvent}, {@link GameMessageHandler#handlePreventDamage},
 * and interactive damage-prevention flows during {@link CombatStep#DAMAGE_RESOLUTION}.
 */
class CombatPreventDamageMessagesTest {

    private record Fixture(
            Game game,
            PlayerView p1,
            UUID p1ExtId,
            PlayerView p2,
            UUID p2ExtId,
            MinionView actor,
            MinionView defender,
            CombatView combat,
            UUID crowsEntityId,
            CombatEffectView skinEffect,
            CombatEffectView armorEffect) {
    }

    private Fixture createFixture(int defenderBlood) {
        CombatEffectDefinition skinOfSteel = CombatEffectDefinition.builder("skin-of-steel:msg")
                .duration(CombatEffectDuration.ROUND)
                .preventionSpec(DamagePreventionSpec.builder("skin-prevent")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .build())
                .build();
        CombatEffectDefinition generalArmor = CombatEffectDefinition.builder("armor:msg")
                .duration(CombatEffectDuration.ROUND)
                .preventionSpec(DamagePreventionSpec.builder("armor-prevent")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                        .build())
                .build();

        Card vampDef = CardBuilder.create("vamp-prev-test")
                .name("Test Vampire")
                .type("Vampire")
                .capacity(6)
                .build();
        Cards cards = new CardsRepository(Map.of(vampDef.id(), vampDef));
        ActionDefinition rushDef = ActionDefinition.builder("rush-prev-test").enterCombat().build();

        List<CombatEffectDefinition> defs = new ArrayList<>(StandardCards.create().combatEffectDefinitions());
        defs.addAll(List.of(skinOfSteel, generalArmor));

        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(List.of(rushDef)))
                .combatEffectDefinitions(new CombatEffectDefinitionsRepository(defs))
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
        UUID crowsId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(actorId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, vampDef.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        game.registerEntity(Entity.builder()
                .id(defenderId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.CARD_ID, vampDef.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, defenderBlood)
                .build());
        game.registerEntity(Entity.builder()
                .id(crowsId)
                .type(EntityType.PERMANENT)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.ATTACHED_TO, actorId)
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build());
        game.reconcile();

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("rush-prev-test")
                .actionKind(ActionKind.ENTER_COMBAT)
                .actingMinionId(actorId)
                .actingPlayerId(p1.id())
                .build();
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        CombatView combat = CombatView.createFromAction(game, action, defenderId, false);
        CombatEffectView skinEffect = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId("skin-of-steel:msg")
                .duration(CombatEffectDuration.ROUND)
                .subjectId(defenderId)
                .usesRemaining(1)
                .index(combat.nextEffectSequence())
                .build();
        CombatEffectView armorEffect = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId("armor:msg")
                .duration(CombatEffectDuration.ROUND)
                .subjectId(defenderId)
                .usesRemaining(1)
                .index(combat.nextEffectSequence())
                .build();
        combat.reconcile();

        return new Fixture(
                game, p1, p1Ext, p2, p2Ext,
                game.getView(actorId, MinionView.class),
                game.getView(defenderId, MinionView.class),
                combat,
                crowsId, skinEffect, armorEffect);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private void passImpulse(Fixture f, PlayerView player, UUID extId) {
        f.game().input().receive(extId, PassCombatImpulse.builder()
                .gameId(f.game().id()).playerId(player.id()).build());
        drainEvents(f.game());
    }

    @Test
    void shouldBuildValidateSerializeAndRejectInvalidHandlerStateForPreventDamage() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID sourceId = UUID.randomUUID();

        PreventDamage msg = PreventDamage.builder()
                .gameId(gameId)
                .playerId(playerId)
                .sourceId(sourceId)
                .grantId("  skin-prevent  ")
                .packetId(0)
                .amount(2)
                .build();
        assertThat(msg.gameId()).isEqualTo(gameId);
        assertThat(msg.playerId()).isEqualTo(playerId);
        assertThat(msg.sourceId()).isEqualTo(sourceId);
        assertThat(msg.grantId()).isEqualTo("skin-prevent");
        assertThat(msg.packetId()).isZero();
        assertThat(msg.amount()).isEqualTo(2);

        assertThatThrownBy(() -> PreventDamage.builder().gameId(gameId).playerId(playerId)
                .grantId("g").packetId(0).amount(1).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("SourceId is null");
        assertThatThrownBy(() -> PreventDamage.builder().gameId(gameId).playerId(playerId)
                .sourceId(sourceId).grantId("   ").packetId(0).amount(1).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("GrantId must not be blank");
        assertThatThrownBy(() -> PreventDamage.builder().gameId(gameId).playerId(playerId)
                .sourceId(sourceId).grantId("g").packetId(-1).amount(1).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("PacketId must be non-negative");
        assertThatThrownBy(() -> PreventDamage.builder().gameId(gameId).playerId(playerId)
                .sourceId(sourceId).grantId("g").packetId(0).amount(0).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Prevention amount must be positive");
        assertThatThrownBy(() -> new PreventDamageEvent(playerId, sourceId, " ", 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("GrantId must not be blank");
        assertThatThrownBy(() -> new PreventDamageEvent(playerId, sourceId, "g", -1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("PacketId must be non-negative");
        assertThatThrownBy(() -> new PreventDamageEvent(playerId, sourceId, "g", 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Prevention amount must be positive");

        JsonSubTypes subTypes = GameMessage.class.getAnnotation(JsonSubTypes.class);
        assertThat(subTypes).isNotNull();
        List<String> typeNames = Arrays.stream(subTypes.value()).map(JsonSubTypes.Type::name).toList();
        assertThat(typeNames).contains("PREVENT_DAMAGE");

        ObjectMapper mapper = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build()
                .objectMapper();
        assertThat(mapper.writeValueAsString(msg)).contains("PREVENT_DAMAGE");

        Fixture f = createFixture(3);
        GameMessageHandler handler = new GameMessageHandler(f.game());

        assertThatThrownBy(() -> handler.handlePreventDamage(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.skinEffect().id()).grantId("skin-prevent").packetId(0).amount(1).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside DAMAGE_RESOLUTION");

        f.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        f.combat().setImpulsePlayer(f.p1().id());
        assertThatThrownBy(() -> f.game().input().receive(f.p2ExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.p2().id())
                .sourceId(f.skinEffect().id()).grantId("skin-prevent").packetId(0).amount(1).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold combat impulse");

        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.skinEffect().id()).grantId("skin-prevent").packetId(0).amount(1).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");
        f.game().view().setWindow(GameWindow.COMBAT_DAMAGE_RESOLUTION);

        f.game().view().clearCurrentCombat();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .sourceId(f.skinEffect().id()).grantId("skin-prevent").packetId(0).amount(1).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active combat");
    }

    @Test
    void shouldDriveInteractiveDamagePreventionViaMessagesAndSurviveInReadyRegion() {
        Fixture f = createFixture(2);

        DamagePacket normalMinion = DamagePacket.builder()
                .packetId(f.combat().nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(f.actor().id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        DamagePacket aggMinion = DamagePacket.builder()
                .packetId(f.combat().nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(f.actor().id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build();
        DamagePacket crowsRetainer = DamagePacket.builder()
                .packetId(f.combat().nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(f.crowsEntityId())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        f.combat().addPendingDamagePacket(normalMinion);
        f.combat().addPendingDamagePacket(aggMinion);
        f.combat().addPendingDamagePacket(crowsRetainer);
        f.combat().set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        f.combat().setImpulsePlayer(f.p1().id());

        // Acting passes impulse to Defender
        passImpulse(f, f.p1(), f.p1ExtId());

        // Skin of Steel (MINION only) cannot target Murder of Crows RETAINER packet
        assertThatThrownBy(() -> {
            f.game().input().receive(f.p2ExtId(), PreventDamage.builder()
                    .gameId(f.game().id()).playerId(f.p2().id())
                    .sourceId(f.skinEffect().id()).grantId("skin-prevent")
                    .packetId(crowsRetainer.packetId()).amount(1).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not match packet");

        // Defender prevents 2 AGGRAVATED minion damage with Skin of Steel -> avoids torpor!
        f.game().input().receive(f.p2ExtId(), PreventDamage.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .sourceId(f.skinEffect().id())
                .grantId("skin-prevent")
                .packetId(aggMinion.packetId())
                .amount(2)
                .build());
        drainEvents(f.game());

        assertThat(f.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());
        assertThat(f.combat().hasUnpreventedDamage()).isTrue();

        // Both pass: defender mends remaining 2 NORMAL (1 minion + 1 retainer) using their 2 blood and stays READY!
        passImpulse(f, f.p1(), f.p1ExtId());
        passImpulse(f, f.p2(), f.p2ExtId());

        assertThat(f.defender().blood()).isZero();
        assertThat(f.defender().leavingReadyRegion()).isFalse();
        assertThat(f.combat().bloodLostToDamageThisRound(f.defender().id())).isEqualTo(2);
        assertThat(f.combat().damageInflictedThisRound(f.defender().id())).isEqualTo(2);
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Next damage packet prevented completely via message auto-closes DAMAGE_RESOLUTION
        DamagePacket finalHit = DamagePacket.builder()
                .packetId(f.combat().nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(f.crowsEntityId())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        f.combat().addPendingDamagePacket(finalHit);
        f.combat().set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        f.combat().setImpulsePlayer(f.p2().id());

        f.game().input().receive(f.p2ExtId(), PreventDamage.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .sourceId(f.armorEffect().id())
                .grantId("armor-prevent")
                .packetId(finalHit.packetId())
                .amount(1)
                .build());
        drainEvents(f.game());

        assertThat(f.combat().pendingDamagePackets()).isEmpty();
        assertThat(f.defender().leavingReadyRegion()).isFalse();
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }
}
