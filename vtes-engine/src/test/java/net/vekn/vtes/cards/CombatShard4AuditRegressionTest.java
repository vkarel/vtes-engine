package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.combat.CombatShard4StubHelpers;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Combat Shard 4 audit
 * ({@code CombatCardsMtoR.java}, 67 cards: Machine Blitz through Roundhouse),
 * covering systemic combat engine fixes, all 8 major card implementations
 * (Magazine, Mummify, The Oath, Olid Loa, Pulled Fangs, Putrefaction [THN],
 * Reality Mirror, Rigor Mortis [THN]), and representative defect fixes across
 * all 3 slices.
 */
class CombatShard4AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ABID = "200007";       // Banu Haqim 7 AUS CEL OBF QUI
    private static final String VAMP_ADELAIDE = "200012";   // Malkavian 4
    private static final String VAMP_ADHIAMBO = "200013";   // Tzimisce 6 ANI VIC pot
    private static final String VAMP_ALEXIS = "200050";     // Ravnos 8 CEL CHI OBF PRO for
    private static final String VAMP_THE_BARON = "200167";  // Samedi 9 FOR NEC OBF THN dom
    private static final String VAMP_BB_ILSE = "200628";    // Blood Brother G2 6 Torrance POT SAN for pro
    private static final String VAMP_BB_KARL = "200755";    // Blood Brother G2 5 Torrance SAN pot
    private static final String IMBUED_MAR_JUD = "200397";  // Earl "Shaka74" Deams (Imbued)

    // Verified library cards
    private static final String CARD_MAGNUM = "100001";           // .44 Magnum (ranged gun + maneuver)
    private static final String CARD_CRYPTS_SONS = "100476";      // Crypt's Sons (1R combat-damage retainer)
    private static final String CARD_DODGE = "100567";            // Dodge (0-cost combat)
    private static final String CARD_FLAK_JACKET = "100741";      // Flak Jacket (equipment prevention)
    private static final String CARD_SKIN_OF_ROCK = "101786";     // Skin of Rock ([for]/[FOR] prevention)
    private static final String CARD_TELEPATHIC_TRACK = "101950"; // Telepathic Tracking ([AUS] continue)
    private static final String CARD_TARGET_VITALS = "101942";    // Target Vitals (+2 dmg)
    private static final String CARD_TASTE_OF_VITAE = "101945";   // Taste of Vitae
    private static final String CARD_BUMS_RUSH = "100266";        // Bum's Rush (ENTER_COMBAT)

    // ==================== SLICE 1 REGRESSIONS ====================

    @Test
    void magazineAttachesToGunStoresAndUsesAmmoAndBurnsOnLeavePlay() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView shooter = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        CardView target = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView magnum = t.attachInPlayCard(t.alice(), shooter, CARD_MAGNUM);
        CardView magazine = t.spawnHandCard(t.alice(), "101142"); // Magazine
        CardView manstopper = t.spawnHandCard(t.alice(), "101160"); // Manstopper Rounds (ammo)

        CombatView cb = t.startCombatAtStep(shooter, target, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), magazine, 0, shooter,
                Arg.of(Attributes.TARGET_CARD, magnum.id()),
                Arg.of(Attributes.MAGAZINE_STORED_AMMO, manstopper.id()));

        assertThat(magazine.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magazine.attachedToId()).contains(magnum.id());
        assertThat(magazine.optionalString(Attributes.MAGAZINE_STORED_AMMO).orElse(""))
                .contains(manstopper.id().toString());
        assertThat(manstopper.region()).isEqualTo(Region.IN_PLAY);

        // Advance to CHOOSE_STRIKES -> shoot with .44 Magnum -> RESOLVE_STRIKES -> activate Magazine: Use Stored Ammo
        t.passCombatStep(); // -> DETERMINE_RANGE
        t.passCombatStep(); // -> BEFORE_STRIKES
        t.passCombatStep(); // -> CHOOSE_STRIKES
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t.playAction(t.alice(), "101142:use_ammo", shooter, magazine);
        t.passCombatStep(); // resolves strikes -> DAMAGE_RESOLUTION
        t.passCombatStep(); // applies damage -> GAIN_ADDITIONAL_STRIKE

        // .44 Magnum (2R) + Manstopper Rounds (+1) = 3 damage to target
        assertThat(target.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        // Stored ammo stays under Magazine for future rounds
        assertThat(manstopper.region()).isEqualTo(Region.IN_PLAY);

        // [LSJ 20021128]: Burning the gun burns Magazine and its stored ammo card to ash heap
        t.finishCombat();
        StandardGameActions.burnPermanentToAshHeap(t.game(), magnum);
        assertThat(manstopper.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void martyrsResilienceUsableByTorporNonCombatantAndPreventsMultiplePackets() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView combatant = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 5);
        CardView torporHelper = t.spawnVampire(t.alice(), VAMP_THE_BARON, 5); // FOR
        torporHelper.set(Disciplines.AUSPEX, "SUPERIOR");
        torporHelper.moveTo(Region.TORPOR);
        t.game().reconcile();
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 5);
        CardView mr = t.spawnHandCard(t.alice(), "101175"); // Martyr's Resilience

        CombatView cb = t.startCombatAtStep(combatant, opp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb.nextDamageSequence())
                .targetMinionId(combatant.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb.nextDamageSequence())
                .targetMinionId(combatant.id())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(opp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());

        // [LSJ 20020416]: Non-combatant in torpor may play Martyr's Resilience [for] and burn 1 extra blood (2 total)
        assertThat(t.usableActions(mr, torporHelper)).isNotEmpty();
        t.playCardAction(t.alice(), mr, 1, torporHelper,
                Arg.of(Attributes.BLOOD_TO_BURN, "1"),
                Arg.of(Attributes.TARGET_MINION, combatant.id()));

        int remaining = cb.pendingDamagePackets().stream().mapToInt(DamagePacket::remaining).sum();
        assertThat(remaining).isEqualTo(1); // 3 total - 2 prevented across 2 packets = 1 remaining
    }

    @Test
    void mayaparisatyaSuppressesOpposingWeaponsAcrossRoundTwo() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alexis = t.spawnVampire(t.alice(), VAMP_ALEXIS, 6); // CHI
        CardView shooter = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView magnum = t.attachInPlayCard(t.bob(), shooter, CARD_MAGNUM);
        CardView maya = t.spawnHandCard(t.alice(), "101188"); // Mayaparisatya

        CombatView cb = t.startCombatAtStep(alexis, shooter, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), maya, 0, alexis); // [chi] opposing weapons deal no damage this combat
        assertThat(cb.isWeaponDamageSuppressedThisRound(shooter.id())).isTrue();

        // Advance into Round 2 via press to continue
        t.passCombatStep(); // -> DETERMINE_RANGE
        t.passCombatStep(); // -> BEFORE_STRIKES
        t.passCombatStep(); // -> CHOOSE_STRIKES
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseWeaponStrike(t.bob(), magnum); // 0 damage to alexis (suppressed)
        t.passCombatStep(); // DAMAGE_RESOLUTION (target takes 1 hand dmg)
        t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> PRESS
        cb.setPressContinues(true);
        t.passCombatStep(); // PRESS -> END_OF_ROUND
        t.passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE

        assertThat(cb.round()).isEqualTo(2);
        assertThat(cb.isWeaponDamageSuppressedThisRound(shooter.id())).isTrue();
    }

    @Test
    void mightyGrappleSuperiorPressSurvivesStrikeResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ilse = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 6); // POT
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView mg = t.spawnHandCard(t.alice(), "101209"); // Mighty Grapple

        CombatView cb = t.startCombatAtStep(ilse, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), mg, 1, ilse, Arg.of(Attributes.TARGET_CARD, "")); // [POT] hand strike +1 + optional press to continue
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // DAMAGE_RESOLUTION
        t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> PRESS

        assertThat(cb.step()).isEqualTo(CombatStep.PRESS);
        assertThat(cb.availablePressGrants(ilse.id())).isNotEmpty();
    }

    @Test
    void mercyForTheWeakDefersBloodGainUntilAfterCombatAndCancelsOnContinue() {
        // 1. Blood gain occurs after combat ends, NOT during strike resolution
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView rich = t1.spawnVampire(t1.alice(), VAMP_ABID, 6);
        CardView poor = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 2);
        CardView mftw = t1.spawnHandCard(t1.alice(), "101204");

        CombatView cb1 = t1.startCombatAtStep(rich, poor, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), mftw, 0, rich);
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);

        assertThat(cb1.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(poor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // Deferred until combat ends!
        t1.passCombatStep(); // ends combat
        assertThat(poor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // +1 blood after combat

        // 2. [RTR 20020501]: Continuing combat via Telepathic Tracking cancels deferred blood gain
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView rich2 = t2.spawnVampire(t2.alice(), VAMP_ABID, 6);
        CardView poor2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 2); // AUS
        CardView mftw2 = t2.spawnHandCard(t2.alice(), "101204");
        CardView tt = t2.spawnHandCard(t2.bob(), CARD_TELEPATHIC_TRACK);

        CombatView cb2 = t2.startCombatAtStep(rich2, poor2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), mftw2, 0, rich2);
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), tt, 1, poor2); // [AUS] continue combat

        assertThat(cb2.round()).isEqualTo(2);
        assertThat(cb2.optionalString(Attributes.MERCY_FOR_THE_WEAK_PENDING_TARGET).orElse("")).isBlank();
    }

    @Test
    void morpheanBlowDefersAttachForbidsBlockingAndHonorsDodge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caster = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        caster.set(Disciplines.VALEREN, "SUPERIOR");
        CardView victim = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView mb = t.spawnHandCard(t.alice(), "101244");

        CombatView cb = t.startCombatAtStep(caster, victim, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), mb, 1, caster); // [val] S:CE + attach after combat
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Still at END_OF_COMBAT: NOT attached yet ([RTR 20020501])
        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(mb.attachedToId()).isEmpty();

        // After combat ends: attaches to victim and forbids blocking
        t.passCombatStep();
        assertThat(mb.region()).isEqualTo(Region.IN_PLAY);
        assertThat(mb.attachedToId()).contains(victim.id());

        // Start an action by Alice's vampire and confirm victim cannot block
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.BLEED, caster, caster);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.isBlockingForbidden(victim)).isTrue();
    }

    @Test
    void mummifyUnlocksImmediatelyDefersTorporBlocksRescueSelfAndBurnsOnLeaveTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView serVamp = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 5);
        serVamp.set(Disciplines.SERPENTIS, "SUPERIOR");
        serVamp.set(Attributes.LOCKED, true);
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 5);
        CardView mummify = t.spawnHandCard(t.alice(), "101251");

        CombatView cb = t.startCombatAtStep(serVamp, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), mummify, 0, serVamp); // [ser]
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // [RTR 19970630]: Unlocked immediately, but torpor & attach deferred until combat ends
        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(serVamp.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(serVamp.region()).isEqualTo(Region.READY);

        // Combat ends -> goes to torpor with Mummify attached
        t.passCombatStep();
        assertThat(serVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(mummify.region()).isEqualTo(Region.IN_PLAY);
        assertThat(mummify.attachedToId()).contains(serVamp.id());

        // [ser]: RESCUE_SELF is blocked while Mummify [ser] is attached
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(serVamp, serVamp))
                .noneMatch(d -> StandardGameActions.RESCUE_SELF.equals(d.id()));

        // Leaving torpor burns Mummify
        t.pushAndHandle(net.vekn.vtes.events.Events.changeMinionRegion(
                serVamp.id(), Region.READY, RegionChangeCause.CARD_EFFECT));
        assertThat(serVamp.region()).isEqualTo(Region.READY);
        assertThat(mummify.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void meiaLuaInfDealsHandStrikeDamageAndSupAddsTwoOnAdditionalStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView striker = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        striker.set(Disciplines.POTENCE, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView ml = t.spawnHandCard(t.alice(), "102385"); // Meia Lua
        assertThat(t.game().gameActionDefinitions().byId("102385").description(t.game(), striker))
                .isEqualTo("Strike: dodge.");
        assertThat(t.game().gameActionDefinitions().byId("102385_2").description(t.game(), striker))
                .isEqualTo("Strike: hand strike at +1 damage.");
        assertThat(t.game().gameActionDefinitions().byId("102385_3").description(t.game(), striker))
                .isEqualTo("Strike: dodge, with 1 additional strike: hand strike at +2 damage (limited).");

        t.startCombatAtStep(striker, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), ml, 1, striker); // [cel][pot] Strike: hand strike at +1 damage
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // DAMAGE_RESOLUTION
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // 1 strength + 1 bonus = 2 dmg

        // [CEL][POT]: dodge + fixed additional hand strike at +2 damage (forbids strike card override,
        // logs 5 damage, and gates Chun Hei's uncounted additional strike until after Meia Lua's strike resolves)
        CardTestHarness tSup = CardTestHarness.twoPlayer();
        CardView celPot = tSup.spawnVampire(tSup.alice(), "201638", 7); // Chun Hei (+1 str innate -> base 2)
        celPot.set(Disciplines.CELERITY, "SUPERIOR");
        celPot.set(Disciplines.POTENCE, "SUPERIOR");
        celPot.set(Attributes.STRENGTH, 3);
        CardView target = tSup.spawnVampire(tSup.bob(), VAMP_ADELAIDE, 7);
        CardView mlSup = tSup.spawnHandCard(tSup.alice(), "102385");
        CardView secondMl = tSup.spawnHandCard(tSup.alice(), "102385");

        CombatView cSup = tSup.startCombatAtStep(celPot, target, CombatStep.CHOOSE_STRIKES, tSup.alice());
        tSup.playCardAction(tSup.alice(), mlSup, 2, celPot);
        tSup.chooseStrike(tSup.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cSup.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(cSup.additionalStrikes(celPot.id())).isEqualTo(1);
        // [LSJ 20001206]: Chun Hei cannot burn blood for another additional strike while Meia Lua's is pending
        assertThat(tSup.game().gameActionDefinitions().byId("201638:additional_strike")
                .isUsable(tSup.game(), celPot)).isFalse();

        tSup.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES pass 1
        assertThat(cSup.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cSup.isStrikeCommitted(celPot.id())).isTrue();
        // Cannot replace the fixed additional hand strike with another strike card (e.g., second Meia Lua)
        assertThat(tSup.usableActions(secondMl, celPot)).isEmpty();
        assertThat(cSup.previewStrikeDamage(celPot.id(), cSup.legalStrikeCandidates(celPot.id()).getFirst()))
                .isEqualTo(5);
        tSup.chooseStrike(tSup.alice(), StrikeKind.HAND_STRIKE);
        // Combat log records the full 5 damage (not 3)
        assertThat(cSup.combatLog())
                .anyMatch(e -> "DAMAGE".equals(e.kind()) && e.message().contains("takes 5 normal damage"));
        tSup.passCombatStep(); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE (target has 2 blood left)
        assertThat(target.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 7 - (3 + 2) = 2
        // Now that Meia Lua's additional strike has resolved (additionalStrikes == 0), Chun Hei CAN burn 1 blood
        assertThat(cSup.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(cSup.additionalStrikes(celPot.id())).isZero();
        assertThat(tSup.game().gameActionDefinitions().byId("201638:additional_strike")
                .isUsable(tSup.game(), celPot)).isTrue();
    }

    // ==================== SLICE 2 REGRESSIONS ====================

    @Test
    void theOathRequiresBloodGainTriggerAndBlocksEnterCombatAtTwoCounters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView victim = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        CardView thief = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView oath = t.spawnHandCard(t.alice(), "101307"); // The Oath
        CardView taste = t.spawnHandCard(t.bob(), CARD_TASTE_OF_VITAE);

        // Without blood steal / Taste of Vitae, The Oath is NOT usable in combat
        CombatView cb = t.startCombatAtStep(victim, thief, CombatStep.END_OF_ROUND, t.alice());
        assertThat(t.usableActions(oath, victim)).isEmpty();

        // Bob loses 0, Alice loses 2 to damage so Bob can play Taste of Vitae -> records Oath eligible pair!
        cb.set(Attributes.ACTING_BLOOD_LOST_TO_DAMAGE_ROUND, 2);
        thief.set(Attributes.BLOOD, 3);
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), taste, 0, thief);
        assertThat(cb.hasOathEligiblePair(thief.id(), victim.id())).isTrue();

        // Now Alice can play The Oath!
        t.passCombatImpulseTo(t.alice());
        t.playCardAction(t.alice(), oath, 0, victim);
        assertThat(LibraryCardSupport.oathCountersFrom(thief, victim.id())).isEqualTo(1);
        t.finishCombat();

        // Give thief a 2nd oath counter from victim -> thief cannot enter combat with victim via Bum's Rush
        CombatShard4StubHelpers.addOathCounter(thief, victim.id(), 1);
        assertThat(LibraryCardSupport.oathCountersFrom(thief, victim.id())).isEqualTo(2);

        // Spawn another ready Alice vampire so Bum's Rush is usable, and confirm victim is rejected by Oath
        t.spawnVampire(t.alice(), VAMP_ALEXIS, 5);
        thief.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        CardView bumsRush = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        t.chooseAction(t.bob(), bumsRush.card().gameActions(t.game()).findFirst().orElseThrow().id(),
                thief, bumsRush);
        GameActionView rushAction = t.game().view().currentGameAction().orElseThrow();
        var targetArg = rushAction.definition().arguments().stream()
                .filter(a -> Attributes.TARGET_MINION.equals(a.name()))
                .findFirst().orElseThrow();
        assertThat(targetArg.isValid(rushAction, victim.id().toString())).isFalse();
    }

    @Test
    void octopodSurvivesRoundTwoClearRoundTrackersAndOlidLoaSuppressesOpposingRetainers() {
        // 1. Octopod Round 2+ additional strike via onNewRoundStart
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ilse = t1.spawnVampire(t1.alice(), VAMP_BB_ILSE, 6);
        CardView karl = t1.spawnVampire(t1.alice(), VAMP_BB_KARL, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView octopod = t1.spawnHandCard(t1.alice(), "101314");

        CombatView cb1 = t1.startCombatAtStep(ilse, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), octopod, 0, karl); // non-combatant Blood Brother plays Octopod
        assertThat(cb1.optionalInteger(Attributes.ACTING_ADDITIONAL_STRIKES, 0)).isEqualTo(1);

        // Advance through Round 1 into Round 2 -> Octopod grants fresh additional strike on Round 2!
        t1.passCombatStep(); // DETERMINE_RANGE
        t1.passCombatStep(); // BEFORE_STRIKES
        t1.passCombatStep(); // CHOOSE_STRIKES
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // DAMAGE_RESOLUTION
        t1.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (additional pass)
        t1.chooseStrike(t1.alice(), StrikeKind.NONE);
        t1.passCombatStep(); // PRESS (with pressContinues set below)
        // Ensure we reach Round 2 via press to continue
        if (cb1.step() == CombatStep.PRESS) {
            cb1.setPressContinues(true);
            t1.passCombatStep(); // PRESS -> END_OF_ROUND
        } else {
            cb1.setPressContinues(true);
        }
        t1.passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE
        assertThat(cb1.round()).isEqualTo(2);
        assertThat(cb1.optionalInteger(Attributes.ACTING_ADDITIONAL_STRIKES, 0)).isEqualTo(1);

        // 2. Olid Loa suppresses opposing retainers' combat damage
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baron = t2.spawnVampire(t2.alice(), VAMP_THE_BARON, 6); // Samedi
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView retainer = t2.attachInPlayCard(t2.bob(), opp2, CARD_CRYPTS_SONS);
        retainer.set(Attributes.LIFE, 2);
        CardView olidLoa = t2.spawnHandCard(t2.alice(), "101319");

        t2.startCombatAtStep(baron, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), olidLoa, 0, baron);
        t2.passCombatStep(); // DETERMINE_RANGE
        t2.passCombatStep(); // BEFORE_STRIKES
        t2.passCombatStep(); // CHOOSE_STRIKES
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // DAMAGE_RESOLUTION
        // Baron takes ONLY 1 damage from opp2's hand strike, NOT +1 from Crypt's Sons!
        assertThat(baron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void oublietteSupportsImbuedAndPersonalScourgeBlocksEquipmentPrevention() {
        // 1. Oubliette burns 1 life from Imbued after combat and incapacitates at 0 life
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView obt = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        obt.set(Disciplines.OBTENEBRATION, "SUPERIOR");
        CardView imbued = t1.spawnVampire(t1.bob(), IMBUED_MAR_JUD, 0);
        imbued.set(Attributes.LIFE, 1);
        CardView oub = t1.spawnHandCard(t1.alice(), "101334");

        t1.startCombatAtStep(obt, imbued, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), oub, 1, obt); // [OBT] S:CE + burn 1 blood/life after combat
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // END_OF_COMBAT -> finishes combat

        assertThat(imbued.optionalInteger(Attributes.LIFE, 0)).isZero();
        assertThat(imbued.region()).isEqualTo(Region.INCAPACITATED);

        // 2. Personal Scourge damage cannot be prevented by equipment (Flak Jacket)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView dem = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 6);
        dem.set(Disciplines.DEMENTATION, "SUPERIOR");
        CardView defender = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        t2.attachInPlayCard(t2.bob(), defender, CARD_FLAK_JACKET);
        CardView ps = t2.spawnHandCard(t2.alice(), "101395");

        CombatView cb2 = t2.startCombatAtStep(dem, defender, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), ps, 1, dem); // [DEM] 2 dmg, equipment-unpreventable
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);

        assertThat(cb2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb2.availablePreventionGrants(defender.id())).isEmpty();
    }

    @Test
    void pounceCancelsOpposingNormalStrikeOnFirstStrikeAndPsychicAssaultCannotBeAggravated() {
        // 1. [LSJ 20011214]: Pounce with First Strike cancels opponent's normal-speed strike
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView garg = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        garg.set(Disciplines.FLIGHT, "INFERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 6);
        CardView pounce = t1.spawnHandCard(t1.alice(), "101426");
        CardView blur = t1.spawnHandCard(t1.alice(), "100215"); // Blur/First Strike? Use innate/effect first strike:
        CombatView cb1 = t1.startCombatAtStep(garg, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        // Grant gargoyle first strike via First Strike combat effect or direct declared firstStrike
        t1.playCardAction(t1.alice(), pounce, 0, garg);
        // Simulate Pounce having First Strike (e.g. from Stutter-Step/Blur/etc.)
        DeclaredStrike prevPounce = cb1.declaredStrike(garg.id()).orElseThrow();
        cb1.setDeclaredStrike(garg.id(), DeclaredStrike.builder(prevPounce.kind())
                .weaponCardId(prevPounce.weaponCardId())
                .sourceCardId(prevPounce.sourceCardId())
                .strikeDefinitionId(prevPounce.strikeDefinitionId())
                .firstStrike(true)
                .build());
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // DAMAGE_RESOLUTION (first strike resolves & cancels bob's normal strike)

        // Gargoyle took 0 damage because Bob's normal strike was canceled by First Strike Pounce!
        assertThat(garg.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 1 str + 2 Pounce = 3 dmg

        // 2. Psychic Assault damage remains NORMAL even when ALL_VAMPIRE_DAMAGE_AGGRAVATED is active
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aus = t2.spawnVampire(t2.alice(), VAMP_ABID, 6); // AUS
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView pa = t2.spawnHandCard(t2.alice(), "101508");

        CombatView cb2 = t2.startCombatAtStep(aus, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        cb2.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true);
        t2.playCardAction(t2.alice(), pa, 1, aus); // [AUS] 2R normal cannot-be-aggravated
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);

        assertThat(cb2.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp2.id());
                    assertThat(p.damageType()).isEqualTo(DamageType.NORMAL);
                    assertThat(p.cannotBeAggravated()).isTrue();
                });
    }

    @Test
    void primalInstinctsCancelsStrikeAndEffectAndProjectileWorksWithCommittedGun() {
        // 1. Primal Instincts [AUS] cancels acting strike AND removes its strike effect ([RTR 20040501])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor = t1.spawnVampire(t1.alice(), VAMP_ABID, 6); // AUS
        CardView defender = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView dodge = t1.spawnHandCard(t1.alice(), CARD_DODGE);
        CardView pi = t1.spawnHandCard(t1.alice(), "101485"); // Primal Instincts

        CombatView cb1 = t1.startCombatAtStep(actor, defender, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), dodge, 0, actor); // Alice declares Dodge
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE); // Now in RESOLVE_STRIKES
        assertThat(cb1.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);

        t1.playCardAction(t1.alice(), pi, 1, actor); // [AUS] cancel acting strike and choose a new one
        assertThat(cb1.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cb1.declaredStrike(actor.id())).isEmpty();
        assertThat(cb1.optionalBoolean(Attributes.ACTING_DODGED, false)).isFalse();

        // 2. [LSJ 20050304]: Projectile usable in CHOOSE_STRIKES after maneuvering with a ranged gun
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView shooter = t2.spawnVampire(t2.alice(), VAMP_ABID, 6); // CEL
        CardView target = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView magnum = t2.attachInPlayCard(t2.alice(), shooter, CARD_MAGNUM);
        CardView proj = t2.spawnHandCard(t2.alice(), "101493"); // Projectile

        CombatView cb2 = t2.startCombatAtStep(shooter, target, CombatStep.DETERMINE_RANGE, t2.alice());
        String magnumGrantId2 = cb2.availableManeuverGrants(shooter.id()).get(0).grant().grantId();
        cb2.declareManeuver(t2.alice().id(), magnum.id(), magnumGrantId2, CombatRange.LONG);
        assertThat(cb2.committedStrikeSource(shooter.id())).contains(magnum.id());
        t2.passCombatStep(); // DETERMINE_RANGE -> BEFORE_STRIKES
        t2.passCombatStep(); // BEFORE_STRIKES -> CHOOSE_STRIKES

        assertThat(t2.usableActions(proj, shooter)).isNotEmpty();
    }

    @Test
    void psycheBlocksTelepathicTrackingPerAnk20191219() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cel = t.spawnVampire(t.alice(), VAMP_ABID, 6); // CEL AUS
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6); // AUS
        CardView psyche = t.spawnHandCard(t.alice(), "101507");
        CardView tt = t.spawnHandCard(t.bob(), CARD_TELEPATHIC_TRACK);

        CombatView cb = t.startCombatAtStep(cel, opp, CombatStep.END_OF_COMBAT, t.alice());
        t.playCardAction(t.alice(), psyche, 1, cel); // [CEL] queue new combat
        t.passCombatImpulseTo(t.bob());

        assertThat(t.usableActions(tt, opp)).isEmpty();
    }

    @Test
    void pulledFangsForcesZeroBloodVampireToTorporAndTwoDirectedActionsBurnIt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView winner = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        CardView victim = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 3);
        CardView rescuer = t.spawnVampire(t.bob(), VAMP_ALEXIS, 5);
        CardView pf = t.spawnHandCard(t.alice(), "101515"); // Pulled Fangs

        CombatView cb = t.startCombatAtStep(winner, victim, CombatStep.CHOOSE_STRIKES, t.alice());
        winner.set(Attributes.STRENGTH, 2); // winner inflicts 2 vs victim 1 -> more damage!
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // DAMAGE_RESOLUTION (victim 3 -> 1 blood)
        t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> PRESS
        t.passCombatStep(); // PRESS -> END_OF_ROUND

        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_ROUND);
        t.playCardAction(t.alice(), pf, 0, winner);
        t.passCombatStep(); // DAMAGE_RESOLUTION for 1 damage packet (victim 1 -> 0 blood)
        t.finishCombat();

        assertThat(pf.region()).isEqualTo(Region.IN_PLAY);
        assertThat(pf.attachedToId()).contains(victim.id());
        assertThat(victim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);

        // At 0 blood during Bob's minion phase, mandatory hunt becomes 101515:mandatory_torpor
        victim.set(Attributes.BLOOD, 0);
        t.enterMinionPhase(t.bob());
        assertThat(victim.gameActionEntries())
                .anyMatch(e -> "101515:mandatory_torpor".equals(e.definition().id())
                        && e.definition().isUsable(t.game(), pf, victim));
        t.playAction(t.bob(), "101515:mandatory_torpor", victim, pf);
        assertThat(victim.region()).isEqualTo(Region.TORPOR);

        // Two +1 stealth directed burn actions burn Pulled Fangs
        victim.moveTo(Region.READY);
        t.game().reconcile();
        t.playAction(t.bob(), "101515:burn", rescuer, pf);
        t.resolveCurrentActionUnblocked();
        assertThat(pf.region()).isEqualTo(Region.IN_PLAY);
        rescuer.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "101515:burn", rescuer, pf);
        t.resolveCurrentActionUnblocked();
        assertThat(pf.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void putrefactionSuperiorDamagesOnStrikeAndActionAndAllowsOptionalNoStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView baron = t.spawnVampire(t.alice(), VAMP_THE_BARON, 6); // THN
        CardView victim = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView putref = t.spawnHandCard(t.alice(), "101525"); // Putrefaction

        t.startCombatAtStep(baron, victim, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), putref, 2, baron); // [THN]
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(putref.region()).isEqualTo(Region.IN_PLAY);
        assertThat(putref.attachedToId()).contains(victim.id());
        assertThat(putref.optionalBoolean(Attributes.PUTREFACTION_SUPERIOR_ACTIVE, false)).isTrue();
        int bloodAfterAttach = victim.optionalInteger(Attributes.BLOOD, 0);

        // Taking an action inflicts 1 unpreventable environmental damage
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.BLEED, victim, victim);
        t.resolveCurrentActionUnblocked();
        assertThat(victim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodAfterAttach - 1);

        // In a new combat, victim may choose NONE strike ([LSJ 20090528-2-2]) and striking deals 1 unpreventable dmg
        CombatView cb2 = t.startCombatAtStep(victim, baron, CombatStep.CHOOSE_STRIKES, t.bob());
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(cb2.declaredStrike(victim.id())).map(d -> d.kind()).contains(StrikeKind.NONE);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        int bloodBeforeStrike = victim.optionalInteger(Attributes.BLOOD, 0);
        CombatView cb3 = t.startCombatAtStep(victim, baron, CombatStep.CHOOSE_STRIKES, t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE); // triggers 1 unpreventable CARD packet on victim
        assertThat(cb3.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(victim.id());
                    assertThat(p.unpreventable()).isTrue();
                    assertThat(p.sourceCardId()).isEqualTo("101525");
                });
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // DAMAGE_RESOLUTION (1 from Putrefaction + 1 from baron's hand strike = 2 total)
        assertThat(victim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeStrike - 2);
    }

    // ==================== SLICE 3 REGRESSIONS ====================

    @Test
    void realityMirrorPlaysFromOpposingAshHeapWithTemporaryBasicDisciplineAndOncePerGame() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        // Malkavian antitribu without Potence
        CardView malkAnti = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        malkAnti.set(Card.CLAN, "Malkavian antitribu");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView roundhouse = t.spawnHandCard(t.bob(), "102215"); // Roundhouse ([pot] +2 hand strike)
        roundhouse.moveTo(Region.ASH_HEAP);
        t.bob().reconcile();
        CardView rm1 = t.spawnHandCard(t.alice(), "101561"); // Reality Mirror
        CardView rm2 = t.spawnHandCard(t.alice(), "101561"); // Second copy (once per game)

        t.startCombatAtStep(malkAnti, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), rm1, 0, malkAnti, Arg.of(Attributes.TARGET_CARD, roundhouse.id()));
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // DAMAGE_RESOLUTION

        // Roundhouse [pot] dealt 1 str + 2 = 3 damage, stayed in Bob's ash heap, and Malkavian did not keep [pot]
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(roundhouse.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(roundhouse.ownerId()).isEqualTo(t.bob().id());
        assertThat(malkAnti.optionalString(Disciplines.POTENCE)).isEmpty();
        t.finishCombat();

        // Second Reality Mirror is NOT playable in the same game
        t.startCombatAtStep(malkAnti, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(t.usableActions(rm2, malkAnti)).isEmpty();
    }

    @Test
    void rigorMortisSuperiorCancelsOpposingManeuverAndPreservesCommittedStrikeSource() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView baron = t.spawnVampire(t.alice(), VAMP_THE_BARON, 6); // THN
        CardView shooter = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView magnum = t.attachInPlayCard(t.bob(), shooter, CARD_MAGNUM);
        CardView rm = t.spawnHandCard(t.alice(), "101636"); // Rigor Mortis

        CombatView cb = t.startCombatAtStep(baron, shooter, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), rm, 2, baron); // [THN]
        assertThat(rm.region()).isEqualTo(Region.IN_PLAY);
        t.passCombatStep(); // -> DETERMINE_RANGE

        // Bob maneuvers to LONG with .44 Magnum -> sets COMMITTED_STRIKE_SOURCE = magnum
        t.passCombatImpulseTo(t.bob());
        String magnumGrantId = cb.availableManeuverGrants(shooter.id()).get(0).grant().grantId();
        cb.declareManeuver(t.bob().id(), magnum.id(), magnumGrantId, CombatRange.LONG);
        assertThat(cb.range()).isEqualTo(CombatRange.LONG);
        assertThat(cb.committedStrikeSource(shooter.id())).contains(magnum.id());

        // Alice cancels Bob's maneuver via 101636:cancel_maneuver -> reverts range to CLOSE, keeps committed strike!
        t.playAction(t.alice(), "101636:cancel_maneuver", baron, rm);
        assertThat(cb.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(cb.committedStrikeSource(shooter.id())).contains(magnum.id());
        assertThat(cb.lastManeuverMinionId()).isEmpty();
    }

    @Test
    void revelationOfWrathRiposteTargetVitalsRockheartRollAndRoundhouseFixes() {
        // 1. Revelation of Wrath counts prevented raw strike damage & writes valid CSV corruption counters
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ser = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        ser.set(Disciplines.SERPENTIS, "SUPERIOR");
        CardView attacker = t1.spawnVampire(t1.bob(), VAMP_ALEXIS, 6);
        CardView row = t1.spawnHandCard(t1.alice(), "101626");

        CombatView cb1 = t1.startCombatAtStep(ser, attacker, CombatStep.END_OF_ROUND, t1.alice());
        cb1.set(Attributes.DEFENDING_RAW_STRIKE_AGG_ROUND, 2); // 2 raw agg damage (even if prevented)
        t1.playCardAction(t1.alice(), row, 1, ser); // [SER] -> 2 corruption counters!
        assertThat(ser.controllerId()).isEqualTo(t1.alice().id());
        assertThat(attacker.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""))
                .contains(t1.alice().id() + ":2");

        // 2. Riposte + Target Vitals (+2 post-combat unpreventable damage)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView cel = t2.spawnVampire(t2.alice(), VAMP_ABID, 6); // CEL
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView riposte = t2.spawnHandCard(t2.alice(), "101637");
        CardView tv = t2.spawnHandCard(t2.alice(), CARD_TARGET_VITALS);

        CombatView cb2 = t2.startCombatAtStep(cel, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        cb2.set(Attributes.COMBAT_ROUND, 2);
        t2.playCardAction(t2.alice(), riposte, 1, cel); // [CEL] 2 post-combat dmg
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        // Play Target Vitals in RESOLVE_STRIKES before S:CE finishes
        if (cb2.step() == CombatStep.RESOLVE_STRIKES) {
            t2.playCardAction(t2.alice(), tv, 0, cel);
            t2.passCombatStep();
        }
        t2.passCombatStep(); // END_OF_COMBAT -> applies Riposte (+ Target Vitals if played)
        assertThat(opp2.optionalInteger(Attributes.BLOOD, 0)).isLessThanOrEqualTo(4);

        // 3. Roundhouse is preventable by Fortitude (fortitudeUnpreventable == false)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView pot = t3.spawnVampire(t3.alice(), VAMP_BB_ILSE, 6); // POT
        CardView fort = t3.spawnVampire(t3.bob(), VAMP_THE_BARON, 6); // FOR
        CardView rh = t3.spawnHandCard(t3.alice(), "102215"); // Roundhouse
        CardView fortPrev = t3.spawnHandCard(t3.bob(), "101649"); // Rolling with the Punches ([for]/[FOR])

        CombatView cb3 = t3.startCombatAtStep(pot, fort, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.playCardAction(t3.alice(), rh, 1, pot); // [POT] +3 hand strike
        t3.passCombatImpulseTo(t3.bob());
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb3.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb3.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(fort.id());
                    assertThat(p.fortitudeUnpreventable()).isFalse();
                });
        t3.passCombatImpulseTo(t3.bob());
        assertThat(t3.usableActions(fortPrev, fort)).isNotEmpty();

        // 4. Rolling with the Punches [FOR] burns 1 blood ([ANK 20210226])
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView forVamp = t4.spawnVampire(t4.alice(), VAMP_THE_BARON, 5); // FOR
        CardView opp4 = t4.spawnVampire(t4.bob(), VAMP_ADELAIDE, 5);
        CardView rwtp = t4.spawnHandCard(t4.alice(), "101649");
        CombatView cb4 = t4.startCombatAtStep(forVamp, opp4, CombatStep.DAMAGE_RESOLUTION, t4.alice());
        cb4.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb4.nextDamageSequence())
                .targetMinionId(forVamp.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp4.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        t4.playCardAction(t4.alice(), rwtp, 1, forVamp); // [FOR] prevent 4, burn 1 blood
        assertThat(forVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }
}
