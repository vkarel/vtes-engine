package net.vekn.vtes.views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.events.ChangeMinionRegionEvent;
import net.vekn.vtes.events.CheckGameStateEvent;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.events.ResumeActionAfterCombatEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

/**
 * Tests for Batch 6a: {@link CombatView#preventDamage}, VEKN damage mending and aggravated
 * resolution, Imbued incapacitation vs. standard ally/retainer/vampire destruction, and unified
 * asynchronous {@link ChangeMinionRegionEvent} scheduling at {@link CombatStep#END_OF_COMBAT}.
 */
class CombatDamageAndMendingTest {

    private record Fixture(
            Game game,
            PlayerView p1,
            UUID p1ExtId,
            PlayerView p2,
            UUID p2ExtId,
            MinionView actor,
            MinionView defender,
            CombatView combat,
            UUID allyId,
            UUID imbuedId,
            UUID vampireEquipmentId,
            UUID retainerId) {
    }

    private Fixture createFixture(int defenderBlood, List<CombatEffectDefinition> extraDefs) {
        Card vampDef = CardBuilder.create("vamp-card")
                .name("Test Vampire")
                .type("Vampire")
                .capacity(6)
                .strength(1)
                .build();
        Card allyDef = CardBuilder.create("ally-card")
                .name("Test Ally")
                .type("Ally")
                .life(2)
                .build();
        Card imbuedDef = CardBuilder.create("imbued-card")
                .name("Test Imbued")
                .type("Imbued")
                .capacity(4)
                .life(2)
                .build();
        Card equipDef = CardBuilder.create("equip-card")
                .name("Test Equipment")
                .type("Equipment")
                .build();
        Card retainerDef = CardBuilder.create("retainer-card")
                .name("Test Retainer")
                .type("Retainer")
                .life(2)
                .build();

        Cards cards = new CardsRepository(Map.of(
                vampDef.id(), vampDef,
                allyDef.id(), allyDef,
                imbuedDef.id(), imbuedDef,
                equipDef.id(), equipDef,
                retainerDef.id(), retainerDef));

        ActionDefinition rushDef = ActionDefinition.builder("rush-mending-test")
                .enterCombat()
                .build();

        List<CombatEffectDefinition> combatDefs = new ArrayList<>(StandardCards.create().combatEffectDefinitions());
        combatDefs.addAll(extraDefs);

        Environment env = Environment.builder()
                .cards(cards)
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
        UUID allyId = UUID.randomUUID();
        UUID imbuedId = UUID.randomUUID();
        UUID equipId = UUID.randomUUID();
        UUID retainerId = UUID.randomUUID();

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
                .id(allyId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.CARD_ID, allyDef.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.LIFE, 2)
                .build());
        game.registerEntity(Entity.builder()
                .id(imbuedId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.CARD_ID, imbuedDef.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.LIFE, 2)
                .build());
        game.registerEntity(Entity.builder()
                .id(equipId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.ATTACHED_TO, defenderId)
                .attribute(Attributes.CARD_ID, equipDef.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build());
        game.registerEntity(Entity.builder()
                .id(retainerId)
                .type(EntityType.PERMANENT)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.ATTACHED_TO, defenderId)
                .attribute(Attributes.CARD_ID, retainerDef.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.LIFE, 2)
                .build());
        game.reconcile();

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("rush-mending-test")
                .actionKind(ActionKind.ENTER_COMBAT)
                .actingMinionId(actorId)
                .actingPlayerId(p1.id())
                .build();
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        CombatView combat = CombatView.createFromAction(game, action, defenderId, false);
        return new Fixture(
                game, p1, p1Ext, p2, p2Ext,
                game.getView(actorId, MinionView.class),
                game.getView(defenderId, MinionView.class),
                combat,
                allyId, imbuedId, equipId, retainerId);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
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

