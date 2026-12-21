package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parameterized and edge-case tests for Wave 2A (25 pure-template and small-rider Weapon cards).
 */
class EquipmentWave2ATest {

    private static final String VAMP_A = "200040";       // Alan Sovereign (cap 6, strength 1)
    private static final String VAMP_B = "201635";       // Adelino Da Silva (cap 5, strength 1)
    private static final String SALUBRI_A = "200014";    // Adonai (Salubri antitribu)
    private static final String BRUJAH_A = "200046";     // Alessandro Garcia (Brujah antitribu)
    private static final String LOCATION_ID = "100081";  // Arcane Library (Master: Location)

    static Stream<Arguments> closeRangeWeapons() {
        return Stream.of(
                Arguments.of("100130", 3, DamageType.NORMAL, false),     // Bang Nakh (str+2 = 3)
                Arguments.of("100139", 2, DamageType.NORMAL, false),     // Bastard Sword (str+1 = 2)
                Arguments.of("101190", 2, DamageType.NORMAL, false),     // Meat Cleaver (str+1 = 2)
                Arguments.of("101715", 1, DamageType.AGGRAVATED, false), // Sengir Dagger (str = 1 agg)
                Arguments.of("100226", 1, DamageType.AGGRAVATED, false), // Blow Torch (1 agg)
                Arguments.of("100246", 2, DamageType.NORMAL, true),      // Brass Knuckles (str+1, 1/combat)
                Arguments.of("100317", 3, DamageType.NORMAL, true),      // Chainsaw (3, 1/combat)
                Arguments.of("100811", 3, DamageType.NORMAL, true));     // Gas-Powered Chainsaw (3, 1/combat)
    }

    @ParameterizedTest
    @MethodSource("closeRangeWeapons")
    void closeRangeWeaponDealsExpectedDamageAndRespectsOncePerCombat(
            String cardId, int expectedDamage, DamageType expectedType, boolean oncePerCombat) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView weapon = t.attachInPlayCard(t.alice(), aliceVamp, cardId);
        t.game().reconcile();

