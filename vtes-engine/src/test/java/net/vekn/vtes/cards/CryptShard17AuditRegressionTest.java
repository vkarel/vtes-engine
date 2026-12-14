package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsSaToSe;
import net.vekn.vtes.cards.crypt.CryptCardsShToSz;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.TriggerEvent;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, and UNTESTED_ONLY finding
 * from the Crypt Shard 17 ({@code CryptCardsSaToSe.java} &amp; {@code CryptCardsShToSz.java},
 * 135 cards) audit.
 */
class CryptShard17AuditRegressionTest {

    private static final String VAMP_LASOMBRA = "201247";       // Saul Meira (Sabbat Lasombra cap 8)
    private static final String VAMP_TZIMISCE = "201688";       // Susie Kano (Anarch Tzimisce cap 3)
    private static final String VAMP_TREMERE = "201238";        // Sarah Cobbler (Camarilla Tremere cap 4)
    private static final String VAMP_TREMERE_ANTI = "201261";   // Selena (Sabbat Tremere antitribu cap 6)
    private static final String VAMP_MINISTRY = "201293";       // Sisocharis (Independent Ministry cap 4)
    private static final String VAMP_PRINCE = "201292";         // Sir Walter Nash (Camarilla Ventrue Prince cap 7)
    private static final String VAMP_BISHOP = "201228";         // Samantha (Sabbat Bishop cap 10)
    private static final String VAMP_CAP_2 = "201231";          // Samson (Sabbat cap 2)
    private static final String VAMP_CAP_3 = "201276";          // Shannon Price (Sabbat cap 3)
    private static final String VAMP_CAP_4 = "201275";          // Shane Grimald (Sabbat cap 4)
    private static final String VAMP_CAP_10 = "201312";         // Stanislava (Camarilla Inner Circle cap 11)
    private static final String VAMP_ANARCH = "201612";         // Siarhei Levchenko (Anarch Brujah cap 5)
    private static final String IMBUED_ANNA = "200102";         // Anna "Dictatrix11" Suljic (Imbued)

    private static final String ALLY_MORTAL = "100298";         // Carlton Van Wyk (Mortal Ally)
    private static final String ALLY_LASOMBRA = "100014";       // Abyssal Hunter (Lasombra Ally)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Weapon Equipment)
    private static final String CARD_CAMERA_PHONE = "100287";   // Camera Phone (Electronic Equipment)
    private static final String CARD_CARFAX_ABBEY = "100297";   // Carfax Abbey (Anarch Master, 2 pool)
    private static final String CARD_OPEN_WAR = "101324";       // Open War (Baron Action)
    private static final String CARD_CHANTRY = "100329";        // Chantry (Tremere Master Location)
    private static final String CARD_LIFE_BOON = "101103";      // Life Boon (Master Boon, OOT)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_LEGAL_MANIP = "101089";    // Legal Manipulations ([pre] Bleed Action)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_ENHANCED_SENSES = "100644"; // Enhanced Senses ([aus] Reaction)
    private static final String CARD_GUARDIAN_VIGIL = "100868"; // Guardian Vigil ([aus]/[cel]/[for] Reaction)
    private static final String CARD_MALEFICIA = "101149";      // Maleficia (Discipline Master, 0 cap)
    private static final String CARD_AUSPEX_DISC = "100114";    // Auspex (Discipline Master, +1 cap)
    private static final String CARD_GHOUL_RETAINER = "100819"; // Ghoul Retainer (Retainer, 2 pool)
    private static final String CARD_RUTORS_HAND = "101668";    // Rutor's Hand (Action)

    @Test
    void testP0SelfAssignmentSalingerShilohAndSpiridonas() {
        // 1. Salinger (201225): self-only enter_combat vs Lasombra or Tzimisce
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView salinger = t1.spawnVampire(t1.alice(), "201225", 9);
        CardView allyVamp = t1.spawnVampire(t1.alice(), VAMP_CAP_4, 4);
        CardView bobLasombra = t1.spawnVampire(t1.bob(), VAMP_LASOMBRA, 8);
        t1.enterMinionPhase(t1.alice());
        assertThat(salinger.usableGameActions().stream().map(a -> a.id())).contains("201225:enter_combat");
        assertThat(allyVamp.usableGameActions().stream().map(a -> a.id())).doesNotContain("201225:enter_combat");
        t1.playAction(t1.alice(), "201225:enter_combat", salinger, salinger,
                Arg.of(Attributes.TARGET_MINION, bobLasombra));
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.game().view().currentCombat()).isPresent();
        t1.currentCombat().enterEndOfCombat();
        t1.finishCombat();

