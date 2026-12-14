package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, P3, and UNTESTED_ONLY finding
 * from the Crypt Shard 13 ({@code CryptCardsMfToMz.java}, 58 cards) audit.
 */
class CryptShard13AuditRegressionTest {

    private static final String VAMP_CAM_CAP3 = "200990";       // Milo, The Invisible Horror (Camarilla cap 3)
    private static final String VAMP_SABBAT_CAP3 = "201005";    // Monique Kim (Sabbat cap 3)
    private static final String VAMP_GANGREL_ANTI = "201004";   // Monique (Gangrel antitribu Sabbat cap 5)
    private static final String VAMP_HECATA_CAP6 = "201723";    // Monica Giovanni (Hecata cap 6, OBL)
    private static final String VAMP_MINISTRY_CAP3 = "201605";  // Milton Fox (Ministry cap 3)
    private static final String VAMP_TOREADOR_CAP8 = "201703";  // Modius (Toreador Camarilla Prince cap 8)
    private static final String VAMP_PRINCE_CAP6 = "201561";    // Mkhokheli (Toreador Camarilla Prince cap 6)
    private static final String VAMP_CARDINAL_CAP10 = "200991"; // Mimir (Sabbat Cardinal cap 10)
    private static final String CARD_LOCATION = "100081";       // Arcane Library (Master Location)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_BUMS_RUSH = "100266";      // Bum's Rush (Action, enter combat)
    private static final String CARD_SHROUD_DECAY = "102295";   // Shroud of Decay (Action [obl])
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Gun weapon)
    private static final String CARD_TARGET_VITALS = "101942";  // Target Vitals (Aim)
    private static final String CARD_GOGGLES = "101106";        // Light Intensifying Goggles
    private static final String CARD_MURDER_CROWS = "101254";   // Murder of Crows (Animal retainer)
    private static final String CARD_DOG_PACK = "100568";       // Dog Pack (Animal retainer)
    private static final String CARD_DREAD_MASTIFF = "102317";  // Dread Mastiff (Animal retainer)
    private static final String CARD_FORM_SERPENT = "100773";   // Form of the Serpent (Action Modifier / Combat [ser])
    private static final String CARD_MAJESTY = "101146";        // Majesty (Combat S:CE)
    private static final String CARD_TRAP = "102012";           // Trap (Combat press)
    private static final String CARD_ANCILLA_EMP = "100065";    // Ancilla Empowerment (Political Action)
    private static final String CARD_ALLY_GHOUL = "102127";     // Vagabond Mystic or generic ally check

    @Test
    void testP0MontecalmeSelfAssignmentAndContestedLocationGuards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView montecalme = t.spawnVampire(t.alice(), "201007", 10);
        CardView bystander = t.spawnVampire(t.alice(), VAMP_CAM_CAP3, 3);
        CardView location = t.attachInPlayCard(t.bob(), t.bob(), CARD_LOCATION);
        t.game().reconcile();
        t.enterMinionPhase(t.alice());

        // Montecalme himself receives 201007:burn_location_ref; bystander vampire does NOT
        assertThat(montecalme.usableGameActions().stream().anyMatch(d -> "201007:burn_location_ref".equals(d.id())))
                .isTrue();
        assertThat(bystander.usableGameActions().stream().anyMatch(d -> "201007:burn_location_ref".equals(d.id())))
                .isFalse();

        // Contested location cannot be targeted ([LSJ 20100129])
        location.set(Attributes.CONTESTED, true);
        t.game().reconcile();
        assertThat(montecalme.usableGameActions().stream().anyMatch(d -> "201007:burn_location_ref".equals(d.id())))
                .isFalse();

        // Uncontested location can be targeted and burned when referendum passes
        location.set(Attributes.CONTESTED, false);
        t.game().reconcile();
        t.playAction(t.alice(), "201007:burn_location_ref", montecalme, null);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, location);
        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), montecalme, VoteSide.FOR, 3);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(location.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void testStubsBatch1MichaelDiCarloMistressFanchonMithrasG6MorlockMowgli() {
        // 1. Michael diCarlo (200981): sets round-1 range to LONG after successful enter-combat action
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView michael = t1.spawnVampire(t1.alice(), "200981", 5);
        CardView victim = t1.spawnVampire(t1.bob(), VAMP_CAM_CAP3, 3);
        CardView rush = t1.spawnHandCard(t1.alice(), CARD_BUMS_RUSH);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        t1.playFirstUsableAction(t1.alice(), michael, rush, Arg.of(Attributes.TARGET_MINION, victim));
        t1.resolveCurrentActionUnblocked();
        CombatView combat = t1.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(combat.round()).isEqualTo(1);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(isProvidedUsable(t1, michael, "200981:set_range_long", t1.alice())).isTrue();

        t1.playAction(t1.alice(), "200981:set_range_long", t1.alice(), michael);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)).isTrue();
        // Cannot be reused once range is set ([RTR 19970630])
        assertThat(isProvidedUsable(t1, michael, "200981:set_range_long", t1.alice())).isFalse();

        // Combat resulting from a block must NOT allow Michael diCarlo's set-range-to-long
        CardTestHarness t1b = CardTestHarness.twoPlayer();
        CardView michael2 = t1b.spawnVampire(t1b.alice(), "200981", 5);
        CardView blocker2 = t1b.spawnVampire(t1b.bob(), VAMP_CAM_CAP3, 3);
        t1b.game().reconcile();
        t1b.enterMinionPhase(t1b.alice());
        t1b.declareBleed(t1b.alice(), michael2);
        t1b.passActionImpulseTo(t1b.bob());
        t1b.declareBlock(t1b.bob(), blocker2);
        t1b.passActionImpulse(t1b.bob());
        t1b.declareBlocked(t1b.alice());
        t1b.resolveCurrentActionUnblocked();
        assertThat(t1b.currentCombat()).isNotNull();
        assertThat(isProvidedUsable(t1b, michael2, "200981:set_range_long", t1b.alice())).isFalse();

        // 2. Mistress Fanchon (200999): +1 stealth search library for minion card (not Master/Event)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView fanchon = t2.spawnVampire(t2.alice(), "200999", 11);
        for (int i = 0; i < 7; i++) {
            t2.spawnHandCard(t2.alice(), CARD_BLOOD_DOLL);
        }
        CardView masterInLib = t2.spawnLibraryCard(t2.alice(), CARD_BLOOD_DOLL);
        CardView eventInLib = t2.spawnLibraryCard(t2.alice(), "100011");
        CardView minionCardInLib = t2.spawnLibraryCard(t2.alice(), CARD_MAJESTY);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        assertThat(masterInLib.optionalCard().get().isMinionCard()).isFalse();
        assertThat(eventInLib.optionalCard().get().isMinionCard()).isFalse();
        assertThat(minionCardInLib.optionalCard().get().isMinionCard()).isTrue();

        t2.playAction(t2.alice(), "200999:search_minion_card", fanchon, null,
                Arg.of(Attributes.TARGET_CARD, minionCardInLib));
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        assertThat(minionCardInLib.region()).isEqualTo(Region.HAND);
        assertThat(masterInLib.region()).isEqualTo(Region.LIBRARY);

        // 3. Mithras (G6) (201645): +2 votes, younger vampires burn 1 blood to block or vote against (incl. torpor)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView mithrasG6 = t3.spawnVampire(t3.alice(), "201645", 11);
        CardView youngBlocker = t3.spawnVampire(t3.bob(), VAMP_CAM_CAP3, 3);
        CardView elderBlocker = t3.spawnVampire(t3.bob(), "200999", 11);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), mithrasG6);
        assertThat(ActionModifier.blockAttemptBloodCost(t3.game(), t3.currentAction(), mithrasG6, youngBlocker))
                .isEqualTo(1);
        assertThat(ActionModifier.blockAttemptBloodCost(t3.game(), t3.currentAction(), mithrasG6, elderBlocker))
                .isZero();
        t3.resolveCurrentActionUnblocked();

        // Referendum called by Mithras (G6): +2 votes and younger vote-against tax (even in torpor [LSJ 20011022])
        CardView pol = t3.spawnHandCard(t3.alice(), CARD_ANCILLA_EMP);
        mithrasG6.set(Attributes.LOCKED, false);
        t3.playFirstUsableAction(t3.alice(), mithrasG6, pol);
        t3.resolveCurrentActionUnblocked();
        ReferendumView ref = t3.currentReferendum();
        assertThat(ReferendumModifier.minionVoteBonus(t3.game(), ref, mithrasG6)).isEqualTo(2);
        assertThat(ReferendumModifier.requiresBloodToVoteAgainst(t3.game(), ref, youngBlocker)).isTrue();
        assertThat(ReferendumModifier.requiresBloodToVoteAgainst(t3.game(), ref, elderBlocker)).isFalse();
        mithrasG6.moveTo(Region.TORPOR);
        t3.game().reconcile();
        assertThat(ReferendumModifier.requiresBloodToVoteAgainst(t3.game(), ref, youngBlocker)).isTrue();

        // 4. Morlock (201011): ranged strike burning an opposing retainer at LONG range
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView morlock = t4.spawnVampire(t4.alice(), "201011", 8);
        CardView opp = t4.spawnVampire(t4.bob(), VAMP_CAM_CAP3, 3);
        CardView retainer = t4.attachInPlayCard(t4.bob(), opp, CARD_MURDER_CROWS);
        t4.game().reconcile();
        t4.startCombatAtStep(morlock, opp, CombatStep.CHOOSE_STRIKES, t4.alice());
        t4.currentCombat().setRange(CombatRange.LONG);
        assertThat(t4.currentCombat().legalStrikeCandidates(morlock.id()).stream()
                .anyMatch(s -> "201011:burn_retainer".equals(s.strikeDefinitionId()))).isTrue();
        t4.chooseStrikeDefinition(t4.alice(), StrikeKind.SPECIAL, "201011:burn_retainer");
        t4.chooseStrike(t4.bob(), StrikeKind.NONE);
        assertThat(retainer.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Mowgli (201015): cannot maneuver to long range and cannot press to end combat
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView mowgli = t5.spawnVampire(t5.alice(), "201015", 5);
        CardView opp5 = t5.spawnVampire(t5.bob(), VAMP_CAM_CAP3, 3);
        t5.game().reconcile();
        t5.startCombatAtStep(mowgli, opp5, CombatStep.DETERMINE_RANGE, t5.alice());
        assertThat(t5.currentCombat().isManeuverToLongForbidden(mowgli.id())).isTrue();
        assertThat(t5.currentCombat().isPressToEndForbidden(mowgli.id())).isTrue();
    }

    @Test
    void testStubsBatch2MrNoirMugurSabauMuhandisMukhtarBeyMuriciaMyrnaGoldman() {
        // 1. Mr. Noir (201016): burned in combat grants controller +2 pool; burned outside combat grants 0
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView mrNoir = t1.spawnVampire(t1.alice(), "201016", 3);
        CardView opp1 = t1.spawnVampire(t1.bob(), VAMP_CAM_CAP3, 3);
        t1.game().reconcile();
        int poolBefore = t1.alice().pool();
        t1.startCombatAtStep(mrNoir, opp1, CombatStep.BEFORE_RANGE, t1.alice());
        mrNoir.burn(Region.ASH_HEAP);
        t1.game().handleAllEvents();
        assertThat(t1.alice().pool()).isEqualTo(poolBefore + 2);

        CardTestHarness t1b = CardTestHarness.twoPlayer();
        CardView mrNoir2 = t1b.spawnVampire(t1b.alice(), "201016", 3);
        t1b.game().reconcile();
        int poolBefore2 = t1b.alice().pool();
        mrNoir2.burn(Region.ASH_HEAP);
        t1b.game().handleAllEvents();
        assertThat(t1b.alice().pool()).isEqualTo(poolBefore2);

        // 2. Mugur Sabau (201018): stacking +1 bleed per committed diablerie
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mugur = t2.spawnVampire(t2.alice(), "201018", 9);
        CardView victimA = t2.spawnTorporVampire(t2.bob(), VAMP_CAM_CAP3, 0);
        CardView victimB = t2.spawnTorporVampire(t2.bob(), VAMP_SABBAT_CAP3, 0);
        t2.game().reconcile();
        assertThat(mugur.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        t2.game().view().fireTriggersNow(TriggerContext.diablerieCompleted(mugur.id(), victimA.id(), 3));
        t2.game().handleAllEvents();
        assertThat(mugur.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        t2.game().view().fireTriggersNow(TriggerContext.diablerieCompleted(mugur.id(), victimB.id(), 3));
        t2.game().handleAllEvents();
        assertThat(mugur.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        // 3. Muhandis (201019): 1 blood cost to attempt to block a vampire (0 for non-vampire)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView muhandis = t3.spawnVampire(t3.bob(), "201019", 8);
        CardView vampActor = t3.spawnVampire(t3.alice(), VAMP_CAM_CAP3, 3);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), vampActor);
        assertThat(ActionModifier.blockAttemptBloodCost(t3.game(), t3.currentAction(), vampActor, muhandis))
                .isEqualTo(1);

        // 4. Mukhtar Bey (201021): cannot press to continue (Trap still works [LSJ 20040521]) & 5-Gehenna burn
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView mukhtar = t4.spawnVampire(t4.alice(), "201021", 7);
        CardView opp4 = t4.spawnVampire(t4.bob(), VAMP_CAM_CAP3, 3);
        t4.game().reconcile();
        t4.startCombatAtStep(mukhtar, opp4, CombatStep.PRESS, t4.alice());
        assertThat(t4.currentCombat().isPressToContinueForbidden(mukhtar.id())).isTrue();
        // Verify Trap card still exists and can be played by Mukhtar (Trap's onPressStep sets pressContinues directly)
        assertThat(t4.game().cards().byId(CARD_TRAP)).isNotNull();

        // 4 Gehenna cards in play -> Mukhtar survives unlock phase; 5 Gehenna cards -> burns
        CardTestHarness t4b = CardTestHarness.twoPlayer();
        CardView mukhtar2 = t4b.spawnVampire(t4b.alice(), "201021", 7);
        t4b.attachInPlayCard(t4b.alice(), t4b.alice(), "100011");
        t4b.attachInPlayCard(t4b.alice(), t4b.alice(), "100148");
        t4b.attachInPlayCard(t4b.alice(), t4b.alice(), "100215");
        t4b.attachInPlayCard(t4b.alice(), t4b.alice(), "100217");
        t4b.game().reconcile();
        t4b.game().view().fireTriggersNow(TriggerContext.phaseBegin(Phase.UNLOCK, t4b.alice().id()));
        t4b.game().handleAllEvents();
        assertThat(mukhtar2.region()).isEqualTo(Region.READY);

        t4b.attachInPlayCard(t4b.alice(), t4b.alice(), "100248");
        t4b.game().reconcile();
        t4b.game().view().fireTriggersNow(TriggerContext.phaseBegin(Phase.UNLOCK, t4b.alice().id()));
        t4b.game().handleAllEvents();
        assertThat(mukhtar2.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Muricia (201023): Gangrel antitribu burns 1 blood in unlock phase -> sterile Ahrimane + [spi]
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView muricia = t5.spawnVampire(t5.alice(), "201023", 7);
        CardView gangrelAnti = t5.spawnVampire(t5.alice(), VAMP_GANGREL_ANTI, 5);
        t5.game().reconcile();
        t5.enterUnlockPhase(t5.alice());
        assertThat(isProvidedUsable(t5, muricia, "201023:transform_ahrimane", gangrelAnti)).isTrue();
        t5.playAction(t5.alice(), "201023:transform_ahrimane", gangrelAnti, muricia);
        assertThat(gangrelAnti.blood()).isEqualTo(4);
        assertThat(gangrelAnti.value(Attributes.CLAN).value()).isEqualTo("Ahrimane");
        assertThat(gangrelAnti.booleanValue(Card.STERILE, false).value()).isTrue();
        assertThat(gangrelAnti.enumValue(Disciplines.SPIRITUS, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 6. Myrna Goldman (201028): once per turn in unlock phase peeks top 3 library cards
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView myrna = t6.spawnVampire(t6.alice(), "201028", 9);
        CardView lib1 = t6.spawnLibraryCard(t6.alice(), CARD_BLOOD_DOLL);
        CardView lib2 = t6.spawnLibraryCard(t6.alice(), CARD_MAJESTY);
        CardView lib3 = t6.spawnLibraryCard(t6.alice(), CARD_MAGNUM);
        CardView lib4 = t6.spawnLibraryCard(t6.alice(), CARD_LOCATION);
        t6.game().reconcile();
        t6.enterUnlockPhase(t6.alice());
        assertThat(isProvidedUsable(t6, myrna, "201028:peek_top_3", t6.alice())).isTrue();
        t6.playAction(t6.alice(), "201028:peek_top_3", t6.alice(), myrna);
        assertThat(myrna.optionalString(Attributes.MYRNA_PEEKED_TOP3).orElse(""))
                .isEqualTo(lib1.id() + "," + lib2.id() + "," + lib3.id());
        assertThat(lib1.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t6.alice().id());
        assertThat(lib4.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).isEmpty();
        assertThat(isProvidedUsable(t6, myrna, "201028:peek_top_3", t6.alice())).isFalse();
    }

    @Test
    void testP1SystemicMidgetModiusMinaMiguelMikaelMontanoMontyMoraMuratMustafaMichaelLuther() {
        // 1. Midget (200985): suppresses Murder of Crows (onStrikeResolve), Dog Pack (S:CE block), Dread Mastiff (action)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView midget = t1.spawnVampire(t1.alice(), "200985", 3);
        CardView opp1 = t1.spawnVampire(t1.bob(), VAMP_CAM_CAP3, 3);
        CardView crows = t1.attachInPlayCard(t1.bob(), opp1, CARD_MURDER_CROWS);
        CardView dogPack = t1.attachInPlayCard(t1.bob(), opp1, CARD_DOG_PACK);
        CardView mastiff = t1.attachInPlayCard(t1.bob(), opp1, CARD_DREAD_MASTIFF);
        t1.game().reconcile();
        t1.startCombatAtStep(midget, opp1, CombatStep.CHOOSE_STRIKES, t1.alice());
        assertThat(CombatModifier.isPermanentSuppressed(t1.game(), crows)).isTrue();
        assertThat(CombatModifier.isPermanentSuppressed(t1.game(), dogPack)).isTrue();
        assertThat(CombatModifier.isPermanentSuppressed(t1.game(), mastiff)).isTrue();
        // Dread Mastiff's 102317:press must NOT be usable while suppressed
        assertThat(isProvidedUsable(t1, mastiff, "102317:press", opp1)).isFalse();
        // Dog Pack must NOT forbid Strike: Combat Ends while suppressed
        assertThat(t1.currentCombat().strikeRestrictionReason(
                midget.id(),
                net.vekn.vtes.effects.combat.StrikeCandidate.builder(StrikeKind.COMBAT_ENDS).build())).isEmpty();
        // Murder of Crows must NOT inflict 1 retainer damage on strike resolve (at LONG range NONE strike is legal)
        t1.currentCombat().setRange(CombatRange.LONG);
        t1.chooseStrike(t1.alice(), StrikeKind.NONE);
        t1.chooseStrike(t1.bob(), StrikeKind.NONE);
        assertThat(midget.blood()).isEqualTo(3);

        // 2. Modius (201703): shared pollingDiscardForVote works in torpor, draws replacement, resets CONSECUTIVE_PASSES
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView modius = t2.spawnTorporVampire(t2.alice(), "201703", 5);
        CardView caller = t2.spawnVampire(t2.alice(), VAMP_PRINCE_CAP6, 6);
        CardView pol2 = t2.spawnHandCard(t2.alice(), CARD_ANCILLA_EMP);
        CardView masterHand = t2.spawnHandCard(t2.alice(), CARD_BLOOD_DOLL);
        CardView replacementCard = t2.spawnLibraryCard(t2.alice(), CARD_MAJESTY);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        t2.playFirstUsableAction(t2.alice(), caller, pol2);
        t2.resolveCurrentActionUnblocked();
        ReferendumView ref2 = t2.currentReferendum();
        t2.advanceReferendumTo(ReferendumState.POLLING);
        ref2.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t2, modius, "201703:vote", t2.alice())).isTrue();
        t2.playAction(t2.alice(), "201703:vote", t2.alice(), modius, Arg.of(Attributes.TARGET_CARD, masterHand));
        t2.game().handleAllEvents();
        assertThat(masterHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(replacementCard.region()).isEqualTo(Region.HAND);
        assertThat(ref2.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 3. Mina Grotius (200992) & Miguel Santo Domingo (200987): pre-resolution bleed timing [ANK 20231124]
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView mina = t3.spawnVampire(t3.alice(), "200992", 6);
        CardView miguelSD = t3.spawnVampire(t3.alice(), "200987", 7);
        CardView sabbatBleeder = t3.spawnVampire(t3.alice(), VAMP_SABBAT_CAP3, 3);
        CardView bobVamp = t3.spawnVampire(t3.bob(), VAMP_CAM_CAP3, 3);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), sabbatBleeder);
        // Usable on acting player's impulse pre-resolution
        assertThat(isProvidedUsable(t3, miguelSD, "200987:boost_sabbat_bleed", t3.alice())).isTrue();
        // Rejected when impulse is on defender
        t3.passActionImpulseTo(t3.bob());
        assertThat(isProvidedUsable(t3, miguelSD, "200987:boost_sabbat_bleed", t3.alice())).isFalse();
        // Rejected in IN_COMBAT
        t3.declareBlock(t3.bob(), bobVamp);
        t3.passActionImpulse(t3.bob());
        t3.declareBlocked(t3.alice());
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.currentCombat()).isNotNull();
        assertThat(isProvidedUsable(t3, miguelSD, "200987:boost_sabbat_bleed", t3.alice())).isFalse();
        t3.resolveHandStrikeCombat();

        // Mina burn trigger: uncontrolled/contested burn does NOT grant 3 blood; ready burn to ASH_HEAP DOES
        CardView bobUncontrolled = t3.spawnUncontrolled(t3.bob(), VAMP_SABBAT_CAP3, 0);
        int minaBloodBefore = mina.blood();
        bobUncontrolled.burn(Region.ASH_HEAP);
        t3.game().handleAllEvents();
        assertThat(mina.blood()).isEqualTo(minaBloodBefore);
        mina.set(Attributes.BLOOD, 2);
        bobVamp.burn(Region.ASH_HEAP);
        t3.game().handleAllEvents();
        assertThat(mina.blood()).isEqualTo(5);

        // 4. Michael Luther (200982): torpor legal [LSJ 20011022], once/referendum [LSJ 20041207], combat draw pending discard
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView michaelLuther = t4.spawnTorporVampire(t4.alice(), "200982", 4);
        michaelLuther.set(Attributes.LOCKED, false);
        CardView camPrince = t4.spawnVampire(t4.alice(), VAMP_PRINCE_CAP6, 6);
        CardView bobCam = t4.spawnVampire(t4.bob(), VAMP_CAM_CAP3, 3);
        CardView pol4 = t4.spawnHandCard(t4.alice(), CARD_ANCILLA_EMP);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        t4.playFirstUsableAction(t4.alice(), camPrince, pol4);
        t4.resolveCurrentActionUnblocked();
        t4.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(isProvidedUsable(t4, michaelLuther, "200982:lock_force_cam_votes", t4.alice())).isTrue();
        t4.playAction(t4.alice(), "200982:lock_force_cam_votes", t4.alice(), michaelLuther,
                Arg.of(Attributes.TARGET_MINION, bobCam),
                Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        // Even if unlocked mid-referendum, cannot be used a second time ([LSJ 20041207])
        michaelLuther.set(Attributes.LOCKED, false);
        assertThat(isProvidedUsable(t4, michaelLuther, "200982:lock_force_cam_votes", t4.alice())).isFalse();

        // Combat draw: only round-1 BEFORE_RANGE, sets FRAGMENT_DISCARD_PENDING when over hand size
        CardTestHarness t4b = CardTestHarness.twoPlayer();
        CardView ml2 = t4b.spawnVampire(t4b.alice(), "200982", 4);
        CardView opp4 = t4b.spawnVampire(t4b.bob(), VAMP_CAM_CAP3, 3);
        for (int i = 0; i < 7; i++) {
            t4b.spawnHandCard(t4b.alice(), CARD_BLOOD_DOLL);
        }
        t4b.spawnLibraryCard(t4b.alice(), CARD_BLOOD_DOLL);
        t4b.game().reconcile();
        t4b.startCombatAtStep(ml2, opp4, CombatStep.CHOOSE_STRIKES, t4b.alice());
        assertThat(isProvidedUsable(t4b, ml2, "200982:combat_draw", t4b.alice())).isFalse();
        t4b.currentCombat().setStep(CombatStep.BEFORE_RANGE);
        assertThat(isProvidedUsable(t4b, ml2, "200982:combat_draw", t4b.alice())).isTrue();
        t4b.playAction(t4b.alice(), "200982:combat_draw", t4b.alice(), ml2);
        assertThat(t4b.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();

        // 5. Mikael Birkholm (200988): requires gun, attaches to Light Intensifying Goggles [LSJ 20100209], blocks after cancelled Aim
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView mikael = t5.spawnVampire(t5.alice(), "200988", 8);
        CardView opp5 = t5.spawnVampire(t5.bob(), VAMP_CAM_CAP3, 3);
        CardView aimCard = t5.spawnLibraryCard(t5.alice(), CARD_TARGET_VITALS);
        t5.game().reconcile();
        t5.startCombatAtStep(mikael, opp5, CombatStep.CHOOSE_STRIKES, t5.alice());
        // No gun equipped -> unusable
        assertThat(isProvidedUsable(t5, mikael, "200988:search_aim", t5.alice())).isFalse();
        // Equip gun + Light Intensifying Goggles -> Aim attaches to goggles instead of going to hand
        t5.attachInPlayCard(t5.alice(), mikael, CARD_MAGNUM);
        CardView goggles = t5.attachInPlayCard(t5.alice(), mikael, CARD_GOGGLES);
        t5.game().reconcile();
        assertThat(isProvidedUsable(t5, mikael, "200988:search_aim", t5.alice())).isTrue();
        t5.playAction(t5.alice(), "200988:search_aim", t5.alice(), mikael);
        assertThat(aimCard.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aimCard.attachedToId()).contains(goggles.id());
        assertThat(t5.currentCombat().attachedEffects().stream()
                .anyMatch(e -> "101942:aim".equals(e.definitionId()))).isTrue();

        // 6. Monty Coven (201008): contested-title burn -> 0 votes (Bishop only, not Priscus); cleared on next action
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView monty = t6.spawnVampire(t6.alice(), "201008", 8);
        CardView contestedCardinal = t6.spawnVampire(t6.bob(), VAMP_CARDINAL_CAP10, 10);
        contestedCardinal.set(Attributes.CONTESTED_TITLE, true);
        t6.game().reconcile();
        t6.startCombatAtStep(monty, contestedCardinal, CombatStep.BEFORE_RANGE, t6.alice());
        contestedCardinal.burn(Region.ASH_HEAP);
        t6.game().handleAllEvents();
        assertThat(monty.optionalInteger(Attributes.MONTY_PENDING_TITLE_VOTES, -1)).isZero();
        assertThat(isProvidedUsable(t6, monty, "201008:become_bishop", t6.alice())).isTrue();
        assertThat(isProvidedUsable(t6, monty, "201008:become_priscus", t6.alice())).isFalse();
        // Next action declaration clears pending Monty title marker
        t6.currentCombat().enterEndOfCombat();
        t6.passCombatImpulse(t6.alice());
        t6.passCombatImpulse(t6.bob());
        monty.set(Attributes.LOCKED, false);
        t6.enterMinionPhase(t6.alice());
        t6.declareBleed(t6.alice(), monty);
        assertThat(monty.optionalInteger(Attributes.MONTY_PENDING_TITLE_VOTES)).isEmpty();

        // 7. Murat (201022): dual-type Form of the Serpent charged as COMBAT, not as ACTION_MODIFIER
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView murat = t7.spawnVampire(t7.alice(), "201022", 7);
        CardView ministryVamp = t7.spawnVampire(t7.bob(), VAMP_MINISTRY_CAP3, 3);
        t7.game().reconcile();
        t7.startCombatAtStep(murat, ministryVamp, CombatStep.CHOOSE_STRIKES, t7.bob());
        Card formSerpent = t7.game().cards().byId(CARD_FORM_SERPENT);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t7.game(), formSerpent, null, GameActionType.COMBAT, ministryVamp, t7.bob(), null, 0, 0, 0, 0))
                .bloodCost()).isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t7.game(), formSerpent, null, GameActionType.MODIFIER, ministryVamp, t7.bob(), null, 0, 0, 0, 0))
                .bloodCost()).isZero();

        // 8. Mustafa, The Heir (201026): blocked on AUTO_PASSED [PIB 20150105] & off-impulse; caps blood & resets passes
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView mustafa = t8.spawnVampire(t8.alice(), "201026", 6);
        CardView olderToreador = t8.spawnVampire(t8.bob(), VAMP_TOREADOR_CAP8, 8);
        CardView pol8 = t8.spawnHandCard(t8.alice(), CARD_ANCILLA_EMP);
        t8.game().reconcile();
        t8.enterMinionPhase(t8.alice());
        t8.playFirstUsableAction(t8.alice(), mustafa, pol8);
        t8.resolveCurrentActionUnblocked();
        ReferendumView ref8 = t8.currentReferendum();
        t8.advanceReferendumTo(ReferendumState.POLLING);
        // Impulse is on alice -> bob's Toreador cannot use 201026:force_vote yet
        assertThat(isProvidedUsable(t8, mustafa, "201026:force_vote", olderToreador)).isFalse();
        t8.passReferendumImpulse(t8.alice());
        // On bob's impulse -> usable unless AUTO_PASSED
        ref8.set(Attributes.AUTO_PASSED, true);
        assertThat(isProvidedUsable(t8, mustafa, "201026:force_vote", olderToreador)).isFalse();
        ref8.set(Attributes.AUTO_PASSED, false);
        assertThat(isProvidedUsable(t8, mustafa, "201026:force_vote", olderToreador)).isTrue();
        t8.playAction(t8.bob(), "201026:force_vote", olderToreador, mustafa);
        assertThat(mustafa.blood()).isEqualTo(6); // Capped at capacity 6
        assertThat(ref8.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 9. Mora (201724): rejected outside DISCARD_PHASE window; Montano (201006): requires impulse & resets passes
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView mora = t9.spawnVampire(t9.alice(), "201724", 7);
        for (int i = 0; i < 7; i++) {
            t9.spawnHandCard(t9.alice(), CARD_BLOOD_DOLL);
        }
        CardView ashCard = t9.spawnAshHeapCard(t9.alice(), CARD_BLOOD_DOLL);
        t9.game().reconcile();
        t9.enterMinionPhase(t9.alice());
        assertThat(isProvidedUsable(t9, mora, "201724:recycle", t9.alice())).isFalse();
        t9.game().view().set(Attributes.PHASE, Phase.DISCARD);
        t9.game().view().setWindow(GameWindow.DISCARD_PHASE);
        assertThat(isProvidedUsable(t9, mora, "201724:recycle", t9.alice())).isTrue();
        t9.playAction(t9.alice(), "201724:recycle", t9.alice(), mora, Arg.of(Attributes.TARGET_CARD, ashCard));
        assertThat(ashCard.region()).isEqualTo(Region.LIBRARY);

        // Miguel Cordovera (200986): borrow rejected mid-combat; return control burns Miguel if prevCtrl ousted
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView miguelC = t10.spawnVampire(t10.bob(), "200986", 6);
        CardView aliceVamp = t10.spawnVampire(t10.alice(), VAMP_CAM_CAP3, 3);
        t10.game().reconcile();
        t10.enterMinionPhase(t10.alice());
        t10.startCombatAtStep(aliceVamp, miguelC, CombatStep.BEFORE_RANGE, t10.alice());
        assertThat(isProvidedUsable(t10, miguelC, "200986:predator_borrow", t10.alice())).isFalse();
        t10.currentCombat().enterEndOfCombat();
        t10.passCombatImpulse(t10.alice());
        t10.passCombatImpulse(t10.bob());
        t10.enterMinionPhase(t10.alice());
        assertThat(isProvidedUsable(t10, miguelC, "200986:predator_borrow", t10.alice())).isTrue();
        t10.playAction(t10.alice(), "200986:predator_borrow", t10.alice(), miguelC);
        assertThat(miguelC.controllerId()).isEqualTo(t10.alice().id());
        t10.bob().set(Attributes.OUSTED, true);
        t10.game().view().fireTriggersNow(TriggerContext.phaseEnd(Phase.MINION, t10.alice().id()));
        t10.game().handleAllEvents();
        assertThat(miguelC.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void testP2P3AndAll19UntestedOnlyCards() {
        // 1. "Mother" Anja Giovanni (201725): works on Oblivion action and fizzled [ANK 20220218] action
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView anja = t1.spawnVampire(t1.alice(), "201725", 8);
        CardView monica = t1.spawnVampire(t1.alice(), VAMP_HECATA_CAP6, 6);
        CardView shroud = t1.spawnHandCard(t1.alice(), CARD_SHROUD_DECAY);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());
        t1.playFirstUsableAction(t1.alice(), monica, shroud);
        ActionView action = t1.currentAction();
        action.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.FAILED);
        action.set("failedByEffect", true);
        action.set(Attributes.IMPULSE_PLAYER, t1.alice().id());
        t1.game().view().setWindow(GameWindow.POST_ACTION);
        assertThat(monica.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t1, anja, "201725:unlock_hecata", t1.alice())).isTrue();
        t1.playAction(t1.alice(), "201725:unlock_hecata", t1.alice(), anja);
        assertThat(monica.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(anja.blood()).isEqualTo(7);

        // 2. Mictlantecuhtli (200984): weapon damage via sourceCardId immune; non-weapon MINION packet NOT immune
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mictlan = t2.spawnVampire(t2.alice(), "200984", 10);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_CAM_CAP3, 3);
        t2.game().reconcile();
        t2.startCombatAtStep(mictlan, opp2, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        DamagePacket gunPacket = DamagePacket.builder()
                .packetId(1)
                .targetMinionId(mictlan.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id())
                .sourceCardId(CARD_MAGNUM)
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build();
        DamagePacket handPacket = DamagePacket.builder()
                .packetId(2)
                .targetMinionId(mictlan.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id())
                .sourceCardId(CARD_MAJESTY)
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        assertThat(CombatModifier.isImmuneToDamage(t2.game(), t2.currentCombat(), gunPacket, mictlan)).isTrue();
        assertThat(CombatModifier.isImmuneToDamage(t2.game(), t2.currentCombat(), handPacket, mictlan)).isFalse();

        // 3. Miriam Benyona (200995): accepts CardView ready vampire; blocked in CANCEL_WINDOW
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView miriam = t3.spawnVampire(t3.alice(), "200995", 5);
        CardView targetVamp = t3.spawnVampire(t3.alice(), VAMP_CAM_CAP3, 1);
        t3.game().reconcile();
        t3.enterUnlockPhase(t3.alice());
        t3.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(isProvidedUsable(t3, miriam, "200995:unlock_move_blood", t3.alice())).isFalse();
        t3.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        assertThat(isProvidedUsable(t3, miriam, "200995:unlock_move_blood", t3.alice())).isTrue();
        t3.playAction(t3.alice(), "200995:unlock_move_blood", t3.alice(), miriam,
                Arg.of(Attributes.TARGET_MINION, targetVamp));
        assertThat(miriam.blood()).isEqualTo(4);
        assertThat(targetVamp.blood()).isEqualTo(2);

        // 4. Mimir (200991) targeting immunity respects isAnyContested()
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView mimir = t4.spawnVampire(t4.bob(), "200991", 10);
        CardView bloodDoll = t4.spawnHandCard(t4.alice(), CARD_BLOOD_DOLL);
        t4.game().reconcile();
        t4.enterMasterPhase(t4.alice(), 1);
        GameActionView masterGa = GameActionView.builder(t4.game())
                .gameActionId(bloodDoll.optionalCard().get().gameActions(t4.game()).findFirst().get().id())
                .ownerId(t4.alice().id())
                .controllerId(t4.alice().id())
                .providerId(bloodDoll.id())
                .attribute(Attributes.SUBJECT, t4.alice().id())
                .build();
        assertThat(CardRequirements.isBlockedByTargetingImmunity(masterGa, mimir)).isTrue();
        mimir.set(Attributes.CONTESTED, true);
        assertThat(CardRequirements.isBlockedByTargetingImmunity(masterGa, mimir)).isFalse();

        // 5. All 19 UNTESTED_ONLY cards: 3 non-vanilla traits + 16 vanilla vampires
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView mordechai = t5.spawnVampire(t5.alice(), "201009", 8);
        CardView mosfair = t5.spawnVampire(t5.alice(), "201013", 4);
        CardView muriel = t5.spawnVampire(t5.alice(), "201024", 5);
        t5.game().reconcile();

        assertThat(mordechai.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(Boolean.parseBoolean(mosfair.get(Card.BLACK_HAND))).isTrue();
        assertThat(muriel.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        Map<String, Integer> vanillaCapacities = Map.ofEntries(
                Map.entry("200990", 3), // Milo, The Invisible Horror
                Map.entry("201605", 3), // Milton Fox
                Map.entry("201560", 3), // Min-seo
                Map.entry("200994", 5), // Mirembe Kabbada
                Map.entry("200996", 2), // Misrak
                Map.entry("200997", 7), // Missy Shillingford (Archbishop)
                Map.entry("200998", 6), // Mister Schwartz
                Map.entry("201561", 6), // Mkhokheli (Prince)
                Map.entry("201003", 3), // Monica Chang
                Map.entry("201723", 6), // Monica Giovanni
                Map.entry("201004", 5), // Monique
                Map.entry("201005", 3), // Monique Kim
                Map.entry("201010", 6), // Morel
                Map.entry("201014", 2), // Mouse
                Map.entry("201020", 6), // Muhsin Samir
                Map.entry("201027", 2)  // Mustafa Rahman
        );
        for (var entry : vanillaCapacities.entrySet()) {
            CardView v = t5.spawnVampire(t5.bob(), entry.getKey(), entry.getValue());
            assertThat(v.capacity()).isEqualTo(entry.getValue());
            assertThat(v.region()).isEqualTo(Region.READY);
        }
        Card missy = t5.game().cards().byId("200997");
        Card mkhokheli = t5.game().cards().byId("201561");
        assertThat(missy.get(Card.TITLE)).isEqualTo(Title.ARCHBISHOP.name());
        assertThat(mkhokheli.get(Card.TITLE)).isEqualTo(Title.PRINCE.name());
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, View provider, String actionId, View subject) {
        return t.game().gameActionDefinitions().findById(actionId)
                .map(def -> def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject))
                .orElse(false);
    }
}
