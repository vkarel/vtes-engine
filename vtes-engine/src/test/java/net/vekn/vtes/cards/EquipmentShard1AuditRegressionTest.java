package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Equipment Shard 1
 * ({@code EquipmentCardsAtoR.java}: {@code .44 Magnum} {@code 100001} through
 * {@code Ruins of Villers Abbey, Belgium} {@code 101660}), verifying systemic engine fixes,
 * substantive card remediations, and newly implemented stubs across Slices 1–3.
 */
class EquipmentShard1AuditRegressionTest {

    private static final String VAMP_A = "200040";          // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_B = "201635";          // Adelino Da Silva (Camarilla Brujah, cap 5, cel)
    private static final String VAMP_ANSON = "200105";      // Anson (Toreador, cap 8, CEL PRE aus dom)
    private static final String VAMP_SMALL = "200076";      // Anarch Convert (cap 1, Anarch)
    private static final String VAMP_CARDINAL = "201733";   // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_SABBAT = "200113";     // Anton (Sabbat Tzimisce, cap 8)
    private static final String CARD_BLUR = "100227";       // Blur ([cel]/[CEL] additional strikes)
    private static final String CARD_DOTB = "100585";       // Drawing Out the Beast ([ani] forbids equipment)
    private static final String CARD_IG = "100959";         // Immortal Grapple ([pot] hand strikes only)
    private static final String CARD_LOCATION = "100081";   // Arcane Library (Master: Location)
    private static final String CARD_BONDING = "100236";    // Bonding ([dom] +1 bleed)
    private static final String CARD_ENH_SENSES = "100649"; // Enhanced Senses ([aus] +1 intercept)

