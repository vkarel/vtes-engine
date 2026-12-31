package net.vekn.vtes.effects.combat;

import net.vekn.vtes.enums.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying Batch 1c combat model records, codecs, builders, and predicates.
 */
class CombatModelRecordsTest {

    @Test
    void damagePacketValidationPreventionAndCodecRoundtrip() {
        UUID target = UUID.randomUUID();
        UUID source = UUID.randomUUID();

        DamagePacket packet = DamagePacket.builder()
                .packetId(1)
                .targetMinionId(target)
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(source)
                .sourceCardId("101264")
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(3)
                .build();

        assertEquals(3, packet.remaining());
        assertTrue(packet.isEnvironmental());
        assertEquals(Optional.of("101264"), packet.optionalSourceCardId());

        DamagePacket prevented = packet.withAdditionalPrevention(2).withAdditionalPrevention(5);
        assertEquals(3, prevented.preventedAmount());
        assertEquals(0, prevented.remaining());

        DamagePacket decodedSingle = DamagePacket.decode(packet.encode());
        assertEquals(packet, decodedSingle);

        DamagePacket second = DamagePacket.builder()
                .packetId(2)
                .targetMinionId(target)
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(UUID.randomUUID())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .preventedAmount(1)
                .build();
        assertFalse(second.isEnvironmental());
        assertTrue(second.optionalSourceCardId().isEmpty());

        String encodedList = DamagePacket.encodeList(List.of(packet, second));
        assertEquals(List.of(packet, second), DamagePacket.decodeList(encodedList));
        assertEquals(List.of(), DamagePacket.decodeList(""));
        assertEquals("", DamagePacket.encodeList(List.of()));

        assertThrows(IllegalArgumentException.class, () -> DamagePacket.decode("bad|format"));
        assertThrows(IllegalArgumentException.class, () -> packet.withAdditionalPrevention(-1));
        assertThrows(IllegalArgumentException.class,
                () -> DamagePacket.builder().targetMinionId(target).sourceEntityId(source).initialAmount(0).build());
        assertThrows(IllegalArgumentException.class,
                () -> DamagePacket.builder().targetMinionId(target).sourceEntityId(source)
                        .initialAmount(2).preventedAmount(3).build());
    }

    @Test
    void declaredStrikeFactoriesAndCodecRoundtrip() {
        assertEquals(DeclaredStrike.handStrike(), DeclaredStrike.decode(DeclaredStrike.handStrike().encode()));
        assertEquals(DeclaredStrike.dodge(), DeclaredStrike.decode(DeclaredStrike.dodge().encode()));
        assertEquals(DeclaredStrike.combatEnds(), DeclaredStrike.decode(DeclaredStrike.combatEnds().encode()));
        DeclaredStrike none = DeclaredStrike.none();
        assertTrue(none.isNone());
        assertEquals(none, DeclaredStrike.decode(none.encode()));

        UUID weaponId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        DeclaredStrike formOfTheMist = DeclaredStrike.builder(StrikeKind.COMBAT_ENDS)
                .weaponCardId(weaponId)
                .sourceCardId(cardId)
                .strikeDefinitionId("100768:sup")
                .firstStrike(true)
                .continueActionAfterCombat(true)
                .build();

        assertEquals(Optional.of(weaponId), formOfTheMist.optionalWeaponCardId());
        assertEquals(Optional.of(cardId), formOfTheMist.optionalSourceCardId());
        assertEquals(Optional.of("100768:sup"), formOfTheMist.optionalStrikeDefinitionId());
        assertEquals(formOfTheMist, DeclaredStrike.decode(formOfTheMist.encode()));

        assertThrows(IllegalArgumentException.class, () -> DeclaredStrike.decode("ONLY_ONE"));
    }

