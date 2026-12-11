package net.vekn.vtes.views;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinitionsRepository;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;

/**
 * Unit and serialization roundtrip tests verifying Batch 2a combat definitions and views.
 */
class CombatViewTest {

    private static Environment testEnvironment(CombatEffectDefinitionsRepository effectRepo) {
        var cards = new CardsRepository(Map.of(
                "vamp-1", CardBuilder.create("vamp-1")
                        .name("Test Brujah")
                        .type("Vampire")
                        .capacity(5)
                        .build(),
                "vamp-2", CardBuilder.create("vamp-2")
                        .name("Hesha Test")
                        .type("Vampire")
                        .capacity(6)
                        .strength(2)
                        .build(),
                "imbued-1", CardBuilder.create("imbued-1")
                        .name("Imbued Ally")
                        .type("Imbued")
                        .capacity(4)
                        .build()));
        return Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .combatEffectDefinitions(effectRepo)
                .build();
    }

    private static Game createTwoPlayerCombatGame(Environment env, UUID p1Id, UUID p2Id, UUID m1Id, UUID m2Id) {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = Entity.builder()
                .id(gameId)
                .type(EntityType.GAME)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTIVE_PLAYER, p1Id)
                .build();
        Entity p1 = Entity.builder()
                .id(p1Id)
                .type(EntityType.PLAYER)
                .attribute(Attributes.OWNER, p1Id)
                .attribute(Attributes.CONTROLLER, p1Id)
                .attribute(Attributes.PLAYER_EXTERNAL_ID, "p1")
                .attribute(Attributes.PREY, p2Id)
                .attribute(Attributes.PREDATOR, p2Id)
                .attribute(Attributes.POOL, 30)
                .build();
        Entity p2 = Entity.builder()
                .id(p2Id)
                .type(EntityType.PLAYER)
                .attribute(Attributes.OWNER, p2Id)
                .attribute(Attributes.CONTROLLER, p2Id)
                .attribute(Attributes.PLAYER_EXTERNAL_ID, "p2")
                .attribute(Attributes.PREY, p1Id)
                .attribute(Attributes.PREDATOR, p1Id)
                .attribute(Attributes.POOL, 30)
                .build();
        Entity m1 = Entity.builder()
                .id(m1Id)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1Id)
                .attribute(Attributes.CONTROLLER, p1Id)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.CARD_ID, "vamp-2")
                .attribute(Attributes.BLOOD, 5)
                .build();
        Entity m2 = Entity.builder()
                .id(m2Id)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2Id)
                .attribute(Attributes.CONTROLLER, p2Id)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.CARD_ID, "vamp-1")
                .attribute(Attributes.BLOOD, 3)
                .build();
        return new Game.Builder()
                .environment(env)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(m1)
                .entity(m2)
                .build();
    }

    @Test
    void combatEffectDefinitionRepositoryAndMendingDefaultsWork() {
        CombatEffectDefinition tornSignpost = CombatEffectDefinition.builder("102008")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_STRIKES)
                .delta(Attributes.STRENGTH, 2, "+2 strength from Torn Signpost")
                .build();
        CombatEffectDefinition weirdMending = CombatEffectDefinition.builder("agg-mend")
                .treatAggravatedAsNormal(true)
                .mendingBloodCostPerPoint(2)
                .mendingForbidden(true)
                .initialUses(1)
                .build();

        CombatEffectDefinitionsRepository repo = new CombatEffectDefinitionsRepository(
                List.of(tornSignpost, weirdMending));
        assertEquals(tornSignpost, repo.byId("102008"));
        assertTrue(repo.findById("agg-mend").isPresent());
        assertTrue(repo.findById("missing").isEmpty());
        assertThrows(NoSuchElementException.class, () -> repo.byId("missing"));
        assertTrue(CombatEffectDefinitionsRepository.empty().findById("102008").isEmpty());

        assertFalse(tornSignpost.treatAggravatedAsNormal());
        assertEquals(1, tornSignpost.mendingBloodCostPerPoint());
        assertFalse(tornSignpost.isMendingForbidden());
        assertTrue(weirdMending.treatAggravatedAsNormal());
        assertEquals(2, weirdMending.mendingBloodCostPerPoint());
        assertTrue(weirdMending.isMendingForbidden());
    }

    @Test
    void combatViewEnforcesMandatoryInvariantsTracksDamageRegionsAndRoundtripsJson() {
        CombatEffectDefinition tornSignpost = CombatEffectDefinition.builder("102008")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_STRIKES)
                .delta(Attributes.STRENGTH, 2, "+2 strength")
                .build();
        CombatEffectDefinition spiritsTouchCarryover = CombatEffectDefinition.builder("101850:sup")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("carryover")
                        .direction(CombatRangeDirection.EITHER)
                        .build())
                .build();
        Environment env = testEnvironment(new CombatEffectDefinitionsRepository(
                List.of(tornSignpost, spiritsTouchCarryover)));

        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID m1Id = UUID.randomUUID();
        UUID m2Id = UUID.randomUUID();
        Game game = createTwoPlayerCombatGame(env, p1Id, p2Id, m1Id, m2Id);

        assertThrows(EngineInvalidArgumentException.class,
                () -> CombatView.builder(game).actingMinionId(m1Id).build());

        CombatView combat = CombatView.builder(game)
                .actingMinionId(m1Id)
                .defendingMinionId(m2Id)
                .build();
        game.view().setCurrentCombat(combat.id());
        assertEquals(Optional.of(combat), game.view().currentCombat());

        combat.setStep(CombatStep.DETERMINE_RANGE);
        assertEquals(GameWindow.COMBAT_DETERMINE_RANGE, game.view().currentWindow());
        combat.setRange(CombatRange.LONG);

        CombatEffectView buff = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId("102008")
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(m1Id)
                .index(combat.nextEffectSequence())
                .build();
        CombatEffectView carryover = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId("101850:sup")
                .duration(CombatEffectDuration.UNTIL_USED)
                .subjectId(m2Id)
                .usesRemaining(1)
                .index(combat.nextEffectSequence())
                .build();
        combat.reconcile();

        assertEquals(2, combat.attachedEffects().size());
        assertEquals(buff, combat.attachedEffects().get(0));
        assertEquals(carryover, combat.attachedEffects().get(1));

        // m1 has Card.STRENGTH=2 plus Torn Signpost +2 = 4; m2 defaults to 1 (unmodified by buff scoped to m1)
        assertEquals(4, combat.effectiveStrength(m1Id));
        assertEquals(1, combat.effectiveStrength(m2Id));

        // Carryover UNTIL_USED self-deletes when exhausted; unlimited COMBAT stays
        assertFalse(buff.consumeUse());
        assertTrue(carryover.consumeUse());
        combat.reconcile();
        assertEquals(List.of(buff), combat.attachedEffects());

        // Damage packets & pending region transitions (torpor -> ash heap override, plus Imbued incapacitated)
        DamagePacket packet = DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(m2Id)
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(m1Id)
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build();
        combat.addPendingDamagePacket(packet);
        assertTrue(combat.hasUnpreventedDamage());
        combat.updateDamagePacket(packet.withAdditionalPrevention(1));
        assertEquals(1, combat.pendingDamagePackets().get(0).remaining());

        combat.setDeclaredStrike(m1Id, DeclaredStrike.handStrike());
        combat.recordBloodLostToDamage(m2Id, 2);
        combat.markCombatUsedAction(m1Id + ":magnum:maneuver");
        combat.markWeaponUsedThisRound(m1Id);
        assertEquals(2, combat.bloodLostToDamageThisRound(m2Id));
        assertTrue(combat.hasCombatUsedAction(m1Id + ":magnum:maneuver"));
        assertTrue(combat.hasUsedWeaponThisRound(m1Id));

        combat.recordPendingRegionChange(new PendingRegionChange(m2Id, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertTrue(combat.isGoingToTorpor(m2Id));
        assertTrue(combat.isLeavingReadyRegion(m2Id));
        assertFalse(combat.isBeingBurned(m2Id));
        assertFalse(combat.isBeingIncapacitated(m2Id));

        UUID imbuedId = UUID.randomUUID();
        combat.recordPendingRegionChange(
                new PendingRegionChange(imbuedId, Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
        assertTrue(combat.isBeingIncapacitated(imbuedId));
        assertTrue(combat.isLeavingReadyRegion(imbuedId));

        combat.recordPendingRegionChange(new PendingRegionChange(m2Id, Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
        assertFalse(combat.isGoingToTorpor(m2Id));
        assertTrue(combat.isBeingBurned(m2Id));

        // Mid-combat JSON roundtrip preserves full CombatView & CombatEffectView state
        String json = game.toJson();
        Game reloaded = new Game.Builder().environment(env).fromJson(json).build();
        reloaded.reconcile();

        CombatView reloadedCombat = reloaded.view().currentCombat().orElseThrow();
        assertEquals(CombatStep.DETERMINE_RANGE, reloadedCombat.step());
        assertEquals(CombatRange.LONG, reloadedCombat.range());
        assertEquals(1, reloadedCombat.attachedEffects().size());
        assertEquals("102008", reloadedCombat.attachedEffects().get(0).definition().id());
        assertEquals(4, reloadedCombat.effectiveStrength(m1Id));
        assertEquals(Optional.of(DeclaredStrike.handStrike()), reloadedCombat.actingDeclaredStrike());
        assertEquals(1, reloadedCombat.pendingDamagePackets().get(0).remaining());
        assertTrue(reloadedCombat.isBeingBurned(m2Id));
        assertTrue(reloadedCombat.isBeingIncapacitated(imbuedId));

        // Missing definition ID translates to EngineNoSuchElementException on reconcile
        Entity badEffect = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.COMBAT_EFFECT)
                .attribute(Attributes.OWNER, reloaded.id())
                .attribute(Attributes.CONTROLLER, reloaded.id())
                .attribute(Attributes.ATTACHED_TO, reloadedCombat.id())
                .attribute(Attributes.COMBAT_EFFECT_DEFINITION_ID, "unknown-def")
                .attribute(Attributes.COMBAT_DURATION, CombatEffectDuration.ROUND.name())
                .build();
        reloaded.registerEntity(badEffect);
        assertThrows(EngineNoSuchElementException.class, reloaded::reconcile);
        reloaded.removeEntity(badEffect.id());

        // Clear round trackers resets round counters/weapons while preserving COMBAT_USED_ACTIONS
        reloadedCombat.clearRoundTrackers();
        assertEquals(0, reloadedCombat.bloodLostToDamageThisRound(m2Id));
        assertFalse(reloadedCombat.hasUsedWeaponThisRound(m1Id));
        assertTrue(reloadedCombat.hasCombatUsedAction(m1Id + ":magnum:maneuver"));

        // Ousting defending player moves active combat cleanly to END_OF_COMBAT
        reloaded.view().oustPlayer(reloaded.view().player(p2Id));
        CombatView afterOust = reloaded.view().currentCombat().orElseThrow();
        assertEquals(CombatStep.END_OF_COMBAT, afterOust.step());
        assertTrue(afterOust.impulsePlayerId().isEmpty());
        assertFalse(afterOust.pressContinues());
        reloaded.view().clearCurrentCombat();
        assertTrue(reloaded.view().currentCombat().isEmpty());
        assertNotNull(reloaded.combatEffectDefinitions());
    }
}