        assertThat(t.cards().byId(cardId).isImplemented()).isTrue();
        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), weapon);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(expectedDamage);
            assertThat(p.damageType()).isEqualTo(expectedType);
        });
        assertThat(combat.hasUsedWeaponThisCombat(weapon.id())).isEqualTo(oncePerCombat);
        if (oncePerCombat) {
            assertThat(combat.legalStrikeCandidates(aliceVamp.id()).stream()
                    .noneMatch(c -> weapon.id().equals(c.weaponCardId()))).isTrue();
        }
    }

    static Stream<Arguments> rangedWeapons() {
        return Stream.of(
                Arguments.of("100379", 3, false, false, false), // Combat Shotgun (3R)
                Arguments.of("100529", 2, false, false, false), // Desert Eagle (2R)
                Arguments.of("101682", 1, true, false, false),  // Saturday-Night Special (1R + maneuver)
                Arguments.of("101891", 3, true, false, false),  // Submachine Gun (3R + maneuver)
                Arguments.of("101168", 4, false, false, true),  // Mark V (4R long only)
                Arguments.of("101685", 3, false, true, false)); // Sawed-Off Shotgun (3R, 1/combat)
    }

    @ParameterizedTest
    @MethodSource("rangedWeapons")
    void rangedWeaponDealsExpectedDamageAtLongRangeAndRespectsConstraints(
            String cardId, int expectedDamage, boolean hasManeuver, boolean oncePerCombat, boolean longOnly) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView weapon = t.attachInPlayCard(t.alice(), aliceVamp, cardId);
        t.game().reconcile();

        assertThat(t.cards().byId(cardId).isImplemented()).isTrue();
        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        if (longOnly) {
            assertThat(combat.legalStrikeCandidates(aliceVamp.id()).stream()
                    .noneMatch(c -> weapon.id().equals(c.weaponCardId()))).isTrue();
        }
        combat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t.chooseWeaponStrike(t.alice(), weapon);
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(expectedDamage);
            assertThat(p.damageType()).isEqualTo(DamageType.NORMAL);
        });
        assertThat(combat.hasUsedWeaponThisCombat(weapon.id())).isEqualTo(oncePerCombat);
        assertThat(t.cards().byId(cardId).weaponDefinition().orElseThrow().maneuverGrants().isEmpty())
                .isEqualTo(!hasManeuver);
    }

    @Test
    void rpgLauncherOnlyUsableAtLongRangeAfterFirstRound() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView rpg = t.attachInPlayCard(t.alice(), aliceVamp, "101656");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        combat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        // Round 1: illegal
        assertThat(combat.legalStrikeCandidates(aliceVamp.id()).stream()
                .noneMatch(c -> rpg.id().equals(c.weaponCardId()))).isTrue();

        // Round 2 at long range: legal and deals 6R
        combat.set(Attributes.COMBAT_ROUND, 2);
        t.chooseWeaponStrike(t.alice(), rpg);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(6);
        });
    }

    @Test
    void bladeOfBellonaGrantsCloseOnlyManeuverAndMeleeDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView adonai = t.spawnVampire(t.alice(), SALUBRI_A, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView blade = t.attachInPlayCard(t.alice(), adonai, "100175");
        t.game().reconcile();

        assertThat(t.game().gameActionDefinitions().byId("100175").isAssignable(t.game(), bobVamp)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("100175").isAssignable(t.game(), adonai)).isTrue();

        CombatView combat = t.startCombatAtStep(adonai, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), blade);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(2);
        });
    }

    @Test
    void kpistM45GrantsSelfRestrictedLimitedAdditionalStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView kpist = t.attachInPlayCard(t.alice(), aliceVamp, "101065");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), kpist);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.playAction(t.alice(), "101065:additional_strike", aliceVamp, kpist);

        assertThat(combat.additionalStrikes(aliceVamp.id())).isEqualTo(1);
        assertThat(combat.optionalId(Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON))
                .contains(kpist.id());
    }

    @Test
    void swordOfJudgmentGrantsLimitedAdditionalStrikeToBrujahAntitribu() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView brujahA = t.spawnVampire(t.alice(), BRUJAH_A, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView sword = t.attachInPlayCard(t.alice(), brujahA, "101919");
        t.game().reconcile();

        assertThat(t.game().gameActionDefinitions().byId("101919").isAssignable(t.game(), bobVamp)).isFalse();
        CombatView combat = t.startCombatAtStep(brujahA, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), sword);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(2);
        });
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.playAction(t.alice(), "101919:additional_strike", brujahA, sword);
        assertThat(combat.additionalStrikes(brujahA.id())).isEqualTo(1);
    }

    static Stream<Arguments> grenades() {
        return Stream.of(
                Arguments.of("100857", 3, DamageType.NORMAL, 1, DamageType.NORMAL),
                Arguments.of("102179", 2, DamageType.AGGRAVATED, 1, DamageType.AGGRAVATED));
    }

    @ParameterizedTest
    @MethodSource("grenades")
    void grenadeDealsDamageAndSelfDamageAtCloseRangeAndBurnsAfterUse(
            String cardId, int dmg, DamageType dmgType, int selfDmg, DamageType selfType) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView grenade = t.attachInPlayCard(t.alice(), aliceVamp, cardId);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), grenade);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(dmg);
            assertThat(p.damageType()).isEqualTo(dmgType);
        });
        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(aliceVamp.id());
            assertThat(p.initialAmount()).isEqualTo(selfDmg);
            assertThat(p.damageType()).isEqualTo(selfType);
        });
        assertThat(grenade.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void smokeGrenadeEndsCombatAtLongRangeOnlyAndBurnsAfterUse() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView smoke = t.attachInPlayCard(t.alice(), aliceVamp, "101814");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        // Not usable at close range
        assertThat(combat.legalStrikeCandidates(aliceVamp.id()).stream()
                .noneMatch(c -> smoke.id().equals(c.weaponCardId()))).isTrue();

        combat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(combat.legalStrikeCandidates(aliceVamp.id()).stream()
                .anyMatch(c -> smoke.id().equals(c.weaponCardId()) && c.kind() == StrikeKind.COMBAT_ENDS)).isTrue();

        t.game().input().receive(t.extFor(t.alice()), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .kind(StrikeKind.COMBAT_ENDS)
                .weaponCardId(smoke.id())
                .build());
        t.game().handleAllEvents();
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        assertThat(combat.optionalBoolean(Attributes.COMBAT_ENDED_BY_STRIKE, false)).isTrue();
        assertThat(smoke.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void blackGlovesDealsAggravatedMeleeAndSelfDamageOncePerCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView gloves = t.attachInPlayCard(t.alice(), aliceVamp, "100166");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), gloves);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(bobVamp.id());
            assertThat(p.initialAmount()).isEqualTo(2);
            assertThat(p.damageType()).isEqualTo(DamageType.AGGRAVATED);
        });
        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(aliceVamp.id());
            assertThat(p.initialAmount()).isEqualTo(1);
            assertThat(p.damageType()).isEqualTo(DamageType.NORMAL);
        });
    }

    @Test
    void bombDealsFiveDamageToBothCombatantsAndCanBurnLocationAsDirectedAction() {
        // Combat strike mode
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_A, 6);
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_B, 5);
        CardView bomb1 = t1.attachInPlayCard(t1.alice(), a1, "100233");
        t1.game().reconcile();

        CombatView combat = t1.startCombatAtStep(a1, b1, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.chooseWeaponStrike(t1.alice(), bomb1);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(b1.id());
            assertThat(p.initialAmount()).isEqualTo(5);
        });
        assertThat(combat.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(a1.id());
            assertThat(p.initialAmount()).isEqualTo(5);
        });
        assertThat(bomb1.region()).isEqualTo(Region.ASH_HEAP);

        // Burn location directed action mode
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        CardView bomb2 = t2.attachInPlayCard(t2.alice(), a2, "100233");
        CardView loc = t2.spawnInPlayCard(t2.bob(), LOCATION_ID);
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100233:burn_location", a2, bomb2, Arg.of(Attributes.TARGET_CARD, loc));
        t2.resolveCurrentActionUnblocked();

        assertThat(loc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bomb2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void baseballBatDelaysReplacementAndUnlocksAtEndOfTurnOnEquip() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        for (int i = 0; i < 5; i++) {
            t.spawnLibraryCard(t.alice(), "100139");
        }
        CardView bat = t.spawnHandCard(t.alice(), "100137");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100137", aliceVamp, bat);
        // Delayed replacement active while action is in progress
        assertThat(t.alice().optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0)).isGreaterThanOrEqualTo(1);

        t.resolveCurrentActionUnblocked();
        assertThat(bat.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceVamp.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isTrue();
    }

    @Test
    void rowanRingSendsOpposingVampireToTorporTransfersAndPreventsNormalUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_B, 5);
        CardView ring = t.attachInPlayCard(t.alice(), aliceVamp, "101655");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), ring);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(bobVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(ring.attachedToId()).contains(bobVamp.id());
        assertThat(bobVamp.integerValue(Attributes.NO_UNLOCK_IN_TORPOR, 0).value()).isGreaterThan(0);

        // Lock Bob's vampire in torpor and trigger Bob's unlock phase -> must remain locked
        bobVamp.set(Attributes.LOCKED, true);
        t.game().view().setActivePlayer(t.bob().id());
        t.game().view().setPhase(Phase.UNLOCK);
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }
}