        // 2. Shiloh Marie, Vengeance (201284): self-only enter_combat vs younger vampire
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView shiloh = t2.spawnVampire(t2.alice(), "201284", 6);
        CardView otherAlice = t2.spawnVampire(t2.alice(), VAMP_CAP_4, 4);
        CardView bobYounger = t2.spawnVampire(t2.bob(), VAMP_CAP_3, 3);
        t2.enterMinionPhase(t2.alice());
        assertThat(shiloh.usableGameActions().stream().map(a -> a.id())).contains("201284:enter_combat");
        assertThat(otherAlice.usableGameActions().stream().map(a -> a.id())).doesNotContain("201284:enter_combat");
        t2.playAction(t2.alice(), "201284:enter_combat", shiloh, shiloh,
                Arg.of(Attributes.TARGET_MINION, bobYounger));
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.game().view().currentCombat()).isPresent();
        t2.currentCombat().enterEndOfCombat();
        t2.finishCombat();

        // 3. Spiridonas (201310): self-only burn_for_bleed (X+2 blood -> +X bleed), pre-resolution & impulse guarded
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView spiridonas = t3.spawnVampire(t3.alice(), "201310", 9);
        CardView otherVamp = t3.spawnVampire(t3.alice(), VAMP_CAP_4, 4);
        t3.enterMinionPhase(t3.alice());
        ActionView bleed = t3.declareBleed(t3.alice(), spiridonas);
        assertThat(spiridonas.usableGameActions().stream().map(a -> a.id())).contains("201310:burn_for_bleed");
        assertThat(otherVamp.usableGameActions().stream().map(a -> a.id())).doesNotContain("201310:burn_for_bleed");
        // Blocked when impulse passed to defender
        t3.passActionImpulse(t3.alice());
        assertThat(spiridonas.usableGameActions().stream().map(a -> a.id())).doesNotContain("201310:burn_for_bleed");
        // Return impulse to alice via defender pass
        t3.passActionImpulse(t3.bob());
        bleed.set(Attributes.IMPULSE_PLAYER, t3.alice().id());
        t3.game().view().setWindow(GameWindow.ACTION_DECLARATION);
        t3.playAction(t3.alice(), "201310:burn_for_bleed", spiridonas, spiridonas,
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(spiridonas.blood()).isEqualTo(5); // 9 - (2 + 2)
        assertThat(bleed.bleedAmount()).isEqualTo(3); // 1 + 2
    }

    @Test
    void testStubSaToSeSalvadorSaulotSayshilaSchuylerSeanRycekSennadurekSerenAndServius() {
        // 1. Salvador Garcia (201226): -1 blood/pool on cards requiring Anarch or Baron
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView salvador = t.spawnVampire(t.alice(), "201226", 7);
        CardView aliceAnarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 5);
        CardView aliceCam = t.spawnVampire(t.alice(), VAMP_TREMERE, 4);
        Card carfax = t.game().cards().byId(CARD_CARFAX_ABBEY);
        Card openWar = t.game().cards().byId(CARD_OPEN_WAR);
        var carfaxCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), carfax, null, GameActionType.MASTER, null, t.alice(), null, 0, 2, 0, 0));
        assertThat(carfaxCost.poolCost()).isEqualTo(1);
        var baronCostAnarch = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), openWar, null, GameActionType.ACTION, aliceAnarch, t.alice(), null, 1, 0, 0, 0));
        assertThat(baronCostAnarch.bloodCost()).isZero();
        var baronCostCam = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), openWar, null, GameActionType.ACTION, aliceCam, t.alice(), null, 1, 0, 0, 0));
        assertThat(baronCostCam.bloodCost()).isEqualTo(1);
        salvador.moveTo(Region.TORPOR);
        var carfaxTorpor = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), carfax, null, GameActionType.MASTER, null, t.alice(), null, 0, 2, 0, 0));
        assertThat(carfaxTorpor.poolCost()).isEqualTo(2);
        salvador.moveTo(Region.READY);

        // 2. Saulot, The Wanderer (201248): Baali damage -> 0; unlock move 2 blood to ready/torpor/uncontrolled
        CardView saulot = t.spawnVampire(t.alice(), "201248", 11);
        CardView baali = t.spawnVampire(t.bob(), "201240", 5); // Sargon (Baali)
        int saulotBefore = saulot.blood();
        MinionActionResolvers.inflictNonCombatDamage(t.game(), baali, saulot, 3, false);
        assertThat(saulot.blood()).isEqualTo(saulotBefore);
        DamagePacket baaliPacket = DamagePacket.builder()
                .packetId(1).targetMinionId(saulot.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(baali.id()).damageType(DamageType.NORMAL).initialAmount(2).build();
        assertThat(CombatModifier.isImmuneToDamage(t.game(), null, baaliPacket, saulot)).isTrue();
        CardView uncVamp = t.spawnUncontrolled(t.alice(), VAMP_CAP_4, 1);
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201248:unlock_move_blood", t.alice(), saulot,
                Arg.of(Attributes.TARGET_MINION, uncVamp));
        assertThat(saulot.blood()).isEqualTo(9);
        assertThat(uncVamp.blood()).isEqualTo(3);

        // 3. Sayshila (201250): polling lock -> +2 votes to another controlled titled vampire; forbids opposing press to continue
        CardView sayshila = t.spawnVampire(t.alice(), "201250", 7);
        CardView alicePrince = t.spawnVampire(t.alice(), VAMP_PRINCE, 7);
        CombatView sayCombat = t.startStandaloneCombat(sayshila, baali);
        assertThat(sayCombat.isPressToContinueForbidden(baali.id())).isTrue();
        assertThat(sayCombat.isPressToContinueForbidden(sayshila.id())).isFalse();
        sayCombat.enterEndOfCombat();
        t.finishCombat();

        t.enterMinionPhase(t.alice());
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.playAction(t.alice(), CARD_ANCILLA, alicePrince, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        int princeBase = ref.totalVotesForMinion(alicePrince);
        t.playAction(t.alice(), "201250:polling_lock_votes", t.alice(), sayshila,
                Arg.of(Attributes.TARGET_MINION, alicePrince));
        assertThat(sayshila.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(alicePrince)).isEqualTo(princeBase + 2);

        // 4. Sean Rycek (201255): polling lock or burn 1 blood for +2 votes; +1 stealth D action burns a boon
        CardView sean = t.spawnVampire(t.alice(), "201255", 4);
        int seanVotesBefore = ref.totalVotesForMinion(sean);
        t.playAction(t.alice(), "201255:polling_votes", t.alice(), sean,
                Arg.of(Attributes.OPTION, "burn_blood"));
        assertThat(sean.blood()).isEqualTo(3);
        assertThat(ref.totalVotesForMinion(sean)).isEqualTo(seanVotesBefore + 2);
        // Once per referendum
        assertThat(t.game().gameActionDefinitions().byId("201255:polling_votes")
                .isUsable(t.game(), sean, t.alice())).isFalse();
        t.resolveReferendumFor(t.alice(), alicePrince);

        CardView boonInPlay = t.spawnInPlayCard(t.bob(), CARD_LIFE_BOON);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201255:burn_boon", sean, sean,
                Arg.of(Attributes.TARGET_CARD, boonInPlay));
        t.resolveCurrentActionUnblocked();
        assertThat(boonInPlay.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Schuyler (201252): when blocked, prey moves library card from ash heap to top of library before block resolution
        CardView schuyler = t.spawnVampire(t.alice(), "201252", 1);
        while (t.bob().hand().size() < t.bob().effectiveHandSize()) {
            t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        }
        CardView bobAshLib = t.spawnAshHeapCard(t.bob(), CARD_BLOOD_DOLL);
        CardView bobLibExisting = t.spawnLibraryCard(t.bob(), CARD_MAGNUM);
        bobLibExisting.set(Attributes.INDEX, 0);
        t.bob().reconcile();
        t.declareBleed(t.alice(), schuyler);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), baali);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        t.playAction(t.bob(), "201252:prey_return_card", t.bob(), schuyler,
                Arg.of(Attributes.TARGET_CARD, bobAshLib));
        assertThat(bobAshLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(bobAshLib.optionalInteger(Attributes.INDEX, -1)).isZero();
        t.game().view().clearCurrentAction();

        // 6. Sennadurek (201263): another Methuselah loses Edge on another player's turn -> unlocks & peeks hand
        CardView sennadurek = t.spawnVampire(t.alice(), "201263", 6);
        sennadurek.set(Attributes.LOCKED, true);
        t.spawnHandCard(t.bob(), CARD_MAGNUM);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().setEdgeHolder(t.bob().id());
        t.game().view().setEdgeHolder(t.carol().id());
        assertThat(sennadurek.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(sennadurek.optionalString(Attributes.SENNADUREK_REVEALED_HAND)).isPresent();
        // Does NOT unlock on Sennadurek's controller's own turn
        sennadurek.set(Attributes.LOCKED, true);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().clearEdge();
        assertThat(sennadurek.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 7. Seren Sukardi (201265): conditional torpor strike on round 2+ after long range & 0 damage taken
        CardView seren = t.spawnVampire(t.alice(), "201265", 7);
        CardView victim = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        CombatView serenCombat = t.startStandaloneCombat(seren, victim);
        assertThat(serenCombat.legalStrikeCandidates(seren.id()).stream()
                .map(StrikeCandidate::strikeDefinitionId)).doesNotContain("201265:combat");
        serenCombat.setRange(CombatRange.LONG);
        serenCombat.startNewRoundFromEndOfCombat();
        assertThat(serenCombat.round()).isEqualTo(2);
        assertThat(serenCombat.prevRoundRange()).contains(CombatRange.LONG);
        assertThat(serenCombat.legalStrikeCandidates(seren.id()).stream()
                .map(StrikeCandidate::strikeDefinitionId)).contains("201265:combat");
        serenCombat.enterEndOfCombat();
        t.finishCombat();

        // 8. Servius Marius Pustula (201268): global +X hand size per ready vampire with capacity > 7
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        int baseAliceHand = t8.alice().effectiveHandSize();
        int baseBobHand = t8.bob().effectiveHandSize();
        t8.spawnVampire(t8.alice(), "201268", 10); // Servius (cap 10 > 7)
        t8.spawnVampire(t8.bob(), VAMP_CAP_10, 11); // Stanislava (cap 11 > 7)
        t8.spawnVampire(t8.bob(), VAMP_CAP_4, 4);   // cap 4 (<= 7)
        assertThat(t8.alice().effectiveHandSize()).isEqualTo(baseAliceHand + 1);
        assertThat(t8.bob().effectiveHandSize()).isEqualTo(baseBobHand + 1);
    }

    @Test
    void testStubShToSzShaEnnuShahidShasaSolomonSonjaBlueSpiderSundervereAndSylvie() {
        // 1. Sha-Ennu (201270): vampires with capacity <= 3 cannot block Sha-Ennu
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView shaEnnu = t.spawnVampire(t.alice(), "201270", 11);
        CardView bobCap3 = t.spawnVampire(t.bob(), VAMP_CAP_3, 3);
        CardView bobCap4 = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        t.enterMinionPhase(t.alice());
        ActionView shaBleed = t.declareBleed(t.alice(), shaEnnu);
        assertThat(shaBleed.isBlockingForbidden(bobCap3)).isTrue();
        assertThat(shaBleed.isBlockingForbidden(bobCap4)).isFalse();
        t.resolveCurrentActionUnblocked();

        // 2. Shahid (201273): during another Methuselah's unlock phase (even in torpor), lock for +X hand size
        CardView shahid = t.spawnVampire(t.alice(), "201273", 7);
        shahid.moveTo(Region.TORPOR);
        shahid.set(Attributes.LOCKED, false);
        t.enterUnlockPhase(t.bob()); // Bob has 2 ready minions (bobCap3, bobCap4)
        int aliceHandBefore = t.alice().effectiveHandSize();
        t.playAction(t.alice(), "201273:unlock_hand_size", t.alice(), shahid);
        assertThat(shahid.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(aliceHandBefore + 2);

        // 3. Shasa Abu Badr (201277): +1 bleed with [pre] action card, 0 on plain bleed
        CardView shasa = t.spawnVampire(t.alice(), "201277", 5);
        CardView legalManip = t.spawnHandCard(t.alice(), CARD_LEGAL_MANIP);
        t.enterMinionPhase(t.alice());
        ActionView plainBleed = t.declareBleed(t.alice(), shasa);
        assertThat(plainBleed.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        shasa.set(Attributes.LOCKED, false);
        String legalId = t.game().cards().byId(CARD_LEGAL_MANIP)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(t.alice(), legalId, shasa, legalManip);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(4); // Legal Manipulations [PRE] (3) + Shasa (1)
        t.resolveCurrentActionUnblocked();

        // 4. Solomon Batanea (201305): spend 2 transfers in influence phase to move 1 blood from prey uncontrolled to prey pool
        CardView solomon = t.spawnVampire(t.alice(), "201305", 5);
        CardView bobUnc = t.spawnUncontrolled(t.bob(), VAMP_CAP_4, 3);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.alice().set(Attributes.TRANSFERS, 4);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "201305:drain_prey_uncontrolled", t.alice(), solomon,
                Arg.of(Attributes.TARGET_MINION, bobUnc));
        assertThat(t.alice().transfers()).isEqualTo(2);
        assertThat(bobUnc.blood()).isEqualTo(2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);

        // 5. Sonja Blue (201306): all 5 abilities
        CardTestHarness ts = CardTestHarness.threePlayer();
        CardView sonja = ts.spawnUncontrolled(ts.alice(), "201306", 5);
        ts.enterPhase(ts.alice(), Phase.INFLUENCE);
        int alicePoolBeforeSonja = ts.alice().pool();
        sonja.moveTo(Region.READY);
        assertThat(ts.alice().pool()).isEqualTo(alicePoolBeforeSonja + 4);
        // Remove title D action
        CardView bobPrince = ts.spawnVampire(ts.bob(), VAMP_PRINCE, 7);
        ts.enterMinionPhase(ts.alice());
        ts.playAction(ts.alice(), "201306:remove_title", sonja, sonja,
                Arg.of(Attributes.TARGET_MINION, bobPrince));
        ts.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasAnyActualTitle().test(ts.game(), bobPrince)).isFalse();
        // Block as ally (can block Stanislava cannotBeBlockedByAllies as vampire; can block Sha-Ennu cap<=3 as ally!)
        CardView bobStan = ts.spawnVampire(ts.bob(), VAMP_CAP_10, 11);
        ts.enterMinionPhase(ts.bob());
        ActionView stanBleed = ts.declareBleed(ts.bob(), bobStan);
        assertThat(stanBleed.isBlockingForbidden(sonja)).isFalse();
        CardView bobShaEnnu = ts.spawnVampire(ts.bob(), "201270", 11);
        ts.resolveCurrentActionUnblocked();
        sonja.set(Attributes.CAPACITY, 3);
        ActionView shaAction = ts.declareBleed(ts.bob(), bobShaEnnu);
        assertThat(shaAction.isBlockingForbidden(sonja)).isFalse();
        ts.resolveCurrentActionUnblocked();
        sonja.set(Attributes.CAPACITY, 5);
        // Predator steals Sonja during prey's discard phase (Alice -> prey Bob -> prey Carol, so Alice's predator is Carol)
        ts.enterDiscardPhase(ts.bob());
        int carolPoolBefore = ts.carol().pool();
        ts.playAction(ts.carol(), "201306:predator_steal", ts.carol(), sonja);
        assertThat(ts.carol().pool()).isEqualTo(carolPoolBefore - 1);
        assertThat(sonja.controllerId()).isEqualTo(ts.carol().id());
        // Leaving play (contesting OR burning) removes Sonja from game [LSJ 20070829-2]
        CardView sonja2 = ts.spawnUncontrolled(ts.bob(), "201306", 5);
        ts.enterPhase(ts.bob(), Phase.INFLUENCE);
        int bobPoolBeforeSonja2 = ts.bob().pool();
        sonja2.moveTo(Region.READY);
        assertThat(ts.bob().pool()).isEqualTo(bobPoolBeforeSonja2 + 4);
        ts.game().checkContest(sonja2);
        assertThat(sonja.region()).isEqualTo(Region.REMOVED);
        assertThat(sonja2.region()).isEqualTo(Region.REMOVED);

        // 6. Spider (201308): steal weapon strike + burn 1 blood if blocked & blocker still ready at end of action
        CardTestHarness tsp = CardTestHarness.twoPlayer();
        CardView spider = tsp.spawnVampire(tsp.alice(), "201308", 6);
        CardView bobWielder = tsp.spawnVampire(tsp.bob(), VAMP_CAP_4, 4);
        CardView magnum = tsp.spawnInPlayCard(tsp.bob(), CARD_MAGNUM);
        bobWielder.attachView(magnum);
        CombatView spCombat = tsp.startCombatAtStep(spider, bobWielder, CombatStep.CHOOSE_STRIKES, tsp.alice());
        tsp.chooseStrikeDefinition(tsp.alice(), StrikeKind.SPECIAL, "201308:combat");
        tsp.chooseStrike(tsp.bob(), StrikeKind.HAND_STRIKE);
        assertThat(magnum.attachedToId()).contains(spider.id());
        spCombat.enterEndOfCombat();
        tsp.finishCombat();
        // Blocked action drawback: Spider burns 1 blood if blocker still ready at end of action
        spider.set(Attributes.LOCKED, false);
        bobWielder.set(Attributes.LOCKED, false);
        int spiderBloodBefore = spider.blood();
        tsp.enterMinionPhase(tsp.alice());
        CombatView blockCombat = tsp.bleedAndBlock(tsp.alice(), spider, tsp.bob(), bobWielder);
        blockCombat.enterEndOfCombat();
        tsp.finishCombat();
        assertThat(spider.blood()).isEqualTo(spiderBloodBefore - 1);

        // 7. Sundervere, The Devil Brahmin (201324): burn 1 blood for +1 bleed; controller burns 1 pool when Sundervere burned
        CardTestHarness tsu = CardTestHarness.twoPlayer();
        CardView sundervere = tsu.spawnVampire(tsu.alice(), "201324", 8);
        tsu.enterMinionPhase(tsu.alice());
        ActionView sunBleed = tsu.declareBleed(tsu.alice(), sundervere);
        assertThat(sunBleed.bleedAmount()).isEqualTo(2); // innate +1 bleed
        tsu.playAction(tsu.alice(), "201324:burn_for_bleed", tsu.alice(), sundervere);
        assertThat(sunBleed.bleedAmount()).isEqualTo(3);
        assertThat(sundervere.blood()).isEqualTo(7);
        tsu.resolveCurrentActionUnblocked();
        int alicePoolPreBurn = tsu.alice().pool();
        tsu.pushAndHandle(Events.changeMinionRegion(sundervere.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        assertThat(tsu.alice().pool()).isEqualTo(alicePoolPreBurn - 1);

        // 8. Sylvie Helgon (201330): discard political action card (with replacement draw) for +1 stealth or +1 intercept
        CardTestHarness tsy = CardTestHarness.twoPlayer();
        CardView sylvie = tsy.spawnVampire(tsy.alice(), "201330", 9);
        CardView pol1 = tsy.spawnHandCard(tsy.alice(), CARD_ANCILLA);
        CardView libCard = tsy.spawnLibraryCard(tsy.alice(), CARD_BLOOD_DOLL);
        tsy.enterMinionPhase(tsy.alice());
        ActionView syBleed = tsy.declareBleed(tsy.alice(), sylvie);
        int stealthBefore = syBleed.stealth();
        tsy.playAction(tsy.alice(), "201330:discard_pol_stealth_intercept", tsy.alice(), sylvie,
                Arg.of(Attributes.TARGET_CARD, pol1));
        assertThat(pol1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.HAND); // replaced!
        assertThat(syBleed.stealth()).isEqualTo(stealthBefore + 1);
        tsy.resolveCurrentActionUnblocked();
    }

    @Test
    void testP1SaToSeAuditFixes() {
        // 1. Saankaláxt (201786): variableBloodCost(1) + transferEquipmentOrRetainer
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView saank = t.spawnVampire(t.alice(), "201786", 7);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        CardView bobEq = t.spawnInPlayCard(t.bob(), CARD_MAGNUM);
        bobVamp.attachView(bobEq);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201786:steal_equipment", saank, saank, Arg.of(Attributes.TARGET_CARD, bobEq));
        t.resolveCurrentActionUnblocked();
        assertThat(saank.blood()).isEqualTo(6);
        assertThat(bobEq.attachedToId()).contains(saank.id());

        // 2. Sabine Lafitte (201217): rejects Tremere non-vampire location (Chantry), transfers to Tremere vampire
        CardView sabine = t.spawnVampire(t.alice(), "201217", 4);
        t.spawnInPlayCard(t.alice(), CARD_CHANTRY);
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("201217:unlock_blood")
                .isUsable(t.game(), sabine, t.alice())).isFalse();
        CardView aliceTremere = t.spawnVampire(t.alice(), VAMP_TREMERE, 2);
        t.playAction(t.alice(), "201217:unlock_blood", t.alice(), sabine,
                Arg.of(Attributes.TARGET_MINION, aliceTremere));
        assertThat(aliceTremere.blood()).isEqualTo(3);

        // 3. Sakhar (201685): fail-to-find search legal with 0 equipment in library
        CardView sakhar = t.spawnVampire(t.alice(), "201685", 6);
        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("201685:search_equipment")
                .isUsable(t.game(), sakhar)).isTrue();

        // 4. Santaleous (201235): canceled Master STILL pays pool cost ([LSJ 20090601-2])
        CardView santaleous = t.spawnVampire(t.alice(), "201235", 9);
        CardView bobMaster = t.spawnHandCard(t.bob(), CARD_CARFAX_ABBEY); // 2 pool
        t.spawnVampire(t.bob(), VAMP_ANARCH, 5);
        t.enterMasterPhase(t.bob(), 1);
        int bobPoolBeforeCancel = t.bob().pool();
        String carfaxActionId = t.game().cards().byId(CARD_CARFAX_ABBEY)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.chooseAction(t.bob(), carfaxActionId, t.bob(), bobMaster);
        int cancelGuard = 0;
        while (!t.alice().id().equals(t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElse(null))
                && cancelGuard++ < 5) {
            UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
            t.pushAndHandle(Events.passCancelPriority(prio));
        }
        t.playAction(t.alice(), "201235:cancel_master", t.alice(), santaleous);
        assertThat(santaleous.blood()).isEqualTo(6);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeCancel - 2);

        // 5. Saqqaf (201236): does NOT trigger on non-[ser] action + [ser] modifier
        CardView saqqaf = t.spawnVampire(t.alice(), "201236", 9);
        t.enterMinionPhase(t.alice());
        int alicePoolBeforeSaq = t.alice().pool();
        ActionView saqBleed = t.declareBleed(t.alice(), saqqaf);
        saqBleed.set(Attributes.ACTION_DISCIPLINES_USED, "Serpentis");
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeSaq);
        assertThat(saqqaf.optionalBoolean(CryptCardsSaToSe.SAQQAF_POOL_USED, false)).isFalse();

        // 6. Sarrasine (ADV) (201243): targets prey's vampire in TORPOR
        CardView sarrasineAdv = t.spawnVampire(t.alice(), "201243", 8);
        sarrasineAdv.set(Attributes.MERGED, true);
        CardView bobTorpor = t.spawnVampire(t.bob(), VAMP_CAP_2, 2);
        bobTorpor.moveTo(Region.TORPOR);
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201243:merged_unlock_corruption", t.alice(), sarrasineAdv,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(MinionActionResolvers.corruptionCounters(bobTorpor, t.alice().id())).isEqualTo(1);

        // 7. Sascha Vykos (ADV) (201245): city is "Washington, D.C."; merged Cardinal replaces Archbishop
        Card saschaAdvCard = t.game().cards().byId("201245");
        assertThat(saschaAdvCard.get(Card.CITY)).isEqualTo("Washington, D.C.");
        CardView saschaAdv = t.spawnVampire(t.alice(), "201245", 8);
        saschaAdv.set(Attributes.MERGED, true);
        assertThat(saschaAdv.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.CARDINAL);
        // Changing sect away from Sabbat removes merged Cardinal
        saschaAdv.set(Attributes.SECT, Sect.CAMARILLA);
        assertThat(saschaAdv.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.ARCHBISHOP);

        // 8. Sébastien Goulet (201257) merged on ADV (201258): discount still works on merged 201258
        CardView sebAdv = t.spawnVampire(t.alice(), "201258", 8);
        sebAdv.set(Attributes.MERGED, true);
        sebAdv.set(Attributes.MERGED_CARD_ID, "201257");
        Card ghoulCard = t.game().cards().byId(CARD_GHOUL_RETAINER);
        var sebCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), ghoulCard, null, GameActionType.ACTION, sebAdv, t.alice(), null, 0, 2, 0, 0));
        assertThat(sebCost.poolCost()).isEqualTo(1);

        // 9. Seraphina (201686): blood capped at vampire capacity; ally respects dynamic STARTING_LIFE
        CardView seraphina = t.spawnVampire(t.alice(), "201686", 8);
        CardView aliceCap4 = t.spawnVampire(t.alice(), VAMP_CAP_4, 3);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201686:add_blood_or_life", seraphina, seraphina,
                Arg.of(Attributes.TARGET_MINION, aliceCap4));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceCap4.blood()).isEqualTo(4); // capped at capacity 4, not 5!

        // 10. Sergei Voshkov (201267): free hand peek with 0 blood; discard triggers replacement draw
        CardTestHarness tsg = CardTestHarness.twoPlayer();
        CardView bobAct = tsg.spawnVampire(tsg.alice(), VAMP_CAP_4, 4);
        CardView sergei = tsg.spawnVampire(tsg.bob(), "201267", 0); // 0 blood!
        CardView actionInHand = tsg.spawnHandCard(tsg.alice(), CARD_LEGAL_MANIP);
        CardView aliceLib = tsg.spawnLibraryCard(tsg.alice(), CARD_BLOOD_DOLL);
        tsg.enterMinionPhase(tsg.alice());
        tsg.declareBleed(tsg.alice(), bobAct);
        tsg.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tsg.declareBlock(tsg.bob(), sergei);
        tsg.passActionImpulse(tsg.bob());
        tsg.declareBlocked(tsg.alice());
        assertThat(tsg.game().gameActionDefinitions().byId("201267:block_discard_action")
                .isUsable(tsg.game(), sergei, tsg.bob())).isTrue();
        // Give 1 blood and discard with replacement
        sergei.set(Attributes.BLOOD, 1);
        tsg.playAction(tsg.bob(), "201267:block_discard_action", tsg.bob(), sergei,
                Arg.of(Attributes.TARGET_CARD, actionInHand));
        assertThat(actionInHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceLib.region()).isEqualTo(Region.HAND); // replaced!

        // 11. Seterpenre (201269): contested enter-play works [LSJ 20080526]; Maleficia does not reduce cap below 10
        CardTestHarness tset = CardTestHarness.twoPlayer();
        CardView set1 = tset.spawnVampire(tset.alice(), "201269", 10);
        CardView maleficia = tset.spawnInPlayCard(tset.alice(), CARD_MALEFICIA);
        set1.attachView(maleficia);
        assertThat(set1.integerValue(Attributes.CAPACITY, 10).value()).isEqualTo(10);
        CardView auspexCard = tset.spawnInPlayCard(tset.alice(), CARD_AUSPEX_DISC);
        set1.attachView(auspexCard);
        assertThat(set1.integerValue(Attributes.CAPACITY, 10).value()).isEqualTo(10);
        // Second Seterpenre entering contested can still attach discipline cards from hand (with replacement)
        CardView set2 = tset.spawnUncontrolled(tset.bob(), "201269", 10);
        CardView bobDisc = tset.spawnHandCard(tset.bob(), CARD_AUSPEX_DISC);
        CardView bobLib = tset.spawnLibraryCard(tset.bob(), CARD_BLOOD_DOLL);
        set2.moveTo(Region.READY);
        tset.game().checkContest(set2);
        assertThat(set2.region()).isEqualTo(Region.CONTESTED);
        tset.playAction(tset.bob(), "201269:enter_play_disciplines", tset.bob(), set2,
                Arg.of(Attributes.TARGET_CARD, bobDisc));
        assertThat(bobDisc.attachedToId()).contains(set2.id());
        assertThat(bobLib.region()).isEqualTo(Region.HAND);
    }

    @Test
    void testP1AndP2ShToSzAuditFixes() {
        // 1. Spleen, Georgio Gutterpunk (201311): burns 1 blood BEFORE ACTION_BLOCKED window & blocker lock when blocked by older vampire
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spleen = t.spawnVampire(t.alice(), "201311", 2);
        CardView olderBlocker = t.spawnVampire(t.bob(), VAMP_CAP_4, 4);
        t.enterMinionPhase(t.alice());
        CombatView c = t.bleedAndBlock(t.alice(), spleen, t.bob(), olderBlocker);
        assertThat(spleen.blood()).isEqualTo(1);
        c.enterEndOfCombat();
        t.finishCombat();

        // 2. Smallpox Griet (201299) & Shemti (201282): Imbued takes environmental damage -> INCAPACITATED
        CardTestHarness timb = CardTestHarness.twoPlayer();
        CardView griet = timb.spawnVampire(timb.alice(), "201299", 9);
        CardView bobImbued = timb.spawnVampire(timb.bob(), IMBUED_ANNA, 0);
        bobImbued.set(Attributes.LIFE, 1);
        bobImbued.set(CryptCardsShToSz.SMALLPOX_POX_COUNTERS, 1);
        timb.enterUnlockPhase(timb.bob());
        timb.playAction(timb.bob(), "201299:pox_unlock_damage", bobImbued, griet);
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);

        // Shemti (201282): also damages controller's own minion performing a directed action targeting controller
        CardView shemti = timb.spawnVampire(timb.alice(), "201282", 9);
        CardView aliceOwn = timb.spawnVampire(timb.alice(), VAMP_CAP_4, 4);
        timb.enterMinionPhase(timb.alice());
        // Simulate directed action by Alice's own minion targeting Alice's card (e.g. steal/rescue directed at Alice)
        ActionView selfDir = timb.declareBleed(timb.alice(), aliceOwn);
        selfDir.set(Attributes.TARGET_PLAYER, timb.alice().id());
        timb.resolveCurrentActionUnblocked();
        assertThat(aliceOwn.blood()).isEqualTo(3);
        assertThat(shemti.isInPlay()).isTrue();

        // 3. Sri Sansa (201652): moving last life FROM_ALLY burns 0-life ally to ASH_HEAP
        CardTestHarness tsri = CardTestHarness.twoPlayer();
        CardView sri = tsri.spawnVampire(tsri.alice(), "201652", 3);
        CardView ally = tsri.spawnAlly(tsri.alice(), ALLY_MORTAL, 1);
        tsri.enterUnlockPhase(tsri.alice());
        tsri.playAction(tsri.alice(), "201652:unlock_transfer", tsri.alice(), sri,
                Arg.of(Attributes.TARGET_MINION, ally), Arg.of(Attributes.OPTION, "FROM_ALLY"));
        assertThat(sri.blood()).isEqualTo(4);
        assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Stefano Giovanni (201314) & Sundown (ADV) (201326): blocked on AUTO_PASSED; Stefano blocked on Blood Hunt; Sundown ADV replaces discarded card
        CardTestHarness tref = CardTestHarness.twoPlayer();
        CardView stefano = tref.spawnVampire(tref.alice(), "201314", 6);
        CardView sundownAdv = tref.spawnVampire(tref.alice(), "201326", 6);
        sundownAdv.set(Attributes.MERGED, true);
        CardView polCard = tref.spawnHandCard(tref.alice(), CARD_ANCILLA);
        CardView libRepl = tref.spawnLibraryCard(tref.alice(), CARD_BLOOD_DOLL);
        CardView bobVamp = tref.spawnVampire(tref.bob(), VAMP_PRINCE, 7);
        tref.enterMinionPhase(tref.alice());
        CardView callPol = tref.spawnHandCard(tref.alice(), CARD_ANCILLA);
        tref.playAction(tref.alice(), CARD_ANCILLA, stefano, callPol);
        tref.resolveCurrentActionUnblocked();
        ReferendumView ref = tref.advanceReferendumTo(ReferendumState.POLLING);
        // AUTO_PASSED blocks both Stefano and Sundown (ADV)
        ref.set(Attributes.AUTO_PASSED, true);
        assertThat(tref.game().gameActionDefinitions().byId("201314:burn_vote")
                .isUsable(tref.game(), stefano)).isFalse();
        assertThat(tref.game().gameActionDefinitions().byId("201326:merged_abstain")
                .isUsable(tref.game(), sundownAdv, tref.alice())).isFalse();
        ref.set(Attributes.AUTO_PASSED, false);
        tref.playAction(tref.alice(), "201326:merged_abstain", tref.alice(), sundownAdv,
                Arg.of(Attributes.TARGET_CARD, polCard), Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(polCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libRepl.region()).isEqualTo(Region.HAND); // replacement draw!
        tref.resolveReferendumFor(tref.alice(), stefano);

        // 5. Sutekh (201327): targets controlled Ministry in TORPOR
        CardTestHarness tsut = CardTestHarness.twoPlayer();
        CardView sutekh = tsut.spawnVampire(tsut.alice(), "201327", 11);
        CardView minTorpor = tsut.spawnVampire(tsut.alice(), VAMP_MINISTRY, 1);
        minTorpor.moveTo(Region.TORPOR);
        tsut.enterUnlockPhase(tsut.alice());
        tsut.playAction(tsut.alice(), "201327:unlock_move_blood", tsut.alice(), sutekh,
                Arg.of(CryptCardsShToSz.SUTEKH_DIRECTION, "from_sutekh"),
                Arg.of(Attributes.TARGET_MINION, minTorpor));
        assertThat(sutekh.blood()).isEqualTo(10);
        assertThat(minTorpor.blood()).isEqualTo(2);

        // 6. Synner-G (201332): unlocks on electronic equip from hand; does NOT unlock on Camera Phone bleed
        CardTestHarness tsyn = CardTestHarness.twoPlayer();
        CardView synner = tsyn.spawnVampire(tsyn.alice(), "201332", 5);
        CardView camHand = tsyn.spawnHandCard(tsyn.alice(), CARD_CAMERA_PHONE);
        tsyn.enterMinionPhase(tsyn.alice());
        String camEquipId = tsyn.game().cards().byId(CARD_CAMERA_PHONE)
                .gameActions(tsyn.game()).findFirst().orElseThrow().id();
        tsyn.playAction(tsyn.alice(), camEquipId, synner, camHand);
        tsyn.advanceActionTo(ActionState.POST_ACTION);
        // Now in POST_ACTION with SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND = true
        assertThat(tsyn.currentAction().optionalBoolean(Attributes.SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND, false)).isTrue();
        tsyn.playAction(tsyn.alice(), "201332:equip_unlock", tsyn.alice(), synner);
        assertThat(synner.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        tsyn.resolveCurrentActionUnblocked();
        // Non-equip action on already-equipped Camera Phone must NOT set SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND
        ActionView camBleed = tsyn.declareBleed(tsyn.alice(), synner);
        assertThat(camBleed.optionalBoolean(Attributes.SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND, false)).isFalse();
        tsyn.resolveCurrentActionUnblocked();

        // 7. Strohmann (201320): +1 blood on [aus] reaction, respects source-aware contested-in-play
        CardTestHarness tstr = CardTestHarness.twoPlayer();
        CardView stroh = tstr.spawnVampire(tstr.alice(), "201320", 9);
        CardView bobV = tstr.spawnVampire(tstr.bob(), VAMP_CAP_4, 4);
        tstr.enterMinionPhase(tstr.alice());
        tstr.declareBleed(tstr.alice(), stroh);
        Card enhSenses = tstr.game().cards().byId(CARD_ENHANCED_SENSES);
        var ausCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tstr.game(), enhSenses, null, GameActionType.REACTION, bobV, tstr.bob(), null, 0, 0, 0, 0));
        assertThat(ausCost.bloodCost()).isEqualTo(1);
        stroh.contestInPlay();
        var ausContestedCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tstr.game(), enhSenses, null, GameActionType.REACTION, bobV, tstr.bob(), null, 0, 0, 0, 0));
        assertThat(ausContestedCost.bloodCost()).isZero();
        tstr.resolveCurrentActionUnblocked();

        // 8. Skidmark (201295): canceling Skidmark's action card releases DELAYED_ACTION_REPLACEMENTS
        CardTestHarness tsk = CardTestHarness.twoPlayer();
        CardView skid = tsk.spawnVampire(tsk.alice(), "201295", 5);
        CardView actCard = tsk.spawnHandCard(tsk.alice(), CARD_CAMERA_PHONE);
        tsk.spawnLibraryCard(tsk.alice(), CARD_BLOOD_DOLL);
        tsk.enterMinionPhase(tsk.alice());
        String camActId = tsk.game().cards().byId(CARD_CAMERA_PHONE)
                .gameActions(tsk.game()).findFirst().orElseThrow().id();
        tsk.chooseAction(tsk.alice(), camActId, skid, actCard);
        GameActionView pendingCam = tsk.game().view().currentGameAction().orElseThrow();
        pendingCam.cancel();
        tsk.pushAndHandle(Events.gameActionFinalize(pendingCam.id()));
        assertThat(tsk.alice().optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0)).isZero();

        // 9. P2 checks: Samantha excludes Lasombra ally; Samira allows voting against Blood Hunt on Prince;
        //    Slag ignores HAND_SIZE_REFILL & records private reveal; Sybren optional unlock; Sydnelson COMBAT_BEFORE_RANGE
        CardTestHarness tp2 = CardTestHarness.twoPlayer();
        CardView samantha = tp2.spawnVampire(tp2.alice(), "201228", 10);
        CardView lasombraAlly = tp2.spawnAlly(tp2.bob(), ALLY_LASOMBRA, 2);
        tp2.enterMinionPhase(tp2.bob());
        ActionView allyBleed = tp2.declareBleed(tp2.bob(), lasombraAlly);
        assertThat(ActionModifier.blockerInterceptDelta(tp2.game(), allyBleed, lasombraAlly, samantha)).isZero();
        tp2.resolveCurrentActionUnblocked();

        CardView samira = tp2.spawnVampire(tp2.alice(), "201815", 5);
        CardView princeCaller = tp2.spawnVampire(tp2.bob(), VAMP_PRINCE, 7);
        ReferendumView bloodHunt = ReferendumView.builder(tp2.game())
                .referendumDefinitionId(net.vekn.vtes.effects.standard.StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .callingPlayerId(tp2.bob().id())
                .callingMinionId(princeCaller.id())
                .build();
        bloodHunt.setBloodHunt(true);
        assertThat(ReferendumModifier.isMinionForbiddenFromVotingAgainst(
                tp2.game(), bloodHunt, samira)).isFalse();

        // Slag (201298): ignores HAND_SIZE_REFILL, records private SLAG_PEEKED_CARD on CARD_PLAY_REPLACEMENT
        CardView slag = tp2.spawnVampire(tp2.alice(), "201298", 4);
        tp2.game().view().set(Attributes.CURRENT_REFERENDUM, bloodHunt.id());
        CardView drawnCard = tp2.spawnHandCard(tp2.bob(), CARD_BLOOD_DOLL);
        tp2.pushAndHandle(new TriggerEvent(TriggerContext.cardPutInHand(
                drawnCard.id(), tp2.bob().id(), DrawContext.handSizeRefill(), true)));
        assertThat(slag.optionalString(Attributes.SLAG_PEEKED_CARD)).isEmpty();
        tp2.pushAndHandle(new TriggerEvent(TriggerContext.cardPutInHand(
                drawnCard.id(), tp2.bob().id(),
                DrawContext.cardPlayReplacement(drawnCard.id(), CARD_BLOOD_DOLL, null), true)));
        assertThat(slag.optionalString(Attributes.SLAG_PEEKED_CARD)).contains("Blood Doll");

        // Sybren van Oosten (201570): optional unlock via 201570:unlock
        CardView sybren = tp2.spawnVampire(tp2.alice(), "201570", 7);
        sybren.set(Attributes.LOCKED, true);
        sybren.set(Attributes.SYBREN_UNLOCK_READY, true);
        tp2.playAction(tp2.alice(), "201570:unlock", tp2.alice(), sybren);
        assertThat(sybren.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(sybren.optionalBoolean(Attributes.SYBREN_UNLOCK_READY, false)).isFalse();

        // Sydnelson (201816): out-of-turn requires COMBAT_BEFORE_RANGE
        CardTestHarness tsyd = CardTestHarness.threePlayer();
        CardView sydnelson = tsyd.spawnVampire(tsyd.carol(), "201816", 6);
        CardView aVamp = tsyd.spawnVampire(tsyd.alice(), VAMP_CAP_4, 4);
        CardView bVamp = tsyd.spawnVampire(tsyd.bob(), VAMP_CAP_3, 3);
        CombatView otherCombat = tsyd.startStandaloneCombat(aVamp, bVamp);
        tsyd.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(tsyd.game().gameActionDefinitions().byId("201816:end_combat")
                .isUsable(tsyd.game(), sydnelson, tsyd.carol())).isFalse();
        tsyd.game().view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);
        assertThat(tsyd.game().gameActionDefinitions().byId("201816:end_combat")
                .isUsable(tsyd.game(), sydnelson, tsyd.carol())).isTrue();
        tsyd.playAction(tsyd.carol(), "201816:end_combat", tsyd.carol(), sydnelson);
        assertThat(sydnelson.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(otherCombat.step()).isEqualTo(CombatStep.END_OF_COMBAT);

        // Sajid al Misbah (201223): USE action on [qui] card not discounted
        CardTestHarness tsaj = CardTestHarness.twoPlayer();
        CardView sajid = tsaj.spawnVampire(tsaj.alice(), "201223", 4);
        Card quiCard = CardBuilder.create("test_qui").name("Test Qui").type("Equipment").disciplines("qui").build();
        var quiUseCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tsaj.game(), quiCard, null, GameActionType.USE, sajid, tsaj.alice(), null, 1, 0, 0, 0));
        assertThat(quiUseCost.bloodCost()).isEqualTo(1);

        // Check Guardian Vigil card exists for multi-discipline reaction coverage
        assertThat(tstr.game().cards().byId(CARD_GUARDIAN_VIGIL)).isNotNull();
    }

    @Test
    void testAll47UntestedOnlyCardsMetadataAndStaticTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> untestedIds = List.of(
                "201218", // Sabrina
                "201219", // Sadie
                "201220", // Sahana (sterile)
                "201221", // Sahira Siraj
                "201222", // Saiz
                "201224", // Salbatore Bokkengro
                "201227", // Salvatore Giovanni
                "201230", // Sammy
                "201231", // Samson
                "201233", // Sanjay Chakrabarti
                "201234", // Sanjo
                "201238", // Sarah Cobbler
                "201241", // Sarisha Veliku
                "201246", // Sasha Miklos
                "201251", // Scarlet Carson O'Toole
                "201254", // Sean Andrews
                "201256", // Sebastian Marley (+1 strength)
                "201264", // Sennuwy, The Promoter
                "201272", // Shahara al-Rashwa
                "201275", // Shane Grimald
                "201276", // Shannon Price, the Whisperer
                "201278", // Shawnda Dorrit (Priscus)
                "201280", // Sheila Mezarin (+1 bleed)
                "201281", // Sheldon, Lord of the Clog (Justicar)
                "201285", // The Siamese (sterile, +1 bleed)
                "201612", // Siarhei Levchenko
                "201289", // Sir Henry Johnson
                "201290", // Sir Marriot D'Urban
                "201292", // Sir Walter Nash (Prince of Chicago)
                "201293", // Sisocharis
                "201294", // Sister Evelyn
                "201296", // Skryta Zyleta (Black Hand)
                "201297", // Skulk
                "201300", // Smash
                "201302", // Sobayifa (Magaji)
                "201303", // Socrate Cidibe
                "201307", // Sophia Watson
                "201313", // Stavros (Priscus)
                "201316", // Stephen Milliner
                "201317", // Steve Booth
                "201318", // Stick
                "201323", // Sukainah (Blood Cursed)
                "201569", // Sully
                "201773", // Surapong (Path of Caine)
                "201688", // Susie Kano
                "201774", // Suwira (Path of Power and the Inner Voice)
                "201328"  // Suzanne Kadim (+1 bleed)
        );
        assertThat(untestedIds).hasSize(47);
        for (String id : untestedIds) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Card %s must be registered", id).isNotNull();
            assertThat(card.isVampire()).as("Card %s must be a vampire", id).isTrue();
            assertThat(Integer.parseInt(card.get(Card.CAPACITY))).isPositive();
        }
        assertThat(Boolean.parseBoolean(t.game().cards().byId("201220").get(Card.STERILE))).isTrue();
        assertThat(Integer.parseInt(t.game().cards().byId("201256").get(Card.STRENGTH))).isEqualTo(2);
        assertThat(t.game().cards().byId("201278").get(Card.TITLE)).isEqualTo(Title.PRISCUS.name());
        assertThat(Integer.parseInt(t.game().cards().byId("201280").get(Card.BLEED))).isEqualTo(2);
        assertThat(t.game().cards().byId("201281").get(Card.TITLE)).isEqualTo(Title.JUSTICAR.name());
        assertThat(Boolean.parseBoolean(t.game().cards().byId("201285").get(Card.STERILE))).isTrue();
        assertThat(Integer.parseInt(t.game().cards().byId("201285").get(Card.BLEED))).isEqualTo(2);
        assertThat(t.game().cards().byId("201292").get(Card.TITLE)).isEqualTo(Title.PRINCE.name());
        assertThat(t.game().cards().byId("201292").get(Card.CITY)).isEqualTo("Chicago");
        assertThat(Boolean.parseBoolean(t.game().cards().byId("201296").get(Card.BLACK_HAND))).isTrue();
        assertThat(t.game().cards().byId("201302").get(Card.TITLE)).isEqualTo(Title.MAGAJI.name());
        assertThat(t.game().cards().byId("201313").get(Card.TITLE)).isEqualTo(Title.PRISCUS.name());
        assertThat(Boolean.parseBoolean(t.game().cards().byId("201323").get(Card.BLOOD_CURSED))).isTrue();
        assertThat(t.game().cards().byId("201773").get(Card.PATH)).isEqualTo("Caine");
        assertThat(t.game().cards().byId("201774").get(Card.PATH)).isEqualTo("Power and the Inner Voice");
        assertThat(Integer.parseInt(t.game().cards().byId("201328").get(Card.BLEED))).isEqualTo(2);
    }
}
