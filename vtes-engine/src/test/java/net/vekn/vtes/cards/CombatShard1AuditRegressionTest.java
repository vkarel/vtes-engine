package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Combat Shard 1 audit
 * ({@code CombatCardsAtoB.java}, 59 cards: Abandoning the Flesh through Burst of Sunlight),
 * covering all systemic combat engine fixes, representative card defect fixes, and both newly
 * implemented full stubs ({@code Blood of the Cobra [QUI]} and {@code Brother's Blood [san]/[SAN]}).
 */
class CombatShard1AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ABID = "200007";             // Banu Haqim 7 AUS CEL OBF QUI
    private static final String VAMP_ADELAIDE = "200012";         // Malkavian 4
    private static final String VAMP_ALICIA = "200054";           // Malkavian anti 9 AUS DEM OBF POT PRE
    private static final String VAMP_AIMERY = "200027";           // Ventrue anti 7 AUS DOM FOR ani pot
    private static final String VAMP_ADONAI = "200014";           // Salubri anti 7 AUS VAL for
    private static final String VAMP_BLANCHE = "200206";          // Salubri 6 FOR OBE aus
    private static final String VAMP_ADHIAMBO = "200013";         // Tzimisce 6 ANI VIC pot
    private static final String VAMP_ALEXIS = "200050";           // Ravnos 8 CEL CHI OBF PRO for
    private static final String VAMP_THE_BARON = "200167";        // Samedi 9 FOR NEC OBF THN dom
    private static final String VAMP_ANARCH_APPOLONIUS = "200126"; // Brujah 10 Anarch CEL POT PRE
    private static final String VAMP_ABIKU = "200008";            // Laibon 6
    private static final String VAMP_BB_ILSE = "200628";          // Blood Brother G2 6 Torrance POT SAN for pro
    private static final String VAMP_BB_KARL = "200755";          // Blood Brother G2 5 Torrance SAN pot
    private static final String VAMP_BB_BARRY = "200170";         // Blood Brother G2 5 different circle
    private static final String IMBUED_BEATRICE = "200181";       // Imbued 3

    // Verified library cards
    private static final String CARD_BASEBALL_BAT = "100137";     // Baseball Bat (melee weapon)
    private static final String CARD_BANG_NAKH = "100130";        // Bang Nakh (melee weapon)
    private static final String CARD_RAVEN_SPY = "101550";        // Raven Spy (retainer)
    private static final String CARD_AUSPEX = "100114";           // Auspex (Discipline master)
    private static final String CARD_DOMINATE = "100572";         // Dominate (Discipline master)
    private static final String CARD_IMMORTAL_GRAPPLE = "100959"; // Immortal Grapple
    private static final String CARD_TELEPATHIC_TRACK = "101950"; // Telepathic Tracking
    private static final String CARD_UNDEAD_PERSIST = "102060";   // Undead Persistence
    private static final String CARD_VASCULAR_EXPL = "102091";      // Vascular Explosion ([qui] non-ranged strike, 1 blood -> 3 unprev)
    private static final String CARD_TASTE_OF_DEATH = "101944";   // Taste of Death ([qui] ranged strike, 1 blood)
    private static final String CARD_SCORPIONS_TOUCH = "101694";  // Scorpion's Touch ([qui] hand/melee strike)
    private static final String CARD_TERROR_FRENZY = "101960";    // Terror Frenzy (Frenzy combat card)
    private static final String CARD_BLUR = "100227";             // Blur ([cel] additional strikes)

    private static void passCancelPriority(CardTestHarness t, PlayerView player) {
        if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                && t.game().view().priorityPlayerId().map(player.id()::equals).orElse(false)) {
            t.game().queue().push(Events.passCancelPriority(player.id()));
            t.game().handleAllEvents();
        }
    }

    // ==================== STUB 1: BLOOD OF THE COBRA (100205) ====================

    @Test
    void bloodOfTheCobraInferiorIsMinionRangedAndSuperiorPlaysQuietusStrikeAtLongRange() {
        // 1. [qui] deals 1R with DamageSourceKind.MINION
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView abid = t1.spawnVampire(t1.alice(), VAMP_ABID, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 4);
        CardView cobra = t1.spawnHandCard(t1.alice(), "100205");
        CombatView cb1 = t1.startCombatAtStep(abid, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        cb1.setRange(CombatRange.LONG);
        t1.playCardAction(t1.alice(), cobra, 0, abid);
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.NONE);
        assertThat(cb1.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb1.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp.id());
                    assertThat(p.sourceKind()).isEqualTo(DamageSourceKind.MINION);
                    assertThat(p.initialAmount()).isEqualTo(1);
                });

        // 2. [QUI] plays a non-ranged Quietus strike card (Vascular Explosion, 102091 -> 3 unpreventable) at LONG range
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abid2 = t2.spawnVampire(t2.alice(), VAMP_ABID, 6);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 4);
        CardView cobra2 = t2.spawnHandCard(t2.alice(), "100205");
        CardView vasc = t2.spawnHandCard(t2.alice(), CARD_VASCULAR_EXPL);
        CombatView cb2 = t2.startCombatAtStep(abid2, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        cb2.setRange(CombatRange.LONG);
        t2.playCardAction(t2.alice(), cobra2, 1, abid2, Arg.of(Attributes.TARGET_CARD, vasc.id()));
        // Vascular Explosion moved to Ash Heap
        assertThat(vasc.region()).isEqualTo(Region.ASH_HEAP);

        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.NONE);
        assertThat(cb2.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp2.id());
                    assertThat(p.unpreventable()).isTrue();
                    assertThat(p.initialAmount()).isEqualTo(3);
                    assertThat(p.fromHandStrike()).isFalse();
                });

        // 3. [RTR 20010711]: Scorpion's Touch (hand strike) via [QUI] at CLOSE range strips fromHandStrike
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView abid3 = t3.spawnVampire(t3.alice(), VAMP_ABID, 6);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_ADELAIDE, 4);
        CardView cobra3 = t3.spawnHandCard(t3.alice(), "100205");
        CardView scorp = t3.spawnHandCard(t3.alice(), CARD_SCORPIONS_TOUCH);
        CombatView cb3 = t3.startCombatAtStep(abid3, opp3, CombatStep.CHOOSE_STRIKES, t3.alice());
        cb3.setRange(CombatRange.CLOSE);
        t3.playCardAction(t3.alice(), cobra3, 1, abid3, Arg.of(Attributes.TARGET_CARD, scorp.id()));
        t3.passCombatImpulseTo(t3.bob());
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb3.pendingDamagePackets().stream()
                .filter(p -> opp3.id().equals(p.targetMinionId()))
                .allMatch(p -> !p.fromHandStrike())).isTrue();
    }

    // ==================== STUB 2: BROTHER'S BLOOD (100257) ====================

    @Test
    void brothersBloodInferiorHealsNormalPreventsAggBurnAndBurnsOnCombatEndAndSuperiorPersists() {
        // 1. [san] playable BEFORE damage exists ([LSJ 20100527]), prevents aggravated destruction at 0 blood,
        //    rejects different circle ([LSJ 20020609]), and burns to Ash Heap on combat end
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ilse = t1.spawnVampire(t1.alice(), VAMP_BB_ILSE, 0);
        CardView karl = t1.spawnVampire(t1.alice(), VAMP_BB_KARL, 4);
        CardView barry = t1.spawnVampire(t1.alice(), VAMP_BB_BARRY, 4);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 4);
        CardView bb = t1.spawnHandCard(t1.alice(), "100257");
        CombatView cb1 = t1.startCombatAtStep(ilse, opp, CombatStep.BEFORE_RANGE, t1.alice());

        // Different circle cannot play Brother's Blood
        assertThat(t1.usableActions(bb, barry)).isEmpty();
        // Same circle CAN play in BEFORE_RANGE before any damage exists
        t1.playCardAction(t1.alice(), bb, 0, karl);
        assertThat(bb.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bb.attachedToId()).contains(karl.id());

        // Move to DAMAGE_RESOLUTION with 2 aggravated damage on 0-blood Ilse:
        // 1st agg sends to torpor; 2nd agg would burn Ilse at 0 blood, prevented by Karl burning 1 blood.
        cb1.setStep(CombatStep.DAMAGE_RESOLUTION);
        cb1.setImpulsePlayer(t1.alice().id());
        cb1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb1.nextDamageSequence())
                .targetMinionId(ilse.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build());
        t1.playAction(t1.alice(), "100257:burn_blood", karl, bb, Arg.of(Attributes.BLOOD_TO_BURN, "1"));
        assertThat(karl.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t1.passCombatStep(); // Ilse survives aggravated damage -> pending TORPOR (not ASH_HEAP!)
        assertThat(cb1.pendingRegionChange(ilse.id()))
                .isPresent()
                .get()
                .extracting(net.vekn.vtes.effects.combat.PendingRegionChange::targetRegion)
                .isEqualTo(Region.TORPOR);
        // End combat: Ilse moves to TORPOR and [san] copy burns to Ash Heap
        t1.finishCombat();
        assertThat(ilse.region()).isEqualTo(Region.TORPOR);
        assertThat(bb.region()).isEqualTo(Region.ASH_HEAP);

        // 2. [SAN] stays attached permanently after combat and enforces max 1 per vampire
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ilse2 = t2.spawnVampire(t2.alice(), VAMP_BB_ILSE, 4);
        CardView karl2 = t2.spawnVampire(t2.alice(), VAMP_BB_KARL, 5);
        karl2.set(Disciplines.SANGUINUS, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 4);
        CardView bbSup = t2.spawnHandCard(t2.alice(), "100257");
        CardView bbSecond = t2.spawnHandCard(t2.alice(), "100257");
        t2.startCombatAtStep(ilse2, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), bbSup, 1, karl2);
        // Max 1 Brother's Blood per vampire
        assertThat(t2.usableActions(bbSecond, karl2)).isEmpty();
        t2.resolveHandStrikeCombat();
        assertThat(bbSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bbSup.attachedToId()).contains(karl2.id());

        // Still usable in a subsequent combat
        int ilseBloodBefore = ilse2.optionalInteger(Attributes.BLOOD, 0);
        CombatView cb3 = t2.startCombatAtStep(ilse2, opp2, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        cb3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb3.nextDamageSequence())
                .targetMinionId(ilse2.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        t2.playAction(t2.alice(), "100257:burn_blood", karl2, bbSup, Arg.of(Attributes.BLOOD_TO_BURN, "2"));
        assertThat(karl2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t2.passCombatStep();
        assertThat(ilse2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(ilseBloodBefore);
    }

    // ==================== SYSTEMIC FIX 1: ROUND STRIKE SINGLE-USE & RESOLVE_STRIKES ====================

    @Test
    void roundDurationStrikeCannotBeReusedOnAdditionalStrikeAndPreStrikeWindowWorks() {
        // 1. Aid from Bats (100029, ROUND duration with press) strike cannot be re-used on pass 1
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adhiambo = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 5);
        adhiambo.set(Disciplines.CELERITY, "SUPERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView blur = t1.spawnHandCard(t1.alice(), CARD_BLUR);
        CardView bats = t1.spawnHandCard(t1.alice(), "100029");
        CombatView cb1 = t1.startCombatAtStep(adhiambo, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), bats, 1, adhiambo); // [ANI] 1R + optional maneuver + optional press
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
        assertThat(cb1.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t1.playCardAction(t1.alice(), blur, 1, adhiambo); // [CEL] 2 additional strikes
        t1.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (pass 1)
        assertThat(cb1.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cb1.strikePass()).isEqualTo(1);
        // The Aid from Bats CombatEffectView strike must NOT be available again on pass 1
        assertThat(cb1.legalStrikeCandidates(adhiambo.id()))
                .noneMatch(c -> c.strikeDefinitionId() != null && c.strikeDefinitionId().startsWith("100029:"));

        // 2. Backstab (100124) playable by blocking vampire in RESOLVE_STRIKES dynamically grants First Strike
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView attacker = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 5);
        CardView blocker = t2.spawnVampire(t2.bob(), VAMP_ABID, 5); // has CEL
        CardView bat = t2.attachInPlayCard(t2.bob(), blocker, CARD_BASEBALL_BAT);
        CardView backstab = t2.spawnHandCard(t2.bob(), "100124");
        CombatView cb2 = t2.bleedAndBlock(t2.alice(), attacker, t2.bob(), blocker);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseWeaponStrike(t2.bob(), bat);
        // Combat pauses in RESOLVE_STRIKES because blocking Bob holds playable Backstab
        assertThat(cb2.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t2.playCardAction(t2.bob(), backstab, 0, blocker); // [cel] First Strike
        assertThat(cb2.declaredStrike(blocker.id())).isPresent();
        assertThat(cb2.declaredStrike(blocker.id()).get().firstStrike()).isTrue();

        // 3. Body Arsenal (100228) & Bone Spur (100237) are rejected in DAMAGE_RESOLUTION
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView adh3 = t3.spawnVampire(t3.alice(), VAMP_ADHIAMBO, 5);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_ADELAIDE, 5);
        CardView bodyArsenal = t3.spawnHandCard(t3.alice(), "100228");
        CardView boneSpur = t3.spawnHandCard(t3.alice(), "100237");
        t3.startCombatAtStep(adh3, opp3, CombatStep.DAMAGE_RESOLUTION, t3.alice());
        assertThat(t3.usableActions(bodyArsenal, adh3)).isEmpty();
        assertThat(t3.usableActions(boneSpur, adh3)).isEmpty();
    }

    // ==================== SYSTEMIC FIX 2: FORTITUDE UNPREVENTABLE, MULTI-PACKET PREVENTION & BLOODFORM ====================

    @Test
    void fortitudeUnpreventableBlocksArmorOfVitalityAndBloodformGrantsTrueNormalImmunity() {
        // 1. [LSJ 20050628]: Armor of Vitality (100089) cannot be played on fortitudeUnpreventable damage
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aimery = t1.spawnVampire(t1.alice(), VAMP_AIMERY, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView armor = t1.spawnHandCard(t1.alice(), "100089");
        CombatView cb1 = t1.startCombatAtStep(aimery, opp, CombatStep.DAMAGE_RESOLUTION, t1.alice());
        cb1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb1.nextDamageSequence())
                .targetMinionId(aimery.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .fortitudeUnpreventable(true)
                .build());
        assertThat(t1.usableActions(armor, aimery)).isEmpty();

        // 2. Armor of Vitality [FOR] burns opposing melee weapon ONLY when damage is actually prevented
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aimery2 = t2.spawnVampire(t2.alice(), VAMP_AIMERY, 5);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView oppBat = t2.attachInPlayCard(t2.bob(), opp2, CARD_BASEBALL_BAT);
        CardView armor2 = t2.spawnHandCard(t2.alice(), "100089");
        CombatView cb2 = t2.startCombatAtStep(aimery2, opp2, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        int pktId = cb2.nextDamageSequence();
        cb2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pktId)
                .targetMinionId(aimery2.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id())
                .sourceCardId(CARD_BASEBALL_BAT)
                .weaponEntityId(oppBat.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        t2.playCardAction(t2.alice(), armor2, 1, aimery2); // [FOR] prevent 2 + burn melee weapon on prevention
        // Not burned yet before PreventDamage is actually applied
        assertThat(oppBat.region()).isEqualTo(Region.IN_PLAY);
        CombatEffectView effectView = cb2.attachedEffects().stream()
                .filter(e -> e.definition().id().startsWith("100089:"))
                .findFirst().orElseThrow();
        String grantId = effectView.definition().preventionSpecs().getFirst().grantId();
        t2.preventDamage(t2.alice(), pktId, effectView.id(), grantId, 2);
        assertThat(oppBat.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Bloodform [VIC] (100219): true immunity to unpreventable normal damage, still takes aggravated
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView adh3 = t3.spawnVampire(t3.alice(), VAMP_ADHIAMBO, 5);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_ADELAIDE, 5);
        CardView bloodform = t3.spawnHandCard(t3.alice(), "100219");
        CombatView cb3 = t3.startCombatAtStep(adh3, opp3, CombatStep.BEFORE_RANGE, t3.alice());
        t3.playCardAction(t3.alice(), bloodform, 1, adh3); // [VIC] immune to non-aggravated this round
        cb3.setStep(CombatStep.DAMAGE_RESOLUTION);
        cb3.setImpulsePlayer(t3.alice().id());
        cb3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb3.nextDamageSequence())
                .targetMinionId(adh3.id())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(opp3.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .unpreventable(true)
                .build());
        cb3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb3.nextDamageSequence())
                .targetMinionId(adh3.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp3.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build());
        int bloodBefore = adh3.optionalInteger(Attributes.BLOOD, 0);
        t3.passCombatStep();
        // Normal 3 unpreventable ignored; 2 agg -> 1st marks torpor (0 blood), 2nd burns 1 blood
        assertThat(adh3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        t3.finishCombat();
        assertThat(adh3.region()).isEqualTo(Region.TORPOR);
    }

    // ==================== SYSTEMIC FIX 3: LIMITED ADDITIONAL STRIKES, BLIGHT & HIDDEN LURKER ====================

    @Test
    void acrobaticsAllowsDodgeWhenAdditionalStrikeUsedBlightCancelsQueuedAndRestrictionBlocksManeuverStrike() {
        // 1. Acrobatics [CEL] (100020) dodge remains usable even if limited additional strike was already used
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView alexis = t1.spawnVampire(t1.alice(), VAMP_ALEXIS, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView acro = t1.spawnHandCard(t1.alice(), "100020");
        CombatView cb1 = t1.startCombatAtStep(alexis, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        cb1.addLimitedAdditionalStrike(alexis.id());
        assertThat(t1.usableActions(acro, alexis)).isNotEmpty();

        // 2. Blight [NEC] (100187) cancels already-queued additional strikes
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baron = t2.spawnVampire(t2.alice(), VAMP_THE_BARON, 6);
        CardView alexis2 = t2.spawnVampire(t2.bob(), VAMP_ALEXIS, 6);
        CardView blight = t2.spawnHandCard(t2.alice(), "100187");
        CombatView cb2 = t2.startCombatAtStep(baron, alexis2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), blight, 1, baron); // [NEC] forbids additional strikes
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Simulate pre-queued additional strikes (e.g., from a permanent or earlier effect)
        cb2.addAdditionalStrikes(alexis2.id(), 2);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
        t2.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> must NOT enter pass 1 CHOOSE_STRIKES
        assertThat(cb2.step()).isNotEqualTo(CombatStep.CHOOSE_STRIKES);

        // 3. Strike restriction (e.g. Hidden Lurker) blocks DETERMINE_RANGE maneuver-strike cards (Aid from Bats)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView adh = t3.spawnVampire(t3.alice(), VAMP_ADHIAMBO, 5);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_ADELAIDE, 5);
        CardView bats = t3.spawnHandCard(t3.alice(), "100029");
        CombatView cb3 = t3.startCombatAtStep(adh, opp3, CombatStep.DETERMINE_RANGE, t3.alice());
        String igDefId = t3.game().cards().byId(CARD_IMMORTAL_GRAPPLE).gameActions(t3.game())
                .findFirst().orElseThrow()
                .combatEffectDefinition().orElseThrow().id();
        cb3.attachEffect(igDefId, adh.id(), null, CARD_IMMORTAL_GRAPPLE);
        assertThat(t3.usableActions(bats, adh)).isEmpty();
    }

    // ==================== SYSTEMIC FIX 4: WEAPON SUPPRESSION, SIMULTANEOUS RETAINERS & RANGE ====================

    @Test
    void weaponSuppressionRequiresHitRangeCannotOverwriteAndRetainerSnapshotWorks() {
        // 1. Blood Fury (100201) suppresses opposing weapon damage when it hits
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView appolonius = t1.spawnVampire(t1.alice(), VAMP_ANARCH_APPOLONIUS, 6);
        appolonius.set(Disciplines.THAUMATURGY, "INFERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView oppBat = t1.attachInPlayCard(t1.bob(), opp, CARD_BASEBALL_BAT);
        CardView bf = t1.spawnHandCard(t1.alice(), "100201");
        CombatView cb1 = t1.startCombatAtStep(appolonius, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), bf, 0, appolonius);
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseWeaponStrike(t1.bob(), oppBat);
        // Bob's melee weapon damage on Alice is suppressed!
        assertThat(cb1.pendingDamagePackets().stream()
                .filter(p -> appolonius.id().equals(p.targetMinionId()))
                .toList()).isEmpty();
        assertThat(cb1.pendingDamagePackets().stream()
                .filter(p -> opp.id().equals(p.targetMinionId()))
                .toList()).isNotEmpty();

        // 2. Brick by Brick [VIS] (100252) cannot be played to overwrite range already set this round
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView garg = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 5);
        garg.set(Disciplines.VISCERATIKA, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 5);
        CardView brick = t2.spawnHandCard(t2.alice(), "100252");
        CombatView cb2 = t2.startCombatAtStep(garg, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        // Before range is set, [VIS] set-range options are usable
        assertThat(t2.usableActions(brick, garg)).isNotEmpty();
        cb2.setRangeBeforeDetermine(opp2.id(), CombatRange.LONG, null);
        assertThat(cb2.range()).isEqualTo(CombatRange.LONG);
        // Once range is already set this round, [VIS] set-range options are blocked
        assertThat(t2.usableActions(brick, garg)).isEmpty();

        // 3. Bestial Vengeance (100153) [LSJ 20090616]: Laibon with Raven Spy deals damage during strike resolution
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView abiku = t3.spawnVampire(t3.alice(), VAMP_ABIKU, 5);
        abiku.set(Disciplines.ANIMALISM, "INFERIOR");
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_ADELAIDE, 5);
        CardView raven = t3.attachInPlayCard(t3.alice(), abiku, CARD_RAVEN_SPY);
        raven.set(Attributes.LIFE, 1);
        CardView bv = t3.spawnHandCard(t3.alice(), "100153");
        CombatView cb3 = t3.startCombatAtStep(abiku, opp3, CombatStep.BEFORE_RANGE, t3.alice());
        t3.playCardAction(t3.alice(), bv, 0, abiku, Arg.of(Attributes.TARGET_CARD, raven.id()));
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb3.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp3.id());
                    assertThat(p.sourceCardId()).isEqualTo("100153");
                    assertThat(p.initialAmount()).isEqualTo(1);
                });
    }

    // ==================== REPRESENTATIVE CARD FIXES ====================

    @Test
    void auraReadingOpensHandInSerializerAndRestoresHandSizeAfterCombat() {
        // 1. [aus]: opens opposing Methuselah's hand via ClientStateSerializer
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView abid = t1.spawnVampire(t1.alice(), VAMP_ABID, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView bobSecret = t1.spawnHandCard(t1.bob(), CARD_BLUR);
        CardView aura = t1.spawnHandCard(t1.alice(), "100113");
        CombatView cb1 = t1.startCombatAtStep(abid, opp, CombatStep.BEFORE_RANGE, t1.alice());
        assertThat(cb1.isHandOpenForPlayer(t1.bob().id())).isFalse();
        ClientStateSerializer serializer = ClientStateSerializer.create();
        String beforeJson = serializer.toJson(t1.game(), t1.alice().id());
        assertThat(beforeJson).doesNotContain(CARD_BLUR);
        t1.playCardAction(t1.alice(), aura, 0, abid); // [aus]
        assertThat(cb1.isHandOpenForPlayer(t1.bob().id())).isTrue();
        String afterJson = serializer.toJson(t1.game(), t1.alice().id());
        assertThat(afterJson).contains(bobSecret.id().toString());
        assertThat(afterJson).contains(CARD_BLUR);

        // 2. [AUS]: +2 hand size during combat, restored when combat ends
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abid2 = t2.spawnVampire(t2.alice(), VAMP_ABID, 5);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView aura2 = t2.spawnHandCard(t2.alice(), "100113");
        int baseHandSize = t2.alice().handSize();
        t2.startCombatAtStep(abid2, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), aura2, 1, abid2); // [AUS] +2 hand size
        assertThat(t2.alice().handSize()).isEqualTo(baseHandSize + 2);
        t2.resolveHandStrikeCombat();
        assertThat(t2.alice().handSize()).isEqualTo(baseHandSize);
    }

    @Test
    void ahrimansDemesneInlineBurnsBypassingUndeadPersistence() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lasombra = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        lasombra.set(Disciplines.OBTENEBRATION, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_AIMERY, 1); // 1 blood -> 2 agg sends to torpor -> burns
        CardView up = t.spawnHandCard(t.bob(), CARD_UNDEAD_PERSIST);
        CardView demesne = t.spawnHandCard(t.alice(), "100027");
        CombatView cb = t.startCombatAtStep(lasombra, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        cb.set(Attributes.COMBAT_ROUND, 2);
        cb.setRange(CombatRange.LONG);
        t.playCardAction(t.alice(), demesne, 1, lasombra); // [OBT] 1R agg, burns if sent to torpor
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.passCombatStep(); // resolves damage -> inline ASH_HEAP instead of TORPOR
        // [LSJ 20040608]: Undead Persistence [for] cannot be played at END_OF_ROUND because opp is being burned
        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_ROUND);
        t.passCombatImpulseTo(t.bob());
        assertThat(t.usableActions(up, opp)).isEmpty();
        t.finishCombat();
        assertThat(opp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void blissfulAgonySuperiorQueuesCombatWithOpposingActingFirstAndTelepathicTrackingCancelsIt() {
        // 1. [VAL] queues combat with opposing vampire acting first against third minion
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adonai = t1.spawnVampire(t1.alice(), VAMP_ADONAI, 6);
        CardView otherAlice = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 4);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 5);
        CardView ba = t1.spawnHandCard(t1.alice(), "100190");
        t1.startCombatAtStep(adonai, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), ba, 2, adonai, Arg.of(Attributes.TARGET_MINION, otherAlice.id()));
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        // Pass through END_OF_ROUND of first combat so queued combat starts with opp acting first
        t1.passCombatStep();
        CombatView next = t1.game().view().currentCombat().orElseThrow();
        assertThat(next.actingMinionId()).isEqualTo(opp.id());
        assertThat(next.defendingMinionId()).isEqualTo(otherAlice.id());

        // 2. [RTR 20020501]: Telepathic Tracking cancels Blissful Agony's queued combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView adonai2 = t2.spawnVampire(t2.alice(), VAMP_ADONAI, 6);
        CardView otherAlice2 = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 4);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 5);
        CardView ba2 = t2.spawnHandCard(t2.alice(), "100190");
        CardView tt = t2.spawnHandCard(t2.bob(), CARD_TELEPATHIC_TRACK);
        CombatView cb2 = t2.startCombatAtStep(adonai2, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), ba2, 2, adonai2, Arg.of(Attributes.TARGET_MINION, otherAlice2.id()));
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        // Play Telepathic Tracking [AUS] at END_OF_COMBAT to continue combat and cancel Blissful Agony's queued combat
        assertThat(cb2.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        t2.passCombatImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), tt, 1, opp2);
        assertThat(t2.game().view().optionalId(Attributes.QUEUED_COMBAT_ACTING)).isEmpty();
    }

    @Test
    void bloodOfAcidTriggersReactiveDamageWindowAndBonecraftAttachesAfterDamageResolution() {
        // 1. Blood of Acid [VIC] (100203) fires when opposing strike deals damage and opens reactive window
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adh = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView boa = t1.spawnHandCard(t1.alice(), "100203");
        CombatView cb1 = t1.startCombatAtStep(adh, opp, CombatStep.BEFORE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), boa, 1, adh); // [VIC] agg Blood of Acid
        t1.passCombatStep(); // -> CHOOSE_STRIKES
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        // Pass once each through initial DAMAGE_RESOLUTION (avoid passCombatStep loop over reactive DAMAGE_RESOLUTION)
        t1.passCombatImpulse(t1.alice());
        t1.passCombatImpulse(t1.bob());
        assertThat(cb1.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb1.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp.id());
                    assertThat(p.damageType()).isEqualTo(DamageType.AGGRAVATED);
                    assertThat(p.sourceKind()).isEqualTo(DamageSourceKind.CARD);
                    assertThat(p.initialAmount()).isEqualTo(1);
                });
        t1.passCombatStep(); // resolves reactive agg damage -> Bob has pending TORPOR
        t1.finishCombat();
        assertThat(opp.region()).isEqualTo(Region.TORPOR);

        // 2. Bonecraft [VIC] (100238) attaches AFTER damage resolution when not dodged
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView adh2 = t2.spawnVampire(t2.alice(), VAMP_ADHIAMBO, 5);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView bc = t2.spawnHandCard(t2.alice(), "100238");
        t2.startCombatAtStep(adh2, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), bc, 1, adh2); // [VIC]
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        // In DAMAGE_RESOLUTION, Bonecraft is NOT attached yet
        assertThat(bc.attachedToId()).isEmpty();
        t2.passCombatStep(); // damage resolved -> attaches to opp2
        assertThat(bc.attachedToId()).contains(opp2.id());
    }

    @Test
    void blissCancelsFrenzyFromTorporAbsorbChecksDisciplineAndAlphaGlintAllowsImbued() {
        // 1. Bliss [dom][pre] (100189) usable by non-combatant vampire in TORPOR during combat
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView act = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 5);
        CardView def = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView torporVamp = t1.spawnTorporVampire(t1.bob(), VAMP_ALICIA, 3);
        torporVamp.set(Disciplines.DOMINATE, "INFERIOR");
        CardView frenzy = t1.spawnHandCard(t1.alice(), CARD_TERROR_FRENZY);
        CardView bliss = t1.spawnHandCard(t1.bob(), "100189");
        t1.startCombatAtStep(act, def, CombatStep.BEFORE_RANGE, t1.alice());
        t1.chooseAction(t1.alice(), t1.game().cards().byId(CARD_TERROR_FRENZY).gameActionIds().get(0), act, frenzy);
        assertThat(t1.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t1.usableActions(bliss, torporVamp)).isNotEmpty();
        t1.playCardAction(t1.bob(), bliss, 0, torporVamp);
        assertThat(frenzy.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Absorb the Mind [MYT] (100013) rejects stealing Auspex when striker already has superior Auspex
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView striker = t2.spawnVampire(t2.alice(), VAMP_ABID, 5); // has AUS (superior)
        striker.set(Disciplines.MYTHERCERIA, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView ausCard = t2.attachInPlayCard(t2.bob(), opp2, CARD_AUSPEX);
        CardView domCard = t2.attachInPlayCard(t2.bob(), opp2, CARD_DOMINATE);
        CardView absorb = t2.spawnHandCard(t2.alice(), "100013");
        t2.startCombatAtStep(striker, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        assertThat(net.vekn.vtes.cards.library.combat.CombatShard1StubHelpers.canStealDisciplineMaster(
                t2.game(), striker, ausCard)).isFalse();
        assertThat(net.vekn.vtes.cards.library.combat.CombatShard1StubHelpers.canStealDisciplineMaster(
                t2.game(), striker, domCard)).isTrue();
        t2.playCardAction(t2.alice(), absorb, 2, striker, Arg.of(Attributes.TARGET_CARD, domCard.id()));

        // 3. Alpha Glint (100040) permits Imbued opposing minion (neither ally nor older vampire)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView adh3 = t3.spawnVampire(t3.alice(), VAMP_ADHIAMBO, 5);
        adh3.set(Disciplines.FORTITUDE, "INFERIOR");
        CardView imbued = t3.spawnVampire(t3.bob(), IMBUED_BEATRICE, 3);
        CardView ag = t3.spawnHandCard(t3.alice(), "100040");
        t3.startCombatAtStep(adh3, imbued, CombatStep.CHOOSE_STRIKES, t3.alice());
        assertThat(t3.usableActions(ag, adh3)).isNotEmpty();
    }

    @Test
    void bruteForceHandStrikeWorksUnderImmortalGrappleAndBlessedBladeWorksWithCommittedWeapon() {
        // 1. Brute Force (100264) hand-strike mode stays usable under Immortal Grapple
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView app = t1.spawnVampire(t1.alice(), VAMP_ANARCH_APPOLONIUS, 6);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView ig = t1.spawnHandCard(t1.alice(), CARD_IMMORTAL_GRAPPLE);
        CardView bf = t1.spawnHandCard(t1.alice(), "100264");
        CombatView cb1 = t1.startCombatAtStep(app, opp, CombatStep.BEFORE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), ig, 0, app);
        t1.passCombatStep(); // -> CHOOSE_STRIKES
        assertThat(t1.usableActions(bf, app)).isNotEmpty();
        t1.playCardAction(t1.alice(), bf, 1, app, Arg.of(Attributes.TARGET_CARD, "")); // [POT] +2 hand strike (no weapon)
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb1.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp.id());
                    assertThat(p.initialAmount()).isEqualTo(3);
                    assertThat(p.fromHandStrike()).isTrue();
                });

        // 2. Blessed Blade (100180) works when its melee weapon is committed from a maneuver ([ANK 20180704])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView adonai = t2.spawnVampire(t2.alice(), VAMP_ADONAI, 6);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView bangNakh = t2.attachInPlayCard(t2.alice(), adonai, CARD_BANG_NAKH);
        CardView blade = t2.spawnHandCard(t2.alice(), "100180");
        CombatView cb2 = t2.startCombatAtStep(adonai, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        cb2.setRangeBeforeDetermine(adonai.id(), CombatRange.CLOSE, bangNakh.id());
        cb2.setStep(CombatStep.CHOOSE_STRIKES);
        cb2.setImpulsePlayer(t2.alice().id());
        assertThat(t2.usableActions(blade, adonai)).isNotEmpty();
        t2.playCardAction(t2.alice(), blade, 1, adonai, Arg.of(Attributes.TARGET_CARD, bangNakh.id())); // [val] +2 melee
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb2.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp2.id());
                    assertThat(p.initialAmount()).isEqualTo(5); // Bang Nakh 3 + Blessed Blade [val] 2
                });
    }

    @Test
    void abandoningTheFleshRemovesVampireCleanlyAndBasilisksTouchTriggersOnHandDamage() {
        // 1. Abandoning the Flesh (100005) cleanly removes vampire when about to be burned
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView alicia = t1.spawnVampire(t1.alice(), VAMP_ALICIA, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 5);
        CardView eq = t1.attachInPlayCard(t1.alice(), alicia, CARD_BASEBALL_BAT);
        CardView atf = t1.spawnHandCard(t1.alice(), "100005");
        CombatView cb1 = t1.startCombatAtStep(alicia, opp, CombatStep.END_OF_ROUND, t1.alice());
        cb1.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                alicia.id(), Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
        t1.playCardAction(t1.alice(), atf, 0, alicia); // [dem] remove from game, put in play
        assertThat(alicia.region()).isEqualTo(Region.REMOVED);
        assertThat(eq.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(atf.region()).isEqualTo(Region.IN_PLAY);
        t1.finishCombat();
        assertThat(t1.game().view().currentCombat()).isEmpty();

        // 2. Basilisk's Touch [MYT] (100138) sends younger vampire to torpor & burns 1 blood on hand strike damage
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView elder = t2.spawnVampire(t2.alice(), VAMP_ALICIA, 5); // cap 9
        elder.set(Disciplines.MYTHERCERIA, "SUPERIOR");
        CardView younger = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5); // cap 4
        CardView bt = t2.spawnHandCard(t2.alice(), "100138");
        t2.startCombatAtStep(elder, younger, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), bt, 2, elder); // [MYT]
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // resolves hand damage -> younger pending TORPOR & loses 1 extra blood
        t2.finishCombat();
        assertThat(younger.region()).isEqualTo(Region.TORPOR);
        assertThat(younger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 5 - 1 hand - 1 MYT burn
    }

    @Test
    void angelsGiftPaysCostAndBotchedMoveChargesCostAndDealsImmediateUnpreventableDamage() {
        // 1. Angel's Gift (102349) equips melee weapon from hand, paying its blood/pool cost
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView blanche = t1.spawnVampire(t1.alice(), VAMP_BLANCHE, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView bat = t1.spawnHandCard(t1.alice(), CARD_BASEBALL_BAT); // cost 1 pool
        CardView ag = t1.spawnHandCard(t1.alice(), "102349");
        int poolBefore = t1.alice().pool();
        t1.startCombatAtStep(blanche, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), ag, 0, blanche, Arg.of(Attributes.TARGET_CARD, bat.id()));
        assertThat(bat.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bat.attachedToId()).contains(blanche.id());
        assertThat(t1.alice().pool()).isEqualTo(poolBefore - 1);

        // 2. Botched Move (100241): cancels opposing Discipline combat card with COST_STILL_PAID and
        //    deals 1 immediate unpreventable damage
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abid = t2.spawnVampire(t2.alice(), VAMP_ABID, 5);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView taste = t2.spawnHandCard(t2.alice(), CARD_TASTE_OF_DEATH); // 2 blood [qui]
        t2.alice().set(Attributes.HAND_SIZE, 0);
        CardView libCopy = t2.spawnLibraryCard(t2.alice(), CARD_TASTE_OF_DEATH);
        CardView bm = t2.spawnHandCard(t2.bob(), "100241");
        CombatView cb2 = t2.startCombatAtStep(abid, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        cb2.setRange(CombatRange.LONG);
        t2.chooseAction(t2.alice(), t2.game().cards().byId(CARD_TASTE_OF_DEATH).gameActionIds().get(0), abid, taste);
        t2.playCardAction(t2.bob(), bm, 0, opp2);
        assertThat(libCopy.region()).isEqualTo(Region.ASH_HEAP);
        // 1 blood cost STILL paid + 1 unpreventable environmental damage = 2 blood lost (5 -> 3)
        assertThat(abid.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void bollixRequiresDisciplineTypesAndBackstepCountsAlliesAndAggravated() {
        // 1. Bollix [pre] (100232) cancels Frenzy/Aim/Grapple, NOT ordinary strike cards
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView app = t1.spawnVampire(t1.bob(), VAMP_ANARCH_APPOLONIUS, 6);
        CardView abid = t1.spawnVampire(t1.alice(), VAMP_ABID, 6);
        CardView bollix = t1.spawnHandCard(t1.bob(), "100232");
        CardView cobra = t1.spawnHandCard(t1.alice(), "100205");
        t1.startCombatAtStep(abid, app, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.chooseAction(t1.alice(), t1.game().cards().byId("100205").gameActionIds().get(0), abid, cobra);
        // Blood of the Cobra is neither Aim, Frenzy, nor Grapple -> Bollix [pre] not usable
        assertThat(t1.usableActions(bollix, app)).isEmpty();
        passCancelPriority(t1, t1.bob());

        // 2. Backstep (100125) counts aggravated damage from opposing minion strike and grants opposing press
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abid2 = t2.spawnVampire(t2.alice(), VAMP_ABID, 6);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView backstep = t2.spawnHandCard(t2.alice(), "100125");
        CombatView cb2 = t2.startCombatAtStep(abid2, opp2, CombatStep.DETERMINE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), backstep, 0, abid2);
        cb2.setStep(CombatStep.DAMAGE_RESOLUTION);
        cb2.setImpulsePlayer(t2.alice().id());
        cb2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb2.nextDamageSequence())
                .targetMinionId(abid2.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        t2.passCombatStep(); // Bob inflicted 1 agg strike damage on Alice
        assertThat(cb2.opposingStrikeDamageThisRound(abid2.id())).isEqualTo(1);
        // Backstep's onPressStep grants Bob an optional press when entering PRESS
        cb2.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        cb2.setImpulsePlayer(t2.alice().id());
        t2.passCombatStep(); // -> PRESS (triggers Backstep onPressStep)
        assertThat(cb2.attachedEffects())
                .anyMatch(e -> "100125:opp_press".equals(e.definition().id())
                        && e.subjectId().map(opp2.id()::equals).orElse(false));
    }
}