    @Test
    void pendingRegionChangeSupportsTorporAshHeapAndImbuedIncapacitated() {
        UUID vampId = UUID.randomUUID();
        UUID imbuedId = UUID.randomUUID();
        PendingRegionChange vampTorpor = new PendingRegionChange(
                vampId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
        PendingRegionChange imbuedIncap = new PendingRegionChange(
                imbuedId, Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE);
        PendingRegionChange vampBurned = new PendingRegionChange(
                vampId, Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE);

        assertEquals(vampTorpor, PendingRegionChange.decode(vampTorpor.encode()));
        assertEquals(imbuedIncap, PendingRegionChange.decode(imbuedIncap.encode()));

        Map<UUID, PendingRegionChange> map = new LinkedHashMap<>();
        map.put(vampId, vampTorpor);
        map.put(imbuedId, imbuedIncap);
        map.put(vampId, vampBurned);

        String encoded = PendingRegionChange.encodeMap(map);
        Map<UUID, PendingRegionChange> decoded = PendingRegionChange.decodeMap(encoded);
        assertEquals(2, decoded.size());
        assertEquals(Region.ASH_HEAP, decoded.get(vampId).targetRegion());
        assertEquals(Region.INCAPACITATED, decoded.get(imbuedId).targetRegion());
        assertEquals(List.of(vampId, imbuedId), List.copyOf(decoded.keySet()));
        assertEquals(Map.of(), PendingRegionChange.decodeMap("  "));
        assertThrows(IllegalArgumentException.class, () -> PendingRegionChange.decode("bad-entry"));
    }

    @Test
    void carryoverAndDamagePreventionSpecsEvaluateMatchingRules() {
        CombatCarryoverSpec onBlocked = CombatCarryoverSpec.onBlocked(
                CombatCarryoverSpec.Target.DEFENDING_MINION, "101850:sup");
        assertTrue(onBlocked.timing().matches(true));
        assertFalse(onBlocked.timing().matches(false));

        CombatCarryoverSpec onEnter = CombatCarryoverSpec.onEnterCombat(
                CombatCarryoverSpec.Target.ACTING_MINION, "100266");
        assertFalse(onEnter.timing().matches(true));
        assertTrue(onEnter.timing().matches(false));

        CombatCarryoverSpec any = CombatCarryoverSpec.anyCombat(
                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "any-effect");
        assertTrue(any.timing().matches(true));
        assertTrue(any.timing().matches(false));

        assertThrows(IllegalArgumentException.class,
                () -> CombatCarryoverSpec.onBlocked(CombatCarryoverSpec.Target.ACTING_MINION, " "));

        DamagePreventionSpec minionOnlyNormal = DamagePreventionSpec.builder("armor")
                .amount(2)
                .allowedTypes(DamageType.NORMAL)
                .allowedSources(DamageSourceKind.MINION)
                .duration(CombatEffectDuration.ROUND)
                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                .build();

        UUID target = UUID.randomUUID();
        UUID src = UUID.randomUUID();
        DamagePacket minionNormal = DamagePacket.builder()
                .packetId(0)
                .targetMinionId(target)
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(src)
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build();
        DamagePacket minionAgg = DamagePacket.builder()
                .packetId(1)
                .targetMinionId(target)
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(src)
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build();
        DamagePacket retainerNormal = DamagePacket.builder()
                .packetId(2)
                .targetMinionId(target)
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(src)
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();

        assertTrue(minionOnlyNormal.matches(minionNormal));
        assertFalse(minionOnlyNormal.matches(minionNormal.withAdditionalPrevention(2)));
        assertFalse(minionOnlyNormal.matches(minionAgg));
        assertFalse(minionOnlyNormal.matches(retainerNormal));
        assertFalse(minionOnlyNormal.matches(null));
    }

    @Test
    void strikeCandidateManeuverGrantAndPressGrantEvaluateProperly() {
        StrikeCandidate hand = StrikeCandidate.builder(StrikeKind.HAND_STRIKE).build();
        assertTrue(hand.usableAt(CombatRange.CLOSE));
        assertFalse(hand.usableAt(CombatRange.LONG));
        assertFalse(hand.isWeapon());
        assertFalse(hand.isCardStrike());

        UUID weaponId = UUID.randomUUID();
        StrikeCandidate magnum = StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(weaponId)
                .strikeDefinitionId("100001")
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .firstStrike(false)
                .build();
        assertTrue(magnum.usableAt(CombatRange.CLOSE));
        assertTrue(magnum.usableAt(CombatRange.LONG));
        assertTrue(magnum.isWeapon());
        assertEquals(Optional.of(weaponId), magnum.optionalWeaponCardId());

        ManeuverGrant optionalEither = ManeuverGrant.builder("magnum")
                .direction(CombatRangeDirection.EITHER)
                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                .build();
        assertFalse(optionalEither.isMandatory());
        assertTrue(optionalEither.appliesTo(CombatRange.CLOSE));
        assertTrue(optionalEither.appliesTo(CombatRange.LONG));
        assertTrue(optionalEither.isUsable(null, null, null, null));

        ManeuverGrant mandatoryLong = ManeuverGrant.builder("forced-long")
                .mandatory()
                .direction(CombatRangeDirection.LONG)
                .obligation(CombatGrantObligation.MANDATORY)
                .usableWhen((g, c, m, s) -> false)
                .build();
        assertTrue(mandatoryLong.isMandatory());
        assertTrue(mandatoryLong.appliesTo(CombatRange.CLOSE));
        assertFalse(mandatoryLong.appliesTo(CombatRange.LONG));
        assertFalse(mandatoryLong.isUsable(null, null, null, null));

        PressGrant mandatoryContinue = PressGrant.builder("rush-press")
                .mandatory()
                .direction(PressDirection.CONTINUE)
                .build();
        assertTrue(mandatoryContinue.isMandatory());
        assertTrue(mandatoryContinue.appliesTo(false));
        assertFalse(mandatoryContinue.appliesTo(true));
        assertTrue(mandatoryContinue.isUsable(null, null, null, null));

        PressGrant paidPress = PressGrant.builder("paid-press")
                .bloodCost(2)
                .build();
        assertFalse(paidPress.isUsable(null, null, null, null));
        net.vekn.vtes.views.View poorMinion = org.mockito.Mockito.mock(net.vekn.vtes.views.View.class);
        org.mockito.Mockito.when(poorMinion.optionalInteger(net.vekn.vtes.views.Attributes.BLOOD, 0)).thenReturn(1);
        assertFalse(paidPress.isUsable(null, null, poorMinion, null));
        net.vekn.vtes.views.View fundedMinion = org.mockito.Mockito.mock(net.vekn.vtes.views.View.class);
        org.mockito.Mockito.when(fundedMinion.optionalInteger(net.vekn.vtes.views.Attributes.BLOOD, 0)).thenReturn(2);
        assertTrue(paidPress.isUsable(null, null, fundedMinion, null));
    }
}
