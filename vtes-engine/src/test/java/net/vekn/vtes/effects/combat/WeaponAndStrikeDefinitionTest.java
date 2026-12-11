package net.vekn.vtes.effects.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Unit tests verifying Batch 2b weapon/strike definitions, strike restrictions, Card builder hooks,
 * and {@link MinionView} / {@link View#isInPlay()} combat helpers.
 */
class WeaponAndStrikeDefinitionTest {

    @Test
    void handStrikeFixedDamageAndMeleeBonusResolveDynamically() {
        Card vampStrong = CardBuilder.create("v-strong")
                .name("Strong Vampire")
                .type("Vampire")
                .capacity(6)
                .strength(2)
                .build();
        Card magnum = CardBuilder.create("100001")
                .name(".44 Magnum")
                .type("Equipment")
                .poolCost(2)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        "100001:strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        2,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(ManeuverGrant.builder("magnum-maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .build()))
                .build();
        Card sword = CardBuilder.create("sword-1")
                .name("Bastard Sword Test")
                .type("Equipment")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus("sword:strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .build();

        assertTrue(magnum.weaponDefinition().isPresent());
        assertEquals(WeaponDefinition.WeaponType.RANGED, magnum.weaponDefinition().get().weaponType());
        assertEquals(1, magnum.weaponDefinition().get().maneuverGrants().size());
        assertTrue(magnum.weaponDefinition().get().oncePerRound());
        assertEquals(0, magnum.weaponDefinition().get().additionalStrikes());

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of(
                        vampStrong.id(), vampStrong,
                        magnum.id(), magnum,
                        sword.id(), sword)))
                .views(Views.instance())
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID m1Id = UUID.randomUUID();
        UUID m2Id = UUID.randomUUID();
        UUID swordId = UUID.randomUUID();

        Game game = new Game.Builder()
                .environment(env)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .attribute(Attributes.ACTIVE_PLAYER, p1Id)
                        .build())
                .entity(Entity.builder()
                        .id(p1Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p1")
                        .attribute(Attributes.PREY, p2Id)
                        .attribute(Attributes.PREDATOR, p2Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(p2Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p2")
                        .attribute(Attributes.PREY, p1Id)
                        .attribute(Attributes.PREDATOR, p1Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(m1Id)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.CARD_ID, "v-strong")
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(m2Id)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(swordId)
                        .type(EntityType.CARD)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.REGION, Region.IN_PLAY)
                        .attribute(Attributes.ATTACHED_TO, m1Id)
                        .attribute(Attributes.CARD_ID, "sword-1")
                        .attribute(Attributes.AMOUNT, 2)
                        .build())
                .build();

        CombatView combat = CombatView.builder(game)
                .actingMinionId(m1Id)
                .defendingMinionId(m2Id)
                .build();
        game.view().setCurrentCombat(combat.id());

        MinionView m1 = game.getView(m1Id, MinionView.class);
        MinionView m2 = game.getView(m2Id, MinionView.class);
        CardView swordView = game.getView(swordId, CardView.class);

        assertEquals(2, m1.strength());
        assertEquals(1, m2.strength());

        // Hand strike deals m1 strength (2) when not dodged
        StrikeDefinition.handStrike().resolve(
                game, combat, m1, null, DeclaredStrike.handStrike(), DeclaredStrike.handStrike());
        assertEquals(1, combat.pendingDamagePackets().size());
        assertEquals(2, combat.pendingDamagePackets().get(0).initialAmount());
        combat.clearPendingDamagePackets();

        // Hand strike deals 0 when opposing strike is DODGE
        StrikeDefinition.handStrike().resolve(
                game, combat, m1, null, DeclaredStrike.handStrike(), DeclaredStrike.dodge());
        assertTrue(combat.pendingDamagePackets().isEmpty());

        // Melee bonus adds strength + 1 = 3 dynamically with sourceCardId preserved
        sword.weaponDefinition().orElseThrow().strike().resolve(
                game, combat, m1, swordView, DeclaredStrike.handStrike(), DeclaredStrike.handStrike());
        assertEquals(1, combat.pendingDamagePackets().size());
        assertEquals(3, combat.pendingDamagePackets().get(0).initialAmount());
        assertEquals(Optional.of("sword-1"), combat.pendingDamagePackets().get(0).optionalSourceCardId());
        combat.clearPendingDamagePackets();

        // Custom dynamic weapon resolver reading weapon view state + minion strength
        StrikeDefinition counterWeapon = StrikeDefinition.builder("custom-weapon", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .firstStrike(true)
                .resolver((g, c, striker, weapon, decl, opp) -> {
                    int counters = weapon.optionalInteger(Attributes.AMOUNT, 0);
                    c.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(c.nextDamageSequence())
                            .targetMinionId(c.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .damageType(DamageType.AGGRAVATED)
                            .initialAmount(c.effectiveStrength(striker.id()) + counters)
                            .build());
                })
                .build();
        assertTrue(counterWeapon.firstStrike());
        assertTrue(counterWeapon.usableAt(CombatRange.LONG));
        counterWeapon.resolve(game, combat, m1, swordView, DeclaredStrike.handStrike(), DeclaredStrike.handStrike());
        DamagePacket agg = combat.pendingDamagePackets().get(0);
        assertEquals(DamageType.AGGRAVATED, agg.damageType());
        assertEquals(4, agg.initialAmount());

        assertThrows(IllegalArgumentException.class,
                () -> WeaponDefinition.builder(StrikeDefinition.handStrike()).additionalStrikes(-1));
    }

    @Test
    void combatEffectStrikeRestrictionAndMinionRegionHelpersWork() {
        CombatEffectDefinition immortalGrapple = CombatEffectDefinition.builder("100959")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_STRIKES)
                .forbidsStrike((game, combat, effectView, striker, candidate) ->
                        combat.range() == CombatRange.CLOSE && candidate.kind() != StrikeKind.HAND_STRIKE
                                ? Optional.of("Only hand strikes allowed at close range")
                                : Optional.empty())
                .build();

        Card grappleCard = CardBuilder.create("100959")
                .name("Immortal Grapple")
                .type("Combat")
                .combatEffect(CombatEffectDefinition.builder()
                        .duration(CombatEffectDuration.ROUND)
                        .forbidsStrike((g, c, e, s, cand) ->
                                cand.kind() == StrikeKind.HAND_STRIKE ? Optional.empty() : Optional.of("Hand only")))
                .build();
        assertEquals(1, grappleCard.definedCombatEffectDefinitions().size());
        assertEquals("100959", grappleCard.definedCombatEffectDefinitions().get(0).id());

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of("100959", grappleCard)))
                .views(Views.instance())
                .combatEffectDefinitions(new CombatEffectDefinitionsRepository(List.of(immortalGrapple)))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID m1Id = UUID.randomUUID();
        UUID imbuedId = UUID.randomUUID();

        Game game = new Game.Builder()
                .environment(env)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .attribute(Attributes.ACTIVE_PLAYER, p1Id)
                        .build())
                .entity(Entity.builder()
                        .id(p1Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p1")
                        .attribute(Attributes.PREY, p2Id)
                        .attribute(Attributes.PREDATOR, p2Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(p2Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p2")
                        .attribute(Attributes.PREY, p1Id)
                        .attribute(Attributes.PREDATOR, p1Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(m1Id)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(imbuedId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.LIFE, 3)
                        .build())
                .build();

        CombatView combat = CombatView.builder(game)
                .actingMinionId(m1Id)
                .defendingMinionId(imbuedId)
                .build();
        game.view().setCurrentCombat(combat.id());

        CombatEffectView effectView = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId("100959")
                .duration(CombatEffectDuration.ROUND)
                .build();
        combat.reconcile();

        MinionView imbued = game.getView(imbuedId, MinionView.class);
        assertEquals(1, effectView.definition().strikeRestrictions().size());
        assertTrue(effectView.definition().strikeRestrictions().get(0)
                .forbid(game, combat, effectView, imbued, StrikeCandidate.builder(StrikeKind.HAND_STRIKE).build())
                .isEmpty());
        assertTrue(effectView.definition().strikeRestrictions().get(0)
                .forbid(game, combat, effectView, imbued, StrikeCandidate.builder(StrikeKind.DODGE).build())
                .isPresent());
        assertTrue(effectView.definition().strikeRestrictions().get(0)
                .forbid(game, combat, effectView, imbued, StrikeCandidate.builder(StrikeKind.COMBAT_ENDS).build())
                .isPresent());

        combat.recordPendingRegionChange(
                new PendingRegionChange(m1Id, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        combat.recordPendingRegionChange(
                new PendingRegionChange(imbuedId, Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));

        MinionView m1 = game.getView(m1Id, MinionView.class);
        assertTrue(m1.goingToTorpor());
        assertTrue(m1.leavingReadyRegion());
        assertFalse(m1.beingBurned());
        assertTrue(imbued.beingIncapacitated());
        assertTrue(imbued.leavingReadyRegion());

        imbued.moveTo(Region.INCAPACITATED);
        assertTrue(imbued.isInPlay());
    }

    @Test
    void allyAndImbuedMinionCombatantsResolveHandAndWeaponStrikes() {
        Card allyDef = CardBuilder.create("ally-card-test")
                .name("Test Ally")
                .type("Ally")
                .strength(2)
                .build();
        Card imbuedDef = CardBuilder.create("imbued-card-test")
                .name("Test Imbued")
                .type("Imbued")
                .strength(1)
                .build();
        Card magnumDef = CardBuilder.create("magnum-card-test")
                .name(".44 Magnum Test")
                .type("Equipment")
                .weapon(WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                "magnum-card-test:strike",
                                StrikeKind.WEAPON_STRIKE,
                                2,
                                DamageType.NORMAL,
                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                false)))
                .build();

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of(
                        allyDef.id(), allyDef,
                        imbuedDef.id(), imbuedDef,
                        magnumDef.id(), magnumDef)))
                .views(Views.instance())
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID allyId = UUID.randomUUID();
        UUID imbuedId = UUID.randomUUID();
        UUID weaponId = UUID.randomUUID();

        Game game = new Game.Builder()
                .environment(env)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .build())
                .entity(Entity.builder()
                        .id(p1Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p1")
                        .build())
                .entity(Entity.builder()
                        .id(p2Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p2")
                        .build())
                .entity(Entity.builder()
                        .id(allyId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.CARD_ID, allyDef.id())
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.LIFE, 3)
                        .build())
                .entity(Entity.builder()
                        .id(imbuedId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.CARD_ID, imbuedDef.id())
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.LIFE, 2)
                        .build())
                .entity(Entity.builder()
                        .id(weaponId)
                        .type(EntityType.CARD)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.ATTACHED_TO, allyId)
                        .attribute(Attributes.CARD_ID, magnumDef.id())
                        .attribute(Attributes.REGION, Region.IN_PLAY)
                        .build())
                .build();
        game.reconcile();

        CombatView combat = CombatView.builder(game)
                .actingMinionId(allyId)
                .defendingMinionId(imbuedId)
                .step(CombatStep.CHOOSE_STRIKES)
                .build();
        game.view().setCurrentCombat(combat.id());

        assertTrue(combat.actingMinion() instanceof MinionView);
        assertTrue(combat.defendingMinion() instanceof MinionView);

        MinionView ally = game.getView(allyId, MinionView.class);
        MinionView imbued = game.getView(imbuedId, MinionView.class);
        assertEquals(2, ally.strength());
        assertEquals(1, imbued.strength());

        combat.chooseStrike(p1Id, StrikeKind.WEAPON_STRIKE, weaponId, null, null, false, false);
        combat.chooseStrike(p2Id, StrikeKind.HAND_STRIKE, null, null, null, false, false);
        assertEquals(CombatStep.DAMAGE_RESOLUTION, combat.step());

        combat.passImpulse(p1Id);
        combat.passImpulse(p2Id);

        assertEquals(2, ally.optionalInteger(Attributes.LIFE, 0));
        assertEquals(0, imbued.optionalInteger(Attributes.LIFE, 0));
        assertTrue(combat.isBeingIncapacitated(imbuedId));
        assertTrue(imbued.beingIncapacitated());
        assertTrue(imbued.leavingReadyRegion());
        assertEquals(
                Optional.of(new PendingRegionChange(imbuedId, Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE)),
                combat.pendingRegionChange(imbuedId));
    }
}
