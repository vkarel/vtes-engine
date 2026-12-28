package net.vekn.vtes.combat;

import net.vekn.vtes.cards.CardTestHarness;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientPreventionOption;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression tests for multi-source damage prevention carry-over within a single
 * {@link CombatStep#DAMAGE_RESOLUTION} step, live {@link ClientPreventionOption#maxAmount()}
 * projection, and proper step-end expiration of unused single-use and blood-paid prevention.
 */
class DamagePreventionCarryOverTest {

    private static final String VAMP_FOR_SUP = "201529";           // Alexa Draper (cap 8)
    private static final String VAMP_DMITRI = "200350";            // Dmitri Borodin (bloodCost=1, ONCE_PER_COMBAT)
    private static final String VAMP_SALUBRI = "201529";           // Configured as Salubri with [for]
    private static final String CARD_SKIN_OF_ROCK = "101791";      // [for] prevent 1; [FOR] prevent 2
    private static final String CARD_TOUCH_OF_VALEREN = "102262";  // [for] prevent all opposing minion damage (SINGLE_USE, ROUND)
    private static final String CARD_BLOOD_TEARS = "100212";       // Burn to prevent 2 (SINGLE_USE, COMBAT)
    private static final String CARD_KEVLAR_VEST = "101040";       // Prevent 2 gun dmg / combat (ONCE_PER_COMBAT)
    private static final String CARD_KPIST = "101065";             // 1R gun

    private static List<ClientPreventionOption> projectedPreventions(CardTestHarness t, PlayerView viewer) {
        ClientGameUpdate update = ClientStateSerializer.create().project(t.game(), viewer.id());
        assertThat(update.prompts()).isNotNull();
        assertThat(update.prompts().combatPrompt()).isNotNull();
        return update.prompts().combatPrompt().preventionOptions();
    }

    @Test
    void skinOfRockCarriesOverUnusedAmountAcrossSourcesAndProjectsLiveRemainingMaxAmount() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_FOR_SUP, 6);
        alice.set(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR.name());
        CardView bob = t.spawnVampire(t.bob(), VAMP_FOR_SUP, 6);
        CardView skinSup = t.spawnHandCard(t.alice(), CARD_SKIN_OF_ROCK);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int pktCrows = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pktCrows).targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.CARD).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        int pktStrike = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pktStrike).targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());

        // Play Skin of Rock [FOR] (prevent 2)
        t.playAction(t.alice(), "101791_2", alice, skinSup);
        t.passCombatImpulseTo(t.alice());
        UUID effId = t.findCombatEffectByCard(alice, CARD_SKIN_OF_ROCK).id();

        // Client projection initially shows maxAmount = 2 across both packets
        ClientPreventionOption before = projectedPreventions(t, t.alice()).stream()
                .filter(o -> effId.equals(o.sourceId()))
                .findFirst().orElseThrow();
        assertThat(before.maxAmount()).isEqualTo(2);
        assertThat(before.targetPacketIds()).containsExactlyInAnyOrder(pktCrows, pktStrike);

        // Prevent 1 damage from Carrion Crows (packet #0)
        t.preventDamage(t.alice(), pktCrows, effId, "prevent", 1);
        t.passCombatImpulseTo(t.alice());

        // Client projection MUST now show live remaining maxAmount = 1 (not stale spec.amount() = 2!)
        ClientPreventionOption afterFirst = projectedPreventions(t, t.alice()).stream()
                .filter(o -> effId.equals(o.sourceId()))
                .findFirst().orElseThrow();
        assertThat(afterFirst.maxAmount()).isEqualTo(1);
        assertThat(afterFirst.targetPacketIds()).containsExactly(pktStrike);

        // Apply remaining 1 prevention to the 2-damage strike packet
        t.preventDamage(t.alice(), pktStrike, effId, "prevent", 1);
        t.passCombatStep();

        // Alice took only 1 total damage (6 -> 5), and Skin of Rock is exhausted
        assertThat(alice.blood()).isEqualTo(5);
        assertThat(combat.attachedEffects()).noneMatch(e -> e.id().equals(effId));
    }

    @Test
    void singleUsePreventAllCarriesOverInSameStepAndExpiresWhenStepCompletes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView salubri = t.spawnVampire(t.alice(), VAMP_SALUBRI, 6);
        salubri.set(Attributes.CLAN, Clan.SALUBRI.displayName());
        salubri.set(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR.name());
        CardView bob = t.spawnVampire(t.bob(), VAMP_FOR_SUP, 6);
        CardView touch = t.spawnHandCard(t.alice(), CARD_TOUCH_OF_VALEREN);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(salubri, bob, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int pkt1 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt1).targetMinionId(salubri.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        int pkt2 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt2).targetMinionId(salubri.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.AGGRAVATED).initialAmount(1).build());

        // Play Touch of Valeren [for] combat mode (SINGLE_USE, ROUND, Integer.MAX_VALUE)
        t.playCardAction(t.alice(), touch, 1, salubri);
        t.passCombatImpulseTo(t.alice());
        UUID effId = t.findCombatEffectByCard(salubri, CARD_TOUCH_OF_VALEREN).id();

        // Prevent packet #1 (2 normal damage) -> SINGLE_USE Integer.MAX_VALUE must stay active for packet #2!
        t.preventDamage(t.alice(), pkt1, effId, "prevent", 2);
        t.passCombatImpulseTo(t.alice());
        assertThat(combat.availablePreventionGrants(salubri.id()))
                .anySatisfy(g -> {
                    assertThat(g.sourceId()).isEqualTo(effId);
                    assertThat(g.targetPacketIds()).containsExactly(pkt2);
                });

        // Prevent packet #2 (1 agg damage) -> step completes cleanly
        t.preventDamage(t.alice(), pkt2, effId, "prevent", 1);
        assertThat(salubri.blood()).isEqualTo(5); // Paid 1 blood for Touch of Valeren, prevented all 3 damage

        // A later DAMAGE_RESOLUTION step in the SAME round must NOT still have Touch of Valeren available!
        int laterPkt = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(laterPkt).targetMinionId(salubri.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.setImpulsePlayer(t.alice().id());
        assertThat(combat.availablePreventionGrants(salubri.id()))
                .noneMatch(g -> effId.equals(g.sourceId()));
    }

    @Test
    void bloodTearsOfKephranSplitsWithinSameStepButUnusedRemainderExpiresWhenStepEnds() {
        // Part A: splits across 2 packets in the SAME DAMAGE_RESOLUTION step
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_FOR_SUP, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_FOR_SUP, 6);
        CardView tears = t.attachInPlayCard(t.alice(), alice, CARD_BLOOD_TEARS);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int pkt1 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt1).targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.CARD).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        int pkt2 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt2).targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());

        var g1 = combat.availablePreventionGrants(alice.id()).stream()
                .filter(g -> g.spec().grantId().equals(CARD_BLOOD_TEARS + ":prevent"))
                .findFirst().orElseThrow();
        assertThat(g1.remainingAmount()).isEqualTo(2);

        t.preventDamage(t.alice(), pkt1, g1.sourceId(), g1.spec().grantId(), 1);
        assertThat(tears.region()).isEqualTo(Region.ASH_HEAP);
        t.passCombatImpulseTo(t.alice());

        // Remaining 1 point still available in THIS same DAMAGE_RESOLUTION step with live maxAmount = 1
        ClientPreventionOption afterOne = projectedPreventions(t, t.alice()).stream()
                .filter(o -> g1.sourceId().equals(o.sourceId()))
                .findFirst().orElseThrow();
        assertThat(afterOne.maxAmount()).isEqualTo(1);
        t.preventDamage(t.alice(), pkt2, g1.sourceId(), g1.spec().grantId(), 1);
        t.passCombatStep();
        assertThat(alice.blood()).isEqualTo(5); // 3 incoming - 2 prevented = 1 taken

        // Part B: unused 2nd point does NOT leak into a subsequent DAMAGE_RESOLUTION step!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_FOR_SUP, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_FOR_SUP, 6);
        t2.attachInPlayCard(t2.alice(), a2, CARD_BLOOD_TEARS);
        t2.game().reconcile();

        CombatView c2 = t2.startCombatAtStep(a2, b2, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        int step1Pkt = c2.nextDamageSequence();
        c2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(step1Pkt).targetMinionId(a2.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(b2.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        var gStep1 = c2.availablePreventionGrants(a2.id()).stream()
                .filter(g -> g.spec().grantId().equals(CARD_BLOOD_TEARS + ":prevent"))
                .findFirst().orElseThrow();
        t2.preventDamage(t2.alice(), step1Pkt, gStep1.sourceId(), gStep1.spec().grantId(), 1);
        // Step 1 completed -> unused 2nd point expired!

        int step2Pkt = c2.nextDamageSequence();
        c2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(step2Pkt).targetMinionId(a2.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(b2.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        c2.setStep(CombatStep.DAMAGE_RESOLUTION);
        c2.setImpulsePlayer(t2.alice().id());
        assertThat(c2.availablePreventionGrants(a2.id()))
                .noneMatch(g -> gStep1.sourceId().equals(g.sourceId()));
    }

    @Test
    void paidBloodCostMultiPointPreventionCarriesOverWithoutDoublePayAndExpiresOncePerCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dmitri = t.spawnVampire(t.alice(), VAMP_DMITRI, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_FOR_SUP, 6);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(dmitri, bob, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int pkt1 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt1).targetMinionId(dmitri.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        int pkt2 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt2).targetMinionId(dmitri.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.AGGRAVATED).initialAmount(1).build());

        var g = combat.availablePreventionGrants(dmitri.id()).stream()
                .filter(opt -> opt.spec().grantId().equals("200350:prevent_all"))
                .findFirst().orElseThrow();

        // Prevent packet #1 (pays 1 blood once)
        t.preventDamage(t.alice(), pkt1, g.sourceId(), g.spec().grantId(), 2);
        assertThat(dmitri.blood()).isEqualTo(5);
        t.passCombatImpulseTo(t.alice());

        // Still available for packet #2 in the SAME DAMAGE_RESOLUTION step without paying blood again
        ClientPreventionOption opt2 = projectedPreventions(t, t.alice()).stream()
                .filter(o -> g.sourceId().equals(o.sourceId()))
                .findFirst().orElseThrow();
        assertThat(opt2.maxAmount()).isEqualTo(97);
        t.preventDamage(t.alice(), pkt2, g.sourceId(), g.spec().grantId(), 1);
        assertThat(dmitri.blood()).isEqualTo(5); // No second blood charged!

        // Round 2: Dmitri's ONCE_PER_COMBAT prevention must be exhausted (not only round-used!)
        combat.clearRoundTrackers();
        combat.set(Attributes.COMBAT_ROUND, 2);
        int round2Pkt = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(round2Pkt).targetMinionId(dmitri.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.setImpulsePlayer(t.alice().id());
        assertThat(combat.availablePreventionGrants(dmitri.id()))
                .noneMatch(opt -> opt.spec().grantId().equals("200350:prevent_all"));
    }

    @Test
    void kevlarVestPerCombatPoolStillSplitsAcrossStrikesAndProjectsLiveRemainingAmount() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_FOR_SUP, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_FOR_SUP, 6);
        CardView kpist = t.attachInPlayCard(t.alice(), alice, CARD_KPIST);
        t.attachInPlayCard(t.bob(), bob, CARD_KEVLAR_VEST);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DAMAGE_RESOLUTION, t.bob());
        int pkt1 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt1).targetMinionId(bob.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(alice.id())
                .sourceCardId(CARD_KPIST).weaponEntityId(kpist.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());

        ClientPreventionOption opt1 = projectedPreventions(t, t.bob()).stream()
                .filter(o -> "gun".equals(o.grantId()))
                .findFirst().orElseThrow();
        assertThat(opt1.maxAmount()).isEqualTo(2);
        t.preventDamage(t.bob(), pkt1, opt1.sourceId(), "gun", 1);

        // Next strike in same combat: Kevlar Vest still has 1 remaining gun-prevention budget!
        int pkt2 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt2).targetMinionId(bob.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(alice.id())
                .sourceCardId(CARD_KPIST).weaponEntityId(kpist.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.setImpulsePlayer(t.bob().id());

        ClientPreventionOption opt2 = projectedPreventions(t, t.bob()).stream()
                .filter(o -> "gun".equals(o.grantId()))
                .findFirst().orElseThrow();
        assertThat(opt2.maxAmount()).isEqualTo(1);
        t.preventDamage(t.bob(), pkt2, opt2.sourceId(), "gun", 1);
        t.passCombatStep();
        assertThat(bob.blood()).isEqualTo(5); // 1+2 gun dmg - 2 Kevlar Vest = 1 taken
    }

    @Test
    void opikunCarriesOverUnusedSecondPointAcrossMultiplePacketsInSameStep() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView opikun = t.spawnVampire(t.alice(), "201680", 4);
        CardView defender = t.spawnVampire(t.alice(), VAMP_FOR_SUP, 6);
        CardView bob = t.spawnVampire(t.bob(), VAMP_FOR_SUP, 6);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(defender, bob, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int pkt1 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt1).targetMinionId(defender.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        int pkt2 = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt2).targetMinionId(defender.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());

        t.playAction(t.alice(), "201680:prevent_damage", t.alice(), opikun);
        assertThat(opikun.blood()).isEqualTo(3);
        assertThat(defender.blood()).isEqualTo(6); // Both 1-damage packets prevented!
    }
}
