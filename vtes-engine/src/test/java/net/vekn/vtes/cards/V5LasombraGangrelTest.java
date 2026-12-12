package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Integration tests for Batch V5LG (completing V5 Lasombra and V5 Gangrel preconstructed decks):
 * 101430 Power Structure, 100145 Bear's Skin, 100356 Claws of the Dead, 102225 Form of the Wolf.
 */
class V5LasombraGangrelTest {

    @Test
    void powerStructureEntersPlayAndGrantsEachControlledLasombraOneVoteInPolling() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView lasombra1 = t.spawnVampire(t.alice(), "201800", 6);
        lasombra1.set(Attributes.CLAN, "Lasombra");
        CardView lasombra2 = t.spawnVampire(t.alice(), "201803", 5);
        lasombra2.set(Attributes.CLAN, "Lasombra");
        CardView nonLasombra = t.spawnVampire(t.alice(), "201803", 5);
        CardView ps = t.spawnHandCard(t.alice(), "101430");

        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), ps);
        assertThat(ps.isInPlay()).isTrue();

        // Call a political action (Expulsion, requires Prince/Primogen) and advance to POLLING
        lasombra1.set(Attributes.TITLE, "PRINCE");
        CardView expulsion = t.spawnHandCard(t.alice(), "102276");
        t.enterMinionPhase(t.alice())
                .playAction(t.alice(), "102276", lasombra1, expulsion)
                .passAllActionImpulse()
                .provideArg(t.alice(), Attributes.TARGET_MINIONS, lasombra2);

        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        int l1Before = ref.availableVotesForMinion(lasombra1);
        int l2Before = ref.availableVotesForMinion(lasombra2);
        int nonBefore = ref.availableVotesForMinion(nonLasombra);

        t.playAction(t.alice(), "101430:use", t.alice(), ps);

        assertThat(ps.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.availableVotesForMinion(lasombra1)).isEqualTo(l1Before + 1);
        assertThat(ref.availableVotesForMinion(lasombra2)).isEqualTo(l2Before + 1);
        assertThat(ref.availableVotesForMinion(nonLasombra)).isEqualTo(nonBefore);
    }

    @Test
    void bearsSkinGrantsStrengthAndDamagePreventionAndIsOncePerCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 6);
        actor.set(Disciplines.ANIMALISM, "SUPERIOR");
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView skin1 = t.spawnHandCard(t.alice(), "100145");
        CardView skin2 = t.spawnHandCard(t.alice(), "100145");

        CombatView combat = t.bleedAndBlock(t.alice(), actor, t.bob(), opp);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        int baseStr = combat.effectiveStrength(actor.id());

        t.playAction(t.alice(), "100145_2", actor, skin1);

        assertThat(combat.effectiveStrength(actor.id())).isEqualTo(baseStr + 1);
        assertThat(combat.attachedEffects()).anyMatch(e -> !e.definition().preventionSpecs().isEmpty());

        // Second Bear's Skin cannot be played in the same combat
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "100145", actor, skin2))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void clawsOfTheDeadMakesHandStrikesAggravatedAndSuperiorGrantsManeuver() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 6);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView clawsInf = t.spawnHandCard(t.alice(), "100356");
        CardView clawsSup = t.spawnHandCard(t.alice(), "100356");

        CombatView combat = t.bleedAndBlock(t.alice(), actor, t.bob(), opp);

        // [pro] makes hand strikes aggravated (usable in BEFORE_RANGE); [PRO] grants maneuver in DETERMINE_RANGE
        t.playAction(t.alice(), "100356", actor, clawsInf);
        assertThat(combat.handStrikeDamageType(actor.id())).isEqualTo(DamageType.AGGRAVATED);
        assertThat(actor.blood()).isEqualTo(5);

        t.advanceCombatTo(CombatStep.DETERMINE_RANGE)
                .playAction(t.alice(), "100356_2", actor, clawsSup);
        assertThat(combat.attachedEffects()).anyMatch(e -> !e.definition().maneuverGrants().isEmpty());
        assertThat(actor.blood()).isEqualTo(4);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.DODGE);
        assertThat(combat.handStrikeDamageType(actor.id())).isEqualTo(DamageType.AGGRAVATED);

        // Also verify playing Claws [pro] during DAMAGE_RESOLUTION upgrades pending hand-strike damage to AGGRAVATED
        CardTestHarness tDmg = CardTestHarness.threePlayer();
        CardView a2 = tDmg.spawnVampire(tDmg.alice(), "201800", 6);
        a2.set(Disciplines.PROTEAN, "INFERIOR");
        CardView o2 = tDmg.spawnVampire(tDmg.bob(), "201803", 5);
        CardView clawsDmg = tDmg.spawnHandCard(tDmg.alice(), "100356");

        CombatView c2 = tDmg.bleedAndBlock(tDmg.alice(), a2, tDmg.bob(), o2);
        tDmg.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(tDmg.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(tDmg.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(c2.pendingDamagePackets())
                .anyMatch(p -> a2.id().equals(p.sourceEntityId()) && p.damageType() == DamageType.NORMAL);

        tDmg.passCombatImpulseTo(tDmg.alice()).playAction(tDmg.alice(), "100356", a2, clawsDmg);
        assertThat(c2.pendingDamagePackets())
                .anyMatch(p -> a2.id().equals(p.sourceEntityId()) && p.damageType() == DamageType.AGGRAVATED);
        assertThat(c2.pendingDamagePackets())
                .noneMatch(p -> a2.id().equals(p.sourceEntityId()) && p.damageType() == DamageType.NORMAL);
    }

    @Test
    void formOfTheWolfGrantsStrengthAndPressAtSuperiorAndIsOncePerCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 6);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView wolf1 = t.spawnHandCard(t.alice(), "102225");
        CardView wolf2 = t.spawnHandCard(t.alice(), "102225");

        CombatView combat = t.bleedAndBlock(t.alice(), actor, t.bob(), opp);
        int baseStr = combat.effectiveStrength(actor.id());

        t.playAction(t.alice(), "102225_2", actor, wolf1);
        assertThat(combat.effectiveStrength(actor.id())).isEqualTo(baseStr + 1);
        assertThat(combat.attachedEffects()).anyMatch(e -> !e.definition().pressGrants().isEmpty());

        assertThatThrownBy(() -> t.chooseAction(t.alice(), "102225", actor, wolf2))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }
}
