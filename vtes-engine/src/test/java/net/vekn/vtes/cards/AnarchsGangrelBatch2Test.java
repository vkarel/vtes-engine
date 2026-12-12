package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Anarchs Gangrel ({@code Anarchs:PG}) Batch 2 combat cards:
 * Bone Spur ({@code 100237}), Canine Horde ({@code 100290}),
 * Drawing Out the Beast ({@code 100585}), Form of the Ghost ({@code 100772}),
 * Scorpion Sting ({@code 101693}), Skin of Night ({@code 101790}),
 * and Superior Mettle ({@code 101905}).
 */
class AnarchsGangrelBatch2Test {

    private static final String BRUNHILDE = "200224"; // ANI FOR PRO (cap 8)
    private static final String FELICIA_MOSTROM = "200461"; // pre AUS CEL (cap 5)
    private static final String ALEISTER_CROWLEY = "200043"; // frenzyImmune

    @Test
    void allBatch2CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of("100237", "100290", "100585", "100772", "101693", "101790", "101905")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void boneSpurUpgradesHandDamageForRoundOrCombatIncludingAfterStrikesChosen() {
        // Inferior [pro]: playable after strikes chosen (in DAMAGE_RESOLUTION), expires after round
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice = t1.spawnVampire(t1.alice(), BRUNHILDE, 6);
        CardView bob = t1.spawnVampire(t1.bob(), FELICIA_MOSTROM, 5);
        CardView boneSpurInf = t1.spawnHandCard(t1.alice(), "100237");

        CombatView c1 = t1.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c1.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        // Play Bone Spur [pro] during DAMAGE_RESOLUTION -> upgrades pending hand damage to aggravated
        t1.playAction(t1.alice(), "100237", alice, boneSpurInf);
        assertThat(alice.blood()).isEqualTo(5);
        assertThat(c1.pendingDamagePackets().stream()
                .filter(p -> bob.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow().damageType()).isEqualTo(DamageType.AGGRAVATED);
        t1.finishCombat();
        assertThat(bob.region()).isEqualTo(Region.TORPOR);

        // Superior [PRO]: persists across rounds of the same combat
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), BRUNHILDE, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), FELICIA_MOSTROM, 5);
        CardView boneSpurSup = t2.spawnHandCard(t2.alice(), "100237");
        CardView ghostPress = t2.spawnHandCard(t2.alice(), "100772");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playAction(t2.alice(), "100237_2", alice2, boneSpurSup);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.DODGE);
        t2.advanceCombatTo(CombatStep.PRESS);
        t2.passCombatImpulseTo(t2.alice()).playAction(t2.alice(), "100772_2", alice2, ghostPress);
        t2.pressFromEffect(t2.alice(), "100772:sup", "press", PressDirection.CONTINUE);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Round 2: Bone Spur [PRO] still makes hand damage aggravated
        assertThat(c2.round()).isEqualTo(2);
        assertThat(c2.handStrikeDamageType(alice2.id())).isEqualTo(DamageType.AGGRAVATED);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.pendingDamagePackets().stream()
                .filter(p -> bob2.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow().damageType()).isEqualTo(DamageType.AGGRAVATED);
        t2.finishCombat();
        assertThat(bob2.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void canineHordeDeals1RDamageAtInferiorAndDestroysEquipmentWithFirstStrikeAtSuperior() {
        // Inferior [ani]: 1R damage works at LONG range
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), BRUNHILDE, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), FELICIA_MOSTROM, 5);
        CardView canineInf = t1.spawnHandCard(t1.alice(), "100290");

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.CHOOSE_STRIKES, t1.alice());
        c1.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t1.playAction(t1.alice(), "100290", alice1, canineInf);
        t1.chooseStrike(t1.bob(), StrikeKind.NONE);
        t1.finishCombat();
        assertThat(bob1.blood()).isEqualTo(4);

        // Superior [ANI]: unusable without equipment; with equipment destroys it with First Strike before it fires
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), BRUNHILDE, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), FELICIA_MOSTROM, 5);
        CardView canineSup = t2.spawnHandCard(t2.alice(), "100290");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        assertThat(t2.game().gameActionDefinitions().byId("100290_2")
                .isUsable(t2.game(), canineSup, alice2)).isFalse();

        CardView magnum = attachEquipment(t2, t2.bob(), bob2, "100001");
        c2.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(t2.game().gameActionDefinitions().byId("100290_2")
                .isUsable(t2.game(), canineSup, alice2)).isTrue();

        t2.playAction(t2.alice(), "100290_2", alice2, canineSup, Arg.of(Attributes.TARGET_CARD, magnum));
        t2.chooseWeaponStrike(t2.bob(), magnum, "100001:strike");
        t2.finishCombat();

        // Magnum burned during First Strike -> Bob's weapon strike fizzles and Alice takes 0 damage
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bob2.attachedViews()).doesNotContain(magnum);
        assertThat(alice2.blood()).isEqualTo(6);

        // Superior [ANI] vs DODGE: equipment is not destroyed
        CardTestHarness t3 = CardTestHarness.threePlayer();
        CardView alice3 = t3.spawnVampire(t3.alice(), BRUNHILDE, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), FELICIA_MOSTROM, 5);
        CardView canineSup3 = t3.spawnHandCard(t3.alice(), "100290");
        CardView magnum3 = attachEquipment(t3, t3.bob(), bob3, "100001");

        t3.startCombatAtStep(alice3, bob3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.playAction(t3.alice(), "100290_2", alice3, canineSup3, Arg.of(Attributes.TARGET_CARD, magnum3));
        t3.chooseStrike(t3.bob(), StrikeKind.DODGE);
        t3.finishCombat();
        assertThat(magnum3.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bob3.attachedViews()).contains(magnum3);
    }

    @Test
    void drawingOutTheBeastEnforcesRestrictionsFrenzyImmunityAllyExclusionAndPressStepDamage() {
        // Cannot be played against an ally or a frenzy-immune vampire
        CardTestHarness tNeg = CardTestHarness.threePlayer();
        CardView aliceNeg = tNeg.spawnVampire(tNeg.alice(), BRUNHILDE, 6);
        CardView warGhoul = tNeg.spawnAlly(tNeg.bob(), "102144", 3);
        CardView dotbNeg = tNeg.spawnHandCard(tNeg.alice(), "100585");
        tNeg.startCombatAtStep(aliceNeg, warGhoul, CombatStep.BEFORE_RANGE, tNeg.alice());
        assertThat(tNeg.game().gameActionDefinitions().byId("100585")
                .isUsable(tNeg.game(), dotbNeg, aliceNeg)).isFalse();
        assertThat(tNeg.game().gameActionDefinitions().byId("100585_2")
                .isUsable(tNeg.game(), dotbNeg, aliceNeg)).isFalse();
        tNeg.currentCombat().enterEndOfCombat();
        tNeg.finishCombat();

        CardView aleister = tNeg.spawnVampire(tNeg.bob(), ALEISTER_CROWLEY, 6);
        tNeg.startCombatAtStep(aliceNeg, aleister, CombatStep.BEFORE_RANGE, tNeg.alice());
        assertThat(tNeg.game().gameActionDefinitions().byId("100585")
                .isUsable(tNeg.game(), dotbNeg, aliceNeg)).isFalse();
        assertThat(tNeg.game().gameActionDefinitions().byId("100585_2")
                .isUsable(tNeg.game(), dotbNeg, aliceNeg)).isFalse();
        tNeg.currentCombat().enterEndOfCombat();
        tNeg.finishCombat();

        // Superior [ANI]: +1 strength, no long maneuver, no press to end, no equipment (weapons & armor),
        // only one per combat, and 1 unpreventable environmental damage during PRESS step
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), BRUNHILDE, 6);
        CardView bob = t.spawnVampire(t.bob(), FELICIA_MOSTROM, 5);
        CardView kevlar = attachEquipment(t, t.bob(), bob, "101040");
        CardView magnum = attachEquipment(t, t.bob(), bob, "100001");
        CardView dotb1 = t.spawnHandCard(t.alice(), "100585");
        CardView dotb2 = t.spawnHandCard(t.alice(), "100585");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "100585_2", alice, dotb1);

        // Cannot play a second Drawing Out the Beast in the same combat
        t.passCombatImpulseTo(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("100585")
                .isUsable(t.game(), dotb2, alice)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("100585_2")
                .isUsable(t.game(), dotb2, alice)).isFalse();

        // Check all combat modifiers on opposing vampire
        assertThat(combat.effectiveStrength(bob.id())).isEqualTo(2);
        assertThat(combat.isManeuverToLongForbidden(bob.id())).isTrue();
        assertThat(combat.isPressToEndForbidden(bob.id())).isTrue();
        assertThat(combat.isEquipmentForbidden(bob.id())).isTrue();

        // Bob cannot use Magnum at CHOOSE_STRIKES and cannot use Kevlar Vest at DAMAGE_RESOLUTION
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.bob(), magnum, "100001:strike"))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.availablePreventionGrants(bob.id())).isEmpty();
        assertThat(kevlar.isInPlay()).isTrue();
        t.advanceCombatTo(CombatStep.PRESS);

        // Alice took 2 damage (bob had +1 strength = 2) -> 6 - 2 = 4 blood
        // Bob took 1 strike damage + 1 unpreventable environmental press-step damage -> 5 - 1 - 1 = 3 blood
        assertThat(alice.blood()).isEqualTo(4);
        assertThat(bob.blood()).isEqualTo(3);
        t.finishCombat();

        // Superior [ANI] press-step damage does NOT happen if combat ends prematurely via Majesty (S:CE)
        CardTestHarness tSce = CardTestHarness.threePlayer();
        CardView aliceSce = tSce.spawnVampire(tSce.alice(), BRUNHILDE, 6);
        CardView bobSce = tSce.spawnVampire(tSce.bob(), FELICIA_MOSTROM, 5);
        CardView dotbSce = tSce.spawnHandCard(tSce.alice(), "100585");
        CardView majesty = tSce.spawnHandCard(tSce.bob(), "101144");

        tSce.startCombatAtStep(aliceSce, bobSce, CombatStep.BEFORE_RANGE, tSce.alice());
        tSce.playAction(tSce.alice(), "100585_2", aliceSce, dotbSce);
        tSce.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        tSce.chooseStrike(tSce.alice(), StrikeKind.HAND_STRIKE);
        tSce.playAction(tSce.bob(), "101144", bobSce, majesty);
        tSce.finishCombat();

        // Bob paid 1 blood for Majesty (5 -> 4), and did NOT take the press-step damage
        assertThat(bobSce.blood()).isEqualTo(4);
    }

    @Test
    void formOfTheGhostGrantsManeuverAtInferiorAndPressAtSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), BRUNHILDE, 6);
        CardView bob = t.spawnVampire(t.bob(), FELICIA_MOSTROM, 5);
        CardView ghostInf = t.spawnHandCard(t.alice(), "100772");
        CardView ghostSup = t.spawnHandCard(t.alice(), "100772");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DETERMINE_RANGE, t.alice());
        t.playAction(t.alice(), "100772", alice, ghostInf);
        t.maneuverFromCard(t.alice(), alice, "100772", "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);

        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "100772_2", alice, ghostSup);
        t.pressFromEffect(t.alice(), "100772:sup", "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void scorpionStingDealsBonusHandDamageInheritsAggravatedAndSuperiorIgnoresDodge() {
        // Inferior [ani]: +1 hand damage (2 total), avoided by DODGE, unusable at LONG
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), BRUNHILDE, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), FELICIA_MOSTROM, 5);
        CardView sting1 = t1.spawnHandCard(t1.alice(), "101693");

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.CHOOSE_STRIKES, t1.alice());
        c1.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(t1.game().gameActionDefinitions().byId("101693")
                .isUsable(t1.game(), sting1, alice1)).isFalse();
        c1.set(Attributes.COMBAT_RANGE, CombatRange.CLOSE);
        t1.playAction(t1.alice(), "101693", alice1, sting1);
        t1.chooseStrike(t1.bob(), StrikeKind.DODGE);
        t1.finishCombat();
        assertThat(bob1.blood()).isEqualTo(5);

        // Superior [ANI] + Bone Spur: +1 hand strike (2 total) inherits aggravated AND ignores DODGE
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), BRUNHILDE, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), FELICIA_MOSTROM, 5);
        CardView boneSpur = t2.spawnHandCard(t2.alice(), "100237");
        CardView stingSup = t2.spawnHandCard(t2.alice(), "101693");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.BEFORE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "100237", alice2, boneSpur);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.playAction(t2.alice(), "101693_2", alice2, stingSup);
        t2.chooseStrike(t2.bob(), StrikeKind.DODGE);

        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        var packet = c2.pendingDamagePackets().stream()
                .filter(p -> bob2.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow();
        assertThat(packet.initialAmount()).isEqualTo(2);
        assertThat(packet.damageType()).isEqualTo(DamageType.AGGRAVATED);
        t2.finishCombat();
        // 2 aggravated damage: 1st marks torpor, 2nd burns 1 blood (5 -> 4)
        assertThat(bob2.region()).isEqualTo(Region.TORPOR);
        assertThat(bob2.blood()).isEqualTo(4);
    }

    @Test
    void skinOfNightTreatsAggravatedAsNormalAndSuperiorAlsoPreventsOneDamage() {
        // Inferior [for]: treats 2 aggravated damage as normal (burns 2 blood, stays READY)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), BRUNHILDE, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), BRUNHILDE, 6);
        CardView boneSpur1 = t1.spawnHandCard(t1.alice(), "100237");
        CardView sting1 = t1.spawnHandCard(t1.alice(), "101693");
        CardView skinInf = t1.spawnHandCard(t1.bob(), "101790");

        t1.startCombatAtStep(alice1, bob1, CombatStep.BEFORE_STRIKES, t1.alice());
        t1.playAction(t1.alice(), "100237", alice1, boneSpur1);
        t1.playAction(t1.bob(), "101790", bob1, skinInf);
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.playAction(t1.alice(), "101693", alice1, sting1);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.finishCombat();

        assertThat(bob1.region()).isEqualTo(Region.READY);
        assertThat(bob1.blood()).isEqualTo(4);

        // Superior [FOR]: unusable without pending damage; prevents 1 AND treats remaining agg as normal
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), BRUNHILDE, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), BRUNHILDE, 6);
        CardView boneSpur2 = t2.spawnHandCard(t2.alice(), "100237");
        CardView sting2 = t2.spawnHandCard(t2.alice(), "101693");
        CardView skinSup = t2.spawnHandCard(t2.bob(), "101790");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.BEFORE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "100237", alice2, boneSpur2);
        assertThat(t2.game().gameActionDefinitions().byId("101790_2")
                .isUsable(t2.game(), skinSup, bob2)).isFalse();

        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.playAction(t2.alice(), "101693", alice2, sting2);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        t2.passCombatImpulseTo(t2.bob()).playAction(t2.bob(), "101790_2", bob2, skinSup);
        int packetId = c2.pendingDamagePackets().stream()
                .filter(p -> bob2.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow().packetId();
        UUID skinEffId = t2.findCombatEffectByCard(bob2, "101790").id();
        t2.preventDamage(t2.bob(), packetId, skinEffId, "prevent", 1);
        t2.finishCombat();

        // 2 agg - 1 prevented = 1 agg treated as normal -> burns 1 blood (6 -> 5) and stays READY
        assertThat(bob2.region()).isEqualTo(Region.READY);
        assertThat(bob2.blood()).isEqualTo(5);
    }

    @Test
    void superiorMettlePreventsAllStrikeDamageAndSuperiorAllowsPerRoundInitialStrikeBurn() {
        // Inferior [for]: unusable without opposing minion damage; prevents all minion strike damage (not environmental)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), BRUNHILDE, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), BRUNHILDE, 6);
        CardView carrion = t1.spawnHandCard(t1.alice(), "100301");
        CardView mettleInf = t1.spawnHandCard(t1.bob(), "101905");

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playAction(t1.alice(), "100301", alice1, carrion);
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.chooseStrike(t1.alice(), StrikeKind.DODGE);
        t1.chooseStrike(t1.bob(), StrikeKind.DODGE);
        // Only Carrion Crows environmental damage is pending -> Superior Mettle cannot be played
        assertThat(c1.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t1.game().gameActionDefinitions().byId("101905")
                .isUsable(t1.game(), mettleInf, bob1)).isFalse();
        t1.finishCombat();

        // Superior [FOR]: Round 1 prevents all from strike (1 blood card cost); Round 2 initial strike burns 1 blood
        // to prevent all, and does NOT apply to Round 2 additional strike (Blur)
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), FELICIA_MOSTROM, 5);
        alice2.set(Attributes.STRENGTH, 3);
        CardView bob2 = t2.spawnVampire(t2.bob(), BRUNHILDE, 6);
        CardView mettleSup = t2.spawnHandCard(t2.bob(), "101905");
        CardView ghostPress = t2.spawnHandCard(t2.bob(), "100772");
        CardView blur = t2.spawnHandCard(t2.alice(), "100227");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        // Play Superior Mettle [FOR] in Round 1: pays 1 blood (6 -> 5) and prevents all 3 damage
        t2.passCombatImpulseTo(t2.bob()).playAction(t2.bob(), "101905_2", bob2, mettleSup);
        assertThat(bob2.blood()).isEqualTo(5);
        int r1PacketId = c2.pendingDamagePackets().stream()
                .filter(p -> bob2.id().equals(p.targetMinionId()) && p.sourceKind() == DamageSourceKind.MINION)
                .findFirst().orElseThrow().packetId();
        CombatEffectView r1StrikeEff = c2.attachedEffects().stream()
                .filter(e -> "101905:sup".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t2.preventDamage(t2.bob(), r1PacketId, r1StrikeEff.id(), "prevent_all", 3);

        // Press to continue into Round 2
        t2.advanceCombatTo(CombatStep.PRESS);
        t2.passCombatImpulseTo(t2.bob()).playAction(t2.bob(), "100772_2", bob2, ghostPress);
        t2.pressFromEffect(t2.bob(), "100772:sup", "press", PressDirection.CONTINUE);

        // Round 2: both strike initially, then Alice plays Blur in GAIN_ADDITIONAL_STRIKE for 1 additional strike
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(c2.strikePass()).isZero();

        // Ongoing Superior Mettle grant burns 1 blood directly (5 -> 4) to prevent all 3 damage from initial strike
        int r2InitPacketId = c2.pendingDamagePackets().stream()
                .filter(p -> bob2.id().equals(p.targetMinionId()) && p.sourceKind() == DamageSourceKind.MINION)
                .findFirst().orElseThrow().packetId();
        CombatEffectView ongoingEff = c2.attachedEffects().stream()
                .filter(e -> "101905:sup_ongoing".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t2.preventDamage(t2.bob(), r2InitPacketId, ongoingEff.id(), "prevent_initial", 3);
        assertThat(bob2.blood()).isEqualTo(4);

        // Gain additional strike in GAIN_ADDITIONAL_STRIKE via Blur
        t2.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t2.passCombatImpulseTo(t2.alice()).playAction(t2.alice(), "100227", alice2, blur);

        // Round 2 additional strike (strikePass == 1): prevent_initial is NOT available
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(c2.strikePass()).isEqualTo(1);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(c2.availablePreventionGrants(bob2.id())).isEmpty();
        t2.finishCombat();

        // Bob mends 3 damage from the unprevented additional strike (4 -> 1 blood)
        assertThat(bob2.blood()).isEqualTo(1);
        assertThat(bob2.region()).isEqualTo(Region.READY);
    }

    private static CardView attachEquipment(
            CardTestHarness t, net.vekn.vtes.views.PlayerView owner, CardView host, String cardId) {
        CardView equip = t.spawnInPlayCard(owner, cardId);
        host.attachView(equip);
        host.reconcile();
        return equip;
    }
}
