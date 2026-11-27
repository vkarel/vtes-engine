package net.vekn.vtes.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.views.Attributes;

/**
 * Unit tests verifying Batch 1a combat enums, extended core enums, and attribute key integrity.
 */
class CombatEnumsTest {

    @Test
    void gameWindowIdentifiesAllCombatWindows() {
        Set<GameWindow> combatWindows = new HashSet<>();
        for (GameWindow window : GameWindow.values()) {
            boolean expected = window.name().startsWith("COMBAT_");
            assertEquals(expected, window.isCombatWindow(), "Mismatch for " + window);
            if (expected) {
                combatWindows.add(window);
            }
        }
        assertEquals(9, combatWindows.size());
        assertFalse(GameWindow.MINION_PHASE_ACTION.isCombatWindow());
        assertFalse(GameWindow.CANCEL_WINDOW.isCombatWindow());
        assertFalse(GameWindow.REFERENDUM_POLLING.isCombatWindow());
    }

    @Test
    void everyCombatStepMapsToValidCombatWindow() {
        for (CombatStep step : CombatStep.values()) {
            GameWindow window = step.window();
            assertNotNull(window, "Null window for " + step);
            assertTrue(window.isCombatWindow(), step + " should map to a combat window, got " + window);
        }
        assertEquals(GameWindow.COMBAT_BEFORE_RANGE, CombatStep.BEFORE_RANGE.window());
        assertEquals(GameWindow.COMBAT_DETERMINE_RANGE, CombatStep.DETERMINE_RANGE.window());
        assertEquals(GameWindow.COMBAT_BEFORE_STRIKES, CombatStep.BEFORE_STRIKES.window());
        assertEquals(GameWindow.COMBAT_CHOOSE_STRIKES, CombatStep.CHOOSE_STRIKES.window());
        assertEquals(GameWindow.COMBAT_CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES.window());
        assertEquals(GameWindow.COMBAT_DAMAGE_RESOLUTION, CombatStep.DAMAGE_RESOLUTION.window());
        assertEquals(GameWindow.COMBAT_ADDITIONAL_STRIKES, CombatStep.GAIN_ADDITIONAL_STRIKE.window());
        assertEquals(GameWindow.COMBAT_PRESS, CombatStep.PRESS.window());
        assertEquals(GameWindow.COMBAT_END_OF_ROUND, CombatStep.END_OF_ROUND.window());
        assertEquals(GameWindow.COMBAT_END_OF_COMBAT, CombatStep.END_OF_COMBAT.window());
    }

    @Test
    void combatRangeOppositeTogglesCloseAndLong() {
        assertEquals(CombatRange.LONG, CombatRange.CLOSE.opposite());
        assertEquals(CombatRange.CLOSE, CombatRange.LONG.opposite());
    }

    @Test
    void extendedCoreEnumsExist() {
        assertNotNull(ActionState.valueOf("IN_COMBAT"));
        assertNotNull(EntityType.valueOf("COMBAT"));
        assertNotNull(EntityType.valueOf("COMBAT_EFFECT"));
        assertNotNull(Region.valueOf("INCAPACITATED"));
    }