    @ParameterizedTest(name = "blood={0}, N={1}, A={2} -> endBlood={3}, target={4}, cause={5}, bloodLost={6}")
    @CsvSource({
            "3, 2, 0, 1, NONE, NONE, 2",
            "1, 4, 0, 0, TORPOR, UNMENDED_DAMAGE, 1",
            "3, 0, 1, 3, TORPOR, AGGRAVATED_DAMAGE, 0",
            "3, 0, 3, 1, TORPOR, AGGRAVATED_DAMAGE, 2",
            "1, 0, 3, 0, ASH_HEAP, AGGRAVATED_DAMAGE, 1",
            "2, 2, 1, 0, TORPOR, AGGRAVATED_DAMAGE, 2",
            "1, 2, 1, 0, ASH_HEAP, AGGRAVATED_DAMAGE, 1"
    })
    void shouldMatchOfficialVeknReadyVampireMendingTruthTable(
            int startBlood,
            int normalDamage,
            int aggDamage,
            int expectedEndBlood,
            String expectedRegionName,
            String expectedCauseName,
            int expectedBloodLost) {
        Fixture f = createFixture(startBlood, List.of());

        if (normalDamage > 0) {
            f.combat().addPendingDamagePacket(DamagePacket.builder()
                    .packetId(f.combat().nextDamageSequence())
                    .targetMinionId(f.defender().id())
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(f.actor().id())
                    .damageType(DamageType.NORMAL)
                    .initialAmount(normalDamage)
                    .build());
        }
        if (aggDamage > 0) {
            f.combat().addPendingDamagePacket(DamagePacket.builder()
                    .packetId(f.combat().nextDamageSequence())
                    .targetMinionId(f.defender().id())
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(f.actor().id())
                    .damageType(DamageType.AGGRAVATED)
                    .initialAmount(aggDamage)
                    .build());
        }
        f.combat().set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        f.combat().setImpulsePlayer(f.p1().id());

        passBothPlayers(f);

        assertThat(f.defender().blood()).isEqualTo(expectedEndBlood);
        assertThat(f.defender().region()).isEqualTo(Region.READY);
        assertThat(f.combat().bloodLostToDamageThisRound(f.defender().id())).isEqualTo(expectedBloodLost);
        assertThat(f.combat().damageInflictedThisRound(f.defender().id())).isEqualTo(normalDamage + aggDamage);
        assertThat(f.combat().pendingDamagePackets()).isEmpty();

        if ("NONE".equals(expectedRegionName)) {
            assertThat(f.defender().leavingReadyRegion()).isFalse();
            assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        } else {
            Region expectedRegion = Region.valueOf(expectedRegionName);
            RegionChangeCause expectedCause = RegionChangeCause.valueOf(expectedCauseName);
            assertThat(f.defender().leavingReadyRegion()).isTrue();
            assertThat(f.combat().pendingRegionChange(f.defender().id()))
                    .contains(new net.vekn.vtes.effects.combat.PendingRegionChange(
                            f.defender().id(), expectedRegion, expectedCause));
            assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);
            assertThat(f.combat().pressContinues()).isFalse();
        }
    }

    @Test
    void shouldApplyMendingModifiersTreatAggravatedAsNormalDoubleCostAndForbidden() {
        CombatEffectDefinition healAsNormal = CombatEffectDefinition.builder("agg-as-normal")
                .duration(CombatEffectDuration.COMBAT)
                .treatAggravatedAsNormal(true)
                .build();
        Fixture fA = createFixture(3, List.of(healAsNormal));
        CombatEffectView.builder(fA.game())
                .combatId(fA.combat().id())
                .definitionId("agg-as-normal")
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(fA.defender().id())
                .index(fA.combat().nextEffectSequence())
                .build();
        fA.combat().reconcile();
        fA.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fA.combat().nextDamageSequence())
                .targetMinionId(fA.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(fA.actor().id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build());
        fA.combat().set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        fA.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        fA.combat().setImpulsePlayer(fA.p1().id());
        passBothPlayers(fA);

        assertThat(fA.defender().blood()).isEqualTo(1);
        assertThat(fA.defender().leavingReadyRegion()).isFalse();
        assertThat(fA.combat().bloodLostToDamageThisRound(fA.defender().id())).isEqualTo(2);

        CombatEffectDefinition costlyNoMend = CombatEffectDefinition.builder("double-cost-forbid")
                .duration(CombatEffectDuration.COMBAT)
                .mendingBloodCostPerPoint(2)
                .mendingForbidden(true)
                .build();
        Fixture fB = createFixture(4, List.of(costlyNoMend));
        CombatEffectView.builder(fB.game())
                .combatId(fB.combat().id())
                .definitionId("double-cost-forbid")
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(fB.defender().id())
                .index(fB.combat().nextEffectSequence())
                .build();
        fB.combat().reconcile();
        fB.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fB.combat().nextDamageSequence())
                .targetMinionId(fB.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(fB.actor().id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        fB.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        fB.combat().setImpulsePlayer(fB.p1().id());
        passBothPlayers(fB);

        // Forbidden mending leaves all 4 blood on vampire and marks TORPOR:UNMENDED_DAMAGE
        assertThat(fB.defender().blood()).isEqualTo(4);
        assertThat(fB.defender().goingToTorpor()).isTrue();
    }

    @Test
    void shouldHandlePreventDamageFiltersPacketChoiceAndAutoClose() {
        CombatEffectDefinition skinOfSteel = CombatEffectDefinition.builder("skin-of-steel")
                .duration(CombatEffectDuration.ROUND)
                .preventionSpec(DamagePreventionSpec.builder("skin-prevent")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .build())
                .build();
        CombatEffectDefinition bodyArmor = CombatEffectDefinition.builder("body-armor")
                .duration(CombatEffectDuration.ROUND)
                .preventionSpec(DamagePreventionSpec.builder("armor-prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                        .build())
                .build();

        Fixture f = createFixture(3, List.of(skinOfSteel, bodyArmor));
        CombatEffectView skinEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId("skin-of-steel")
                .duration(CombatEffectDuration.ROUND)
                .subjectId(f.defender().id())
                .usesRemaining(1)
                .index(f.combat().nextEffectSequence())
                .build();
        CombatEffectView armorEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId("body-armor")
                .duration(CombatEffectDuration.ROUND)
                .subjectId(f.defender().id())
                .usesRemaining(1)
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        DamagePacket aggFromMinion = DamagePacket.builder()
                .packetId(f.combat().nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(f.actor().id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build();
        DamagePacket retainerNormal = DamagePacket.builder()
                .packetId(f.combat().nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(f.retainerId())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        f.combat().addPendingDamagePacket(aggFromMinion);
        f.combat().addPendingDamagePacket(retainerNormal);
        f.combat().set(Attributes.RETURN_COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        f.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        f.combat().setImpulsePlayer(f.p2().id());

        // bodyArmor cannot prevent AGGRAVATED; skinOfSteel cannot prevent RETAINER; amount > spec.amount rejected
        assertThatThrownBy(() -> f.combat().preventDamage(
                f.p2().id(), armorEffect.id(), "armor-prevent", aggFromMinion.packetId(), 1))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not match packet");
        assertThatThrownBy(() -> f.combat().preventDamage(
                f.p2().id(), skinEffect.id(), "skin-prevent", retainerNormal.packetId(), 1))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not match packet");
        assertThatThrownBy(() -> f.combat().preventDamage(
                f.p2().id(), skinEffect.id(), "skin-prevent", aggFromMinion.packetId(), 3))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("exceeds grant capacity");

        // Defender targets the aggravated minion packet with Skin of Steel (preventing 2), leaving retainer 1N
        f.combat().preventDamage(f.p2().id(), skinEffect.id(), "skin-prevent", aggFromMinion.packetId(), 2);
        assertThat(f.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(f.combat().impulsePlayerId()).contains(f.p1().id());

        // Acting passes, defender prevents final 1N retainer packet with bodyArmor -> auto-closes DAMAGE_RESOLUTION!
        f.game().input().receive(f.p1ExtId(), PassCombatImpulse.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).build());
        drainEvents(f.game());
        f.combat().preventDamage(f.p2().id(), armorEffect.id(), "armor-prevent", retainerNormal.packetId(), 1);

        assertThat(f.combat().pendingDamagePackets()).isEmpty();
        assertThat(f.defender().blood()).isEqualTo(3);
        assertThat(f.defender().leavingReadyRegion()).isFalse();
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }

    @Test
    void shouldResolveAllyImbuedRetainerDamageAndExecuteUnifiedAsyncChangeMinionRegionFifo() {
        // Part 1: Burned vampire (1 blood + 3 agg -> ASH_HEAP) and Imbued 0 life -> INCAPACITATED
        Fixture fBurn = createFixture(1, List.of());
        fBurn.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fBurn.combat().nextDamageSequence())
                .targetMinionId(fBurn.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(fBurn.actor().id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(3)
                .build());
        fBurn.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fBurn.combat().nextDamageSequence())
                .targetMinionId(fBurn.imbuedId())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(fBurn.actor().id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        fBurn.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fBurn.combat().nextDamageSequence())
                .targetMinionId(fBurn.allyId())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(fBurn.actor().id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        fBurn.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fBurn.combat().nextDamageSequence())
                .targetMinionId(fBurn.retainerId())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(fBurn.actor().id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());

        fBurn.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        fBurn.combat().setImpulsePlayer(fBurn.p1().id());
        passBothPlayers(fBurn);

        // Prior to END_OF_COMBAT close: vampire stays READY (ASH_HEAP pending), Imbued marked INCAPACITATED,
        // Ally marked ASH_HEAP, and Retainer was burned to ASH_HEAP cleanly via BurnPermanentEvent
        assertThat(fBurn.defender().region()).isEqualTo(Region.READY);
        assertThat(fBurn.defender().beingBurned()).isTrue();
        MinionView imbued = fBurn.game().getView(fBurn.imbuedId(), MinionView.class);
        MinionView ally = fBurn.game().getView(fBurn.allyId(), MinionView.class);
        assertThat(imbued.region()).isEqualTo(Region.READY);
        assertThat(imbued.beingIncapacitated()).isTrue();
        assertThat(ally.region()).isEqualTo(Region.READY);
        assertThat(ally.beingBurned()).isTrue();
        assertThat(fBurn.game().getView(fBurn.retainerId()).region()).isEqualTo(Region.ASH_HEAP);

        // Pass END_OF_ROUND -> END_OF_COMBAT, then stop BEFORE draining to inspect FIFO queue ordering!
        passBothPlayers(fBurn);
        assertThat(fBurn.combat().step()).isEqualTo(CombatStep.END_OF_COMBAT);

        fBurn.game().input().receive(fBurn.p1ExtId(), PassCombatImpulse.builder()
                .gameId(fBurn.game().id()).playerId(fBurn.p1().id()).build());
        drainEvents(fBurn.game());
        fBurn.game().input().receive(fBurn.p2ExtId(), PassCombatImpulse.builder()
                .gameId(fBurn.game().id()).playerId(fBurn.p2().id()).build());
        // Process only the PassCombatImpulseEvent so finishCombat() enqueues its FIFO tail
        assertThat(fBurn.game().handleEvent()).isTrue();

        List<GameEvent> queued = fBurn.game().queue().stream().toList();
        assertThat(queued).hasSize(5);
        assertThat(queued.get(0)).isEqualTo(new ChangeMinionRegionEvent(
                fBurn.defender().id(), Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
        assertThat(queued.get(1)).isEqualTo(new ChangeMinionRegionEvent(
                fBurn.imbuedId(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
        assertThat(queued.get(2)).isEqualTo(new ChangeMinionRegionEvent(
                fBurn.allyId(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
        assertThat(queued.get(3)).isInstanceOf(CheckGameStateEvent.class);
        assertThat(queued.get(4)).isInstanceOf(ResumeActionAfterCombatEvent.class);

        drainEvents(fBurn.game());

        // After async queue finishes: vampire + attached equipment in ASH_HEAP, Imbued in INCAPACITATED & locked, ally in ASH_HEAP
        assertThat(fBurn.defender().region()).isEqualTo(Region.ASH_HEAP);
        assertThat(fBurn.defender().blood()).isZero();
        assertThat(fBurn.defender().isLocked()).isFalse();
        assertThat(fBurn.game().getView(fBurn.vampireEquipmentId()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(imbued.region()).isEqualTo(Region.INCAPACITATED);
        assertThat(imbued.isLocked()).isTrue();
        assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(fBurn.game().view().currentCombat()).isEmpty();

        // Part 2: Torpor vampire (3 blood + 1 agg) moves to TORPOR locked while keeping attached equipment IN_PLAY
        Fixture fTorpor = createFixture(3, List.of());
        fTorpor.combat().addPendingDamagePacket(DamagePacket.builder()
                .packetId(fTorpor.combat().nextDamageSequence())
                .targetMinionId(fTorpor.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(fTorpor.actor().id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        fTorpor.combat().setStep(CombatStep.DAMAGE_RESOLUTION);
        fTorpor.combat().setImpulsePlayer(fTorpor.p1().id());
        passBothPlayers(fTorpor);
        passBothPlayers(fTorpor);
        passBothPlayers(fTorpor);

        assertThat(fTorpor.defender().region()).isEqualTo(Region.TORPOR);
        assertThat(fTorpor.defender().isLocked()).isTrue();
        assertThat(fTorpor.defender().blood()).isEqualTo(3);
        View torporEquip = fTorpor.game().getView(fTorpor.vampireEquipmentId());
        assertThat(torporEquip.region()).isEqualTo(Region.IN_PLAY);
        assertThat(torporEquip.attachedToId()).isEqualTo(Optional.of(fTorpor.defender().id()));
    }
}