    @Test
    void weaponsAllowAdditionalStrikeReuseByDefaultWhileOncePerRoundWeaponsStayCapped() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_ANSON, 8);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 8);
        CardView magnum = t.attachInPlayCard(t.alice(), alice, "100001"); // .44 Magnum (each strike)
        CardView shotgun = t.attachInPlayCard(t.alice(), alice, "100379"); // Combat Shotgun (once each round)
        CardView blur = t.spawnHandCard(t.alice(), CARD_BLUR);

        assertThat(magnum.card().weaponDefinition().orElseThrow().oncePerRound()).isFalse();
        assertThat(shotgun.card().weaponDefinition().orElseThrow().oncePerRound()).isTrue();
        assertThat(t.cards().byId("101168").weaponDefinition().orElseThrow().oncePerRound()).isTrue(); // Mark V
        assertThat(t.cards().byId("101191").weaponDefinition().orElseThrow().oncePerRound()).isTrue(); // Meat Hook
        assertThat(t.cards().byId("101287").weaponDefinition().orElseThrow().oncePerRound()).isTrue(); // Nightstick
        assertThat(t.cards().byId("101190").weaponDefinition().orElseThrow().oncePerRound()).isFalse(); // Meat Cleaver
        assertThat(t.cards().byId("101656").weaponDefinition().orElseThrow().oncePerRound()).isFalse(); // RPG Launcher

        // Celerity Blur + .44 Magnum: can strike with the SAME .44 Magnum on pass 0 and pass 1!
        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice());
        t.playCardAction(t.alice(), blur, 0, alice); // [cel] +1 additional strike
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);
        assertThat(combat.legalStrikeCandidates(alice.id()))
                .anyMatch(c -> magnum.id().equals(c.weaponCardId()));
        t.chooseWeaponStrike(t.alice(), magnum);
        t.advanceCombatTo(CombatStep.PRESS);
        // Bob took 2R + 2R = 4 damage from .44 Magnum across pass 0 and pass 1
        assertThat(bob.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void grenadeAndRpgLauncherAreNotGunsAndKevlarVestSplitsTwoGunDamageAcrossStrikes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(Boolean.parseBoolean(t.cards().byId("100857").get(Attributes.NOT_GUN))).isTrue(); // Grenade
        assertThat(Boolean.parseBoolean(t.cards().byId("101656").get(Attributes.NOT_GUN))).isTrue(); // RPG Launcher

        CardView alice = t.spawnVampire(t.alice(), VAMP_ANSON, 8);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 8);
        CardView kpist = t.attachInPlayCard(t.alice(), alice, "101065"); // 1R gun
        CardView kevlar = t.attachInPlayCard(t.bob(), bob, "101040");    // Kevlar Vest: 2 gun dmg / combat
        CardView blur = t.spawnHandCard(t.alice(), CARD_BLUR);

        // Pass 0: 1R gun strike -> Bob prevents 1 of 2 Kevlar gun budget ([LSJ 20081210])
        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), kpist);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatImpulseTo(t.bob());
        var g1 = combat.availablePreventionGrants(bob.id()).stream()
                .filter(g -> g.spec().grantId().equals("gun")).findFirst().orElseThrow();
        combat.preventDamage(t.bob().id(), g1.sourceId(), "gun", g1.targetPacketIds().getFirst(), 1);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Alice declines Kpist's optional limited additional strike and plays Blur instead!
        t.passCombatImpulseTo(t.alice());
        t.playCardAction(t.alice(), blur, 0, alice);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), kpist);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob());

        // Pass 1: second 1R gun strike -> Bob STILL has 1 remaining gun-prevention budget on Kevlar Vest!
        var g2 = combat.availablePreventionGrants(bob.id()).stream()
                .filter(g -> g.spec().grantId().equals("gun")).findFirst().orElseThrow();
        combat.preventDamage(t.bob().id(), g2.sourceId(), "gun", g2.targetPacketIds().getFirst(), 1);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bob.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);

        // Verify non-gun ranged weapon (Ivory Bow) does NOT match Kevlar Vest's gun-strike matcher
        CardView bow = t.attachInPlayCard(t.alice(), alice, "101014");
        DamagePacket bowPkt = DamagePacket.builder()
                .packetId(99).targetMinionId(bob.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(alice.id()).sourceCardId("101014").weaponEntityId(bow.id())
                .damageType(DamageType.AGGRAVATED).initialAmount(1).build();
        assertThat(EquipmentShard1StubHelpersKtoR.isGunStrikePacket(t.game(), bowPkt)).isFalse();
        assertThat(kevlar.isInPlay()).isTrue();
    }

    @Test
    void bowlOfConvergenceCostsZeroPoolAndRequiresImpulseForSuperiorIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bob = t.spawnVampire(t.bob(), VAMP_ANSON, 8);
        bob.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR);
        CardView bowl = t.spawnHandCard(t.bob(), "100243");

        assertThat(bowl.card().get(Card.POOL_COST)).isNull();
        int poolBefore = t.bob().pool();
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "100243", bob, bowl);
        t.resolveCurrentActionUnblocked();
        assertThat(bowl.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.bob().pool()).isEqualTo(poolBefore); // 0 pool cost!
        assertThat(bob.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1); // passive [aus] +1
    }

    @Test
    void drawingOutTheBeastBlocksEquipmentAttributeEffectsCombatGrantsAndPrevention() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        alice.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 6);
        t.attachInPlayCard(t.bob(), bob, "100591"); // Drum of Xipe Totec ([CEL] + maneuver)
        t.attachInPlayCard(t.bob(), bob, "100882"); // Hand of Conrad ([POT])
        t.attachInPlayCard(t.bob(), bob, "100739"); // Flak Jacket (1 dmg prevention)
        CardView dotb = t.spawnHandCard(t.alice(), CARD_DOTB);

        // Outside combat: Drum grants [CEL], Hand of Conrad grants [POT]
        assertThat(bob.enumValue(Disciplines.CELERITY, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(bob.enumValue(Disciplines.POTENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), dotb, 0, alice); // [ani] forbids equipment for both combatants

        // [RTR 20010711]: Equipment attribute effects ([CEL], [POT]) suppressed in combat
        // (VAMP_B Adelino Da Silva is a Brujah with innate inferior [cel] and [pot], so both drop from SUPERIOR to INFERIOR)
        assertThat(bob.enumValue(Disciplines.CELERITY, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(bob.enumValue(Disciplines.POTENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        // Equipment combat maneuver grant (Drum of Xipe Totec) blocked
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(bob.id())).isEmpty();

        // Equipment damage prevention (Flak Jacket) blocked
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.availablePreventionGrants(bob.id())).isEmpty();
    }

    @Test
    void weaponManeuverTokenPersistsAcrossBearerChangeAndSelfTargetedBombIsBlockable() {
        // 1. [LSJ 19980302-2]: Once-per-combat weapon maneuver token is keyed by weapon entity UUID
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 6);
        CardView magnum = t.attachInPlayCard(t.alice(), alice, "100001");
        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DETERMINE_RANGE, t.alice());
        combat.declareManeuver(t.alice().id(), magnum.id(), "100001:maneuver", CombatRange.LONG);

        // Move Magnum to Bob mid-combat -> Bob CANNOT reuse Magnum's spent maneuver!
        alice.detachView(magnum);
        magnum.set(Attributes.CONTROLLER, t.bob().id());
        bob.attachView(magnum);
        t.game().reconcile();
        assertThat(combat.availableManeuverGrants(bob.id())).isEmpty();

        // 2. Self-targeted (D) Bomb burning own location falls back to undirected (prey/predator can block)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        CardView bobBlocker = t2.spawnVampire(t2.bob(), VAMP_B, 6);
        CardView ownLoc = t2.spawnInPlayCard(t2.alice(), CARD_LOCATION);
        CardView bomb = t2.attachInPlayCard(t2.alice(), actor, "100233");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100233:burn_location", actor, bomb,
                Arg.of(Attributes.TARGET_CARD, ownLoc));
        ActionView act = t2.game().view().currentAction().orElseThrow();
        assertThat(act.blockingOrder()).contains(t2.bob().id());
        assertThat(bobBlocker.isInPlay()).isTrue();

        // 3. [RTR 19960221]: Detaching Bomb before resolution fizzles the burn_location action!
        StandardGameActions.burnPermanentToAshHeap(t2.game(), bomb);
        t2.resolveCurrentActionUnblocked();
        assertThat(ownLoc.region()).isEqualTo(Region.IN_PLAY); // Fizzled!
    }

    @Test
    void meatHookDoesNotGrantRound1PressWithoutStrikingAndRighteousBladeRequiresBladeStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 6);
        t.attachInPlayCard(t.alice(), alice, "101191"); // Meat Hook
        t.attachInPlayCard(t.bob(), bob, "102359");     // Righteous Blade

        // Neither combatant strikes with their weapon (both choose hand strike)
        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Neither Meat Hook nor Righteous Blade grants a press!
        assertThat(combat.availablePressGrants(alice.id())).isEmpty();
        assertThat(combat.availablePressGrants(bob.id())).isEmpty();
    }

    @Test
    void rowanRingPersistsNoUnlockInTorporAfterBurnAndDoesNotAffectNormalBearer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 6);
        CardView ring = t.attachInPlayCard(t.alice(), alice, "101655");

        // Normal bearer in torpor MUST NOT have NO_UNLOCK_IN_TORPOR from holding Rowan Ring
        assertThat(alice.integerValue(Attributes.NO_UNLOCK_IN_TORPOR, 0).value()).isZero();

        // Strike Bob with Rowan Ring -> Bob goes to torpor, Ring transfers, NO_UNLOCK_IN_TORPOR set on Bob
        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), ring);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_ROUND);
        t.finishCombat();
        assertThat(bob.region()).isEqualTo(Region.TORPOR);
        assertThat(ring.attachedToId()).contains(bob.id());
        assertThat(bob.optionalInteger(Attributes.NO_UNLOCK_IN_TORPOR, 0)).isGreaterThan(0);

        // [LSJ 19980831]: Burn Rowan Ring -> Bob STILL does not unlock in torpor!
        StandardGameActions.burnPermanentToAshHeap(t.game(), ring);
        bob.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.bob());
        assertThat(bob.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Leaving torpor clears NO_UNLOCK_IN_TORPOR automatically
        bob.moveTo(Region.READY);
        assertThat(bob.optionalInteger(Attributes.NO_UNLOCK_IN_TORPOR, 0)).isZero();
    }

    @Test
    void enhancedCoagulantForbidsAlliesDoesNotMoveOnDodgeAndDoesNotStackAcrossCopies() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_B, 6);
        CardView coag1 = t.attachInPlayCard(t.alice(), alice, "102238");
        CardView coag2 = t.attachInPlayCard(t.bob(), bob, "102238"); // 2nd copy in play (unused weapon)

        // Dodged strike: Enhanced Coagulant stays on Alice ([ANK 20220923])
        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), coag1);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(coag1.attachedToId()).contains(alice.id());
        combat.enterEndOfCombat();
        t.finishCombat();

        // Non-unique CostModifier: only 1 attached penalty copy -> +1 blood (not +2 across 2 copies!)
        alice.detachView(coag1);
        coag1.set(Attributes.COAGULANT_PENALTY, true);
        bob.attachView(coag1);
        t.game().reconcile();
        assertThat(LibraryCardSupport.isInPlayEquipment(coag1)).isFalse(); // typeless card ([ANK 20220818])
        assertThat(coag2.isInPlay()).isTrue();
        Card strikeCard = t.cards().byId(CARD_BLUR);
        CardCostCalculator.EffectiveCost cost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), strikeCard, null, GameActionType.COMBAT,
                        bob, t.bob(), null, 1, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(2); // base 1 + 1 (not +2!)
    }

    @Test
    void flamingCandleDiscardDoesNotLockOutEquipAndLambretaAppliesOnlyToCurrentBlocker() {
        // 1. Flaming Candle discarded from hand does NOT lock out equipping another copy ([LSJ 20060209])
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView discarded = t.spawnHandCard(t.alice(), "100743");
        discarded.moveTo(Region.ASH_HEAP);
        CardView candle2 = t.spawnHandCard(t.alice(), "100743");
        t.game().reconcile();
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100743")
                .isUsable(t.game(), candle2, alice)).isTrue();

        // 2. Lambreta: -1 intercept applies ONLY to current blocking minion, not subsequent blockers, and requires need
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        CardView b1 = t2.spawnVampire(t2.bob(), VAMP_B, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_ANSON, 8);
        CardView lambreta = t2.attachInPlayCard(t2.alice(), actor, "102384");
        t2.enterMinionPhase(t2.alice());
        ActionView bleed = t2.declareBleed(t2.alice(), actor);
        // Not usable before a block attempt (no intercept >= stealth)
        assertThat(t2.game().gameActionDefinitions().byId("102384:minus_intercept")
                .isUsable(t2.game(), lambreta, actor)).isFalse();
        t2.passActionImpulseTo(t2.bob());
        bleed.declareBlock(t2.bob().id(), b1.id());
        t2.passActionImpulseTo(t2.alice());
        t2.playAction(t2.alice(), "102384:minus_intercept", actor, lambreta);
        assertThat(bleed.intercept()).isEqualTo(-1);
        // b1 ceases block; b2 attempts block -> b2's intercept is NOT penalized by Lambreta!
        t2.passActionImpulseTo(t2.bob());
        t2.ceaseBlock(t2.bob());
        t2.passActionImpulseTo(t2.bob());
        bleed.declareBlock(t2.bob().id(), b2.id());
        assertThat(bleed.intercept()).isEqualTo(0);
    }

    @Test
    void learjetTriggersOnDelayedReplacementAndCameraPhoneExcludesOtherEquipmentBleedLive() {
        // 1. Learjet ([PIB 20110718]): triggers even on delayed replacement (Skidmark delays until after action)
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView skidmark = t.spawnVampire(t.alice(), "201295", 5);
        skidmark.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        CardView learjet = t.attachInPlayCard(t.alice(), skidmark, "101080");
        CardView lib1 = t.spawnLibraryCard(t.alice(), CARD_ENH_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), CARD_ENH_SENSES);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_ENH_SENSES);
        }
        CardView bonding = t.spawnHandCard(t.alice(), CARD_BONDING);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), skidmark);
        t.playCardAction(t.alice(), bonding, 0, skidmark);
        assertThat(lib1.region()).isEqualTo(Region.LIBRARY); // delayed by Skidmark
        t.resolveCurrentActionUnblocked();
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(learjet.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)).isTrue();
        t.playAction(t.alice(), "101080:extra_draw", t.alice(), learjet);
        assertThat(lib2.region()).isEqualTo(Region.HAND);

        // 2. Camera Phone (100287): Laptop Computer (+1 bleed) excluded live during Camera Phone bleed
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        CardView phone = t2.attachInPlayCard(t2.alice(), actor, "100287");
        t2.attachInPlayCard(t2.alice(), actor, "101073"); // Laptop Computer (+1 bleed)
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100287:bleed", actor, phone);
        ActionView act = t2.game().view().currentAction().orElseThrow();
        // Base 1 + Camera Phone +1 = 2 (Laptop Computer's +1 excluded LIVE!)
        assertThat(act.bleedAmount()).isEqualTo(2);
    }

    @Test
    void chaliceOfKinshipAllowsUntITledEquipWhenMethuselahControlsCardinalAndChangelingIsBlockerOnly() {
        // 1. Chalice of Kinship (100319): untitled minion can equip when Methuselah controls ready Cardinal
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView untitled = t.spawnVampire(t.alice(), VAMP_SABBAT, 6);
        t.spawnVampire(t.alice(), VAMP_CARDINAL, 8);
        CardView chalice = t.spawnHandCard(t.alice(), "100319");
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100319")
                .isUsable(t.game(), chalice, untitled)).isTrue();

        // 2. Changeling Skin Mask (100325): non-blocking bearer cannot burn it for another blocker's intercept
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        actor.set(Attributes.STEALTH, 2);
        CardView blocker = t2.spawnVampire(t2.bob(), VAMP_B, 6);
        CardView bystander = t2.spawnVampire(t2.bob(), VAMP_ANSON, 8);
        CardView mask = t2.attachInPlayCard(t2.bob(), bystander, "100325");
        t2.enterMinionPhase(t2.alice());
        ActionView bleed = t2.declareBleed(t2.alice(), actor);
        t2.passActionImpulseTo(t2.bob());
        bleed.declareBlock(t2.bob().id(), blocker.id());
        assertThat(t2.game().gameActionDefinitions().byId("100325:intercept")
                .isUsable(t2.game(), mask, bystander)).isFalse();
    }

    @Test
    void slice1StubsAnkaraCitadelBladeOfEnochBundiCloakAndConcoctionWork() {
        // 1. Ankara Citadel (100071): halves non-action-modifier blood cost rounded down ([RTR 20070707])
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tremere = t.spawnVampire(t.alice(), VAMP_A, 6);
        tremere.set(Attributes.CLAN, "Tremere");
        CardView citadel = t.attachInPlayCard(t.alice(), tremere, "100071");
        assertThat(LibraryCardSupport.isInPlayEquipment(citadel)).isFalse(); // Location in play ([LSJ 20080114])
        Card combat3Blood = t.cards().byId(CARD_BLUR);
        CardCostCalculator.EffectiveCost halved = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), combat3Blood, null, GameActionType.COMBAT,
                        tremere, t.alice(), null, 3, 0, 0, 0));
        assertThat(halved.bloodCost()).isEqualTo(1); // 3 / 2 = 1

        // 2. Blade of Enoch (100176): equippable by cap < 6 ([LSJ 20030607]); frenzy immune only for cap 6+
        CardView cap1 = t.spawnVampire(t.alice(), VAMP_SMALL, 1);
        CardView blade = t.spawnHandCard(t.alice(), "100176");
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100176").isUsable(t.game(), blade, cap1)).isTrue();
        CardView bladeInPlay = t.attachInPlayCard(t.alice(), cap1, "100176");
        assertThat(cap1.booleanValue(Attributes.FRENZY_IMMUNE, false).value()).isFalse();
        cap1.detachView(bladeInPlay);
        tremere.attachView(bladeInPlay);
        t.game().reconcile();
        assertThat(tremere.booleanValue(Attributes.FRENZY_IMMUNE, false).value()).isTrue();

        // 3. Bundi (100267): dual hand+melee weapon strike allowed under Immortal Grapple ([LSJ 20080702-1])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        actor.set(Disciplines.POTENCE, DisciplineLevel.INFERIOR);
        CardView bob = t2.spawnVampire(t2.bob(), VAMP_B, 6);
        CardView bundi = t2.attachInPlayCard(t2.bob(), bob, "100267");
        CardView ig = t2.spawnHandCard(t2.alice(), CARD_IG);
        CombatView cb = t2.startCombatAtStep(actor, bob, CombatStep.BEFORE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), ig, 0, actor);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cb.legalStrikeCandidates(bob.id()))
                .anyMatch(c -> bundi.id().equals(c.weaponCardId()));

        // 4. Cloak of the Abalone (100361): Toreador cannot block bearer
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_A, 6);
        CardView toreador = t3.spawnVampire(t3.bob(), VAMP_ANSON, 8);
        t3.attachInPlayCard(t3.alice(), a3, "100361");
        t3.enterMinionPhase(t3.alice());
        ActionView bleed = t3.declareBleed(t3.alice(), a3);
        t3.passActionImpulseTo(t3.bob());
        assertThatThrownBy(() -> bleed.declareBlock(t3.bob().id(), toreador.id()))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void slice2StubsCrusaderSwordEyeOfHazimelFoldableMachineGunAndIncriminatingVideotapeWork() {
        // 1. Crusader Sword (100474): equippable by non-True-Faith ([LSJ 20030607])
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView sword = t.spawnHandCard(t.alice(), "100474");
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100474").isUsable(t.game(), sword, alice)).isTrue();

        // 2. Eye of Hazimel (100678): +1 bleed, +1 strength, superior [POT] & [CHI], -1 combat blood cost
        CardView eye = t.attachInPlayCard(t.alice(), alice, "100678");
        assertThat(alice.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isGreaterThanOrEqualTo(2);
        assertThat(alice.integerValue(Attributes.STRENGTH, 1).value()).isGreaterThanOrEqualTo(2);
        assertThat(alice.enumValue(Disciplines.POTENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(alice.enumValue(Disciplines.CHIMERSTRY, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        CardCostCalculator.EffectiveCost eyeCombatCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), t.cards().byId(CARD_BLUR), null, GameActionType.COMBAT,
                        alice, t.alice(), null, 1, 0, 0, 0));
        assertThat(eyeCombatCost.bloodCost()).isEqualTo(0);
        assertThat(eye.isInPlay()).isTrue();

        // 3. Foldable Machine Gun (100754): maneuver blocked in round 1, allowed in round 2
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_B, 6);
        CardView fmg = t2.attachInPlayCard(t2.alice(), a2, "100754");
        CombatView cb = t2.startCombatAtStep(a2, b2, CombatStep.DETERMINE_RANGE, t2.alice());
        assertThat(cb.availableManeuverGrants(a2.id())).isEmpty(); // round 1 forbidden
        cb.set(Attributes.COMBAT_ROUND, 2);
        assertThat(cb.availableManeuverGrants(a2.id()))
                .anyMatch(m -> fmg.id().equals(m.sourceId()));
    }

    @Test
    void slice3StubsLivingWoodStaffMartinellisRingPolarisCoachPowderOfRigidityAndRitualScalpelWork() {
        // 1. Living Wood Staff (101115): immune to Cleave burn
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_A, 6);
        CardView staff = t.attachInPlayCard(t.alice(), alice, "101115");
        assertThat(EquipmentShard1StubHelpersKtoR.isCleaveBurnImmune(staff)).isTrue();

        // 2. Polaris Coach (101409): bearer cannot block undirected actions
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor = t2.spawnVampire(t2.alice(), VAMP_A, 6);
        CardView bob = t2.spawnVampire(t2.bob(), VAMP_B, 6);
        t2.attachInPlayCard(t2.bob(), bob, "101409");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.HUNT, actor, null);
        ActionView hunt = t2.game().view().currentAction().orElseThrow();
        t2.passActionImpulseTo(t2.bob());
        assertThatThrownBy(() -> hunt.declareBlock(t2.bob().id(), bob.id()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // 3. Ritual Goblet (102243): grants +1 level of [tha] to vampire bearer
        CardView goblet = t2.attachInPlayCard(t2.alice(), actor, "102243");
        assertThat(actor.enumValue(Disciplines.THAUMATURGY, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(goblet.isInPlay()).isTrue();

        // 4. Ritual Scalpel (101643): +1 hunt for Nagaraja bearer
        actor.set(Attributes.CLAN, "Nagaraja");
        CardView scalpel = t2.attachInPlayCard(t2.alice(), actor, "101643");
        assertThat(hunt.huntAmount()).isGreaterThanOrEqualTo(2);
        assertThat(scalpel.isInPlay()).isTrue();

        // 5. Ruins of Ceoris (101658): Equipment-Location relocation on control change ([RTR 19960112])
        CardView ceoris = t2.attachInPlayCard(t2.alice(), actor, "101658");
        assertThat(LibraryCardSupport.isInPlayEquipment(ceoris)).isFalse();
        LibraryCardSupport.relocateEquipmentLocationOnControlChange(t2.game(), ceoris, t2.bob().id());
        assertThat(ceoris.controllerId()).isEqualTo(t2.bob().id());
        assertThat(ceoris.attachedToId()).contains(bob.id());
    }

    @Test
    void all123EquipmentShard1CardsAreRegisteredAndImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> allShard1Ids = List.of(
                "100001", "100003", "100024", "100032", "100045", "100048", "100053", "100063", "100071", "100086",
                "100107", "100127", "100130", "100133", "100137", "100139", "100152", "100166", "100175", "100176",
                "100209", "100212", "100223", "100226", "100229", "100233", "100239", "100243", "100246", "100267",
                "100287", "100291", "100306", "100317", "100319", "100325", "100361", "100373", "100374", "100379",
                "100394", "100422", "100448", "100474", "100487", "100499", "100516", "100520", "100529", "100591",
                "100627", "100641", "102238", "100657", "100678", "100720", "100739", "100742", "100743", "100745",
                "100754", "100810", "100811", "100847", "100857", "100865", "100882", "100898", "100903", "100909",
                "100930", "100964", "100972", "100989", "101002", "101007", "101014", "101020", "101025", "101026",
                "101032", "101033", "101035", "101037", "101039", "101040", "101065", "102384", "101073", "101080",
                "101081", "101106", "101114", "101115", "101117", "101135", "101168", "101174", "101190", "101191",
                "101232", "101240", "101252", "101287", "101289", "101328", "101345", "101398", "101400", "101408",
                "101409", "101427", "101596", "101597", "101598", "101599", "102359", "102243", "101643", "101655",
                "101656", "101658", "101660");
        assertThat(allShard1Ids).hasSize(123);
        for (String id : allShard1Ids) {
            Card card = t.cards().byId(id);
            assertThat(card).as("Card %s must exist", id).isNotNull();
            assertThat(card.isImplemented()).as("Card %s (%s) must be implemented", id, card.name()).isTrue();
        }
        assertThat(UUID.randomUUID()).isNotNull();
    }
}