    @Test
    void attributesKeysAreNonBlankAndUnique() throws IllegalAccessException {
        Set<String> seen = new HashSet<>();
        for (Field field : Attributes.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                String value = (String) field.get(null);
                assertNotNull(value, "Null attribute key for " + field.getName());
                assertFalse(value.isBlank(), "Blank attribute key for " + field.getName());
                assertTrue(seen.add(value), "Duplicate attribute value '" + value + "' on " + field.getName());
            }
        }
        assertEquals("currentCombat", Attributes.CURRENT_COMBAT);
        assertEquals("strength", Attributes.STRENGTH);
        assertEquals("pendingRegionChanges", Attributes.PENDING_REGION_CHANGES);
        assertEquals("combatUsedActions", Attributes.COMBAT_USED_ACTIONS);
    }

    @Test
    void combatDomainEnumsExposeExpectedValues() {
        assertEquals(Set.of(
                CombatEffectDuration.STRIKE,
                CombatEffectDuration.ROUND,
                CombatEffectDuration.COMBAT,
                CombatEffectDuration.UNTIL_USED),
                Set.of(CombatEffectDuration.values()));
        assertEquals(Set.of(
                StrikeKind.HAND_STRIKE,
                StrikeKind.WEAPON_STRIKE,
                StrikeKind.DODGE,
                StrikeKind.COMBAT_ENDS,
                StrikeKind.SPECIAL,
                StrikeKind.NONE),
                Set.of(StrikeKind.values()));
        assertEquals(Set.of(DamageType.NORMAL, DamageType.AGGRAVATED), Set.of(DamageType.values()));
        assertEquals(Set.of(CombatGrantObligation.OPTIONAL, CombatGrantObligation.MANDATORY),
                Set.of(CombatGrantObligation.values()));
        assertEquals(Set.of(
                CombatGrantUsage.SINGLE_USE,
                CombatGrantUsage.ONCE_PER_ROUND,
                CombatGrantUsage.ONCE_PER_COMBAT,
                CombatGrantUsage.UNLIMITED),
                Set.of(CombatGrantUsage.values()));
        assertEquals(Set.of(
                RegionChangeCause.UNMENDED_DAMAGE,
                RegionChangeCause.AGGRAVATED_DAMAGE,
                RegionChangeCause.ZERO_LIFE,
                RegionChangeCause.CARD_EFFECT,
                RegionChangeCause.RESCUE,
                RegionChangeCause.OTHER),
                Set.of(RegionChangeCause.values()));
    }

    @Test
    void damageSourceKindIdentifiesEnvironmentalSources() {
        assertFalse(DamageSourceKind.MINION.isEnvironmental());
        assertTrue(DamageSourceKind.RETAINER.isEnvironmental());
        assertTrue(DamageSourceKind.CARD.isEnvironmental());
    }

    @Test
    void pressDirectionEvaluatesApplicabilityAndResult() {
        assertTrue(PressDirection.CONTINUE.appliesTo(false));
        assertFalse(PressDirection.CONTINUE.appliesTo(true));
        assertTrue(PressDirection.CONTINUE.resultingContinues(false));
        assertTrue(PressDirection.CONTINUE.resultingContinues(true));

        assertFalse(PressDirection.END.appliesTo(false));
        assertTrue(PressDirection.END.appliesTo(true));
        assertFalse(PressDirection.END.resultingContinues(false));
        assertFalse(PressDirection.END.resultingContinues(true));

        assertTrue(PressDirection.EITHER.appliesTo(false));
        assertTrue(PressDirection.EITHER.appliesTo(true));
        assertTrue(PressDirection.EITHER.resultingContinues(false));
        assertFalse(PressDirection.EITHER.resultingContinues(true));
    }

    @Test
    void combatRangeDirectionEvaluatesApplicabilityTargetAndNullGuard() {
        assertFalse(CombatRangeDirection.CLOSE.appliesTo(CombatRange.CLOSE));
        assertTrue(CombatRangeDirection.CLOSE.appliesTo(CombatRange.LONG));
        assertEquals(CombatRange.CLOSE, CombatRangeDirection.CLOSE.targetRange(CombatRange.LONG));
        assertEquals(CombatRange.CLOSE, CombatRangeDirection.CLOSE.targetRange(CombatRange.CLOSE));

        assertTrue(CombatRangeDirection.LONG.appliesTo(CombatRange.CLOSE));
        assertFalse(CombatRangeDirection.LONG.appliesTo(CombatRange.LONG));
        assertEquals(CombatRange.LONG, CombatRangeDirection.LONG.targetRange(CombatRange.CLOSE));
        assertEquals(CombatRange.LONG, CombatRangeDirection.LONG.targetRange(CombatRange.LONG));

        assertTrue(CombatRangeDirection.EITHER.appliesTo(CombatRange.CLOSE));
        assertTrue(CombatRangeDirection.EITHER.appliesTo(CombatRange.LONG));
        assertEquals(CombatRange.LONG, CombatRangeDirection.EITHER.targetRange(CombatRange.CLOSE));
        assertEquals(CombatRange.CLOSE, CombatRangeDirection.EITHER.targetRange(CombatRange.LONG));

        assertThrows(NullPointerException.class, () -> CombatRangeDirection.CLOSE.appliesTo(null));
        assertThrows(NullPointerException.class, () -> CombatRangeDirection.LONG.targetRange(null));
    }
}
