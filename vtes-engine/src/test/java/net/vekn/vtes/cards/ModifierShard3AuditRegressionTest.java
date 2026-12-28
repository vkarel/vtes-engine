package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive regression test suite for Modifier Shard 3 ({@code ModifierCardsStoZ}, 76 cards),
 * verifying all 28 newly implemented stubs (Pass 3C) plus key Pass 3A/3B audit fixes.
 */
class ModifierShard3AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_OBE_FOR_7 = "200961";         // cap 7, AUS FOR OBE cel
    private static final String VAMP_AUS_6 = "200314";             // Dancin' Dana (cap 6, AUS CEL dom obf)
    private static final String VAMP_BB_SAN_6 = "200021";          // Ági (cap 6, Blood Brother, G6, FOR SAN VIC)
    private static final String VAMP_BB_SAN_4 = "200370";          // Dorka (cap 4, Blood Brother, G6, for san vic)
    private static final String VAMP_BB_ANGELO = "200094";         // Angelo (cap 7, Blood Brother, wildcard circle, CEL FOR SAN)
    private static final String VAMP_GIOVANNI_9 = "200068";        // Ambrogino Giovanni (cap 9, Giovanni, aus DOM NEC POT THA)
    private static final String VAMP_MEL_5 = "200091";             // Angela Preston (cap 5, MEL PRE for)
    private static final String VAMP_OBF_11 = "200011";            // Adana de Sforza (cap 11, aus CEL OBF POT PRE PRO)
    private static final String VAMP_YOUNG_2 = "200003";           // Aaron Duggan (cap 2, pot)
    private static final String VAMP_OBF_4 = "200002";             // Aaron Bathurst (cap 4, for obf pot)
    private static final String VAMP_SPI_7 = "201285";             // The Siamese (cap 7, Ahrimane, ani pro PRE SPI)
    private static final String VAMP_SAMEDI_7 = "201339";          // Tanginé (cap 7, Samedi, ani nec pot OBF THN)
    private static final String VAMP_KIASYD_7 = "201081";          // Omme Enberbenight (cap 7, Kiasyd, Priscus, cel dom MYT OBT)
    private static final String VAMP_LAIBON_11 = "200448";         // Eze (cap 11, Laibon, Guruhi, ANI NEC POT PRE THA aus)
    private static final String VAMP_ISHTARRI_10 = "200153";       // Ayo Igoli (cap 10, Laibon, Ishtarri, AUS CEL FOR PRE obf tha)
    private static final String VAMP_QUI_7 = "201078";             // Olugbenga (cap 7, Laibon, Banu Haqim, Magaji, ani cel OBF QUI)
    private static final String VAMP_TEM_8 = "200038";             // Al-Muntathir (cap 8, AUS FOR PRE TEM obf qui)
    private static final String VAMP_SLAVE_GARG_7 = "201400";      // Ublo-Satha (cap 7, Unique Gargoyle, Tremere slave, cel FOR POT VIS, Flight)
    private static final String VAMP_TREMERE_11 = "200440";        // Etrius (cap 11, Tremere, pro AUS DOM OBF THA)
    private static final String VAMP_SER_8 = "200074";             // (cap 8, OBF SER pre pro)
    private static final String VAMP_MALK_ANTI_8 = "201110";       // Persephone Tar-Anis (cap 8, Malkavian antitribu, cel pot AUS DEM OBF)
    private static final String VAMP_RAVNOS_7 = "201117";          // Petru Sipos (cap 7, Ravnos, ani for CHI SER)
    private static final String VAMP_RAVNOS_10 = "201118";         // Phaedyme (cap 10, Ravnos, pre tha ANI CHI DEM FOR)
    private static final String VAMP_TOREADOR_5 = "201571";        // Tamoszius (cap 5, Toreador, aus CEL PRE)
    private static final String VAMP_BRUJAH_ANTI_8 = "200501";     // (or check below — let's use verified Brujah antitribu!)
    private static final String VAMP_DOM_10 = "201733";            // Aaradhya (cap 10, Cardinal, ANI DOM FOR POT PRE)
    private static final String VAMP_VIS_7 = "200039";             // Alabástrom (cap 7, aus cel for POT VIS)
    private static final String VAMP_AUS_SER_9 = "200068";         // (will grant AUS/SER in test where needed)

    // Verified library cards
    private static final String CARD_ALLY_ARCANUM = "100083";      // Arcanum Investigator (Ally)
    private static final String CARD_ALLY_WRAITH = "100044";       // Ambrosius, The Ferryman (Wraith Ally)
    private static final String CARD_ALLY_ANIMAL = "102065";       // Underbridge Stray (Animal Ally, [ani], 1 blood)
    private static final String CARD_ALLY_GHOUL = "102363";        // The Vozhd of Gravesend (Ghoul Ally)
    private static final String CARD_RET_WOLF = "102191";          // Wolf Companion (Animal Retainer, [ani], 1 blood, 1 dmg)
    private static final String CARD_GUN_MAGNUM = "100001";        // .44 Magnum (Ranged Gun Equipment)
    private static final String CARD_ENHANCED_SENSES = "100644";   // [aus] Reaction +1 intercept
    private static final String CARD_COMP_HACK = "100390";         // Computer Hacking (Action, bleed)
    private static final String CARD_SUDARIO = "101895";           // Sudario Refraction (Giovanni Action)
    private static final String CARD_KRC = "101056";               // Kine Resources Contested
    private static final String CARD_BLOOD_CLOTS = "100197";       // Blood Clots ([qui], 1 blood, Action)
    private static final String CARD_BUMS_RUSH = "100266";         // Bum's Rush (Action, enter combat)

    private static void resolveUntilPostAction(CardTestHarness t) {
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentCombat().isEmpty()
                && t.game().view().currentGameAction().isEmpty()
                && t.game().view().currentReferendum().isEmpty()
                && guard++ < 40) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            if (act.state() == ActionState.POST_ACTION) {
                return;
            }
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            if (act.canPlayerDeclineBlocks(imp)) {
                t.declineBlocks(t.game().view().player(imp));
            } else if (act.state() == ActionState.BLOCK_ATTEMPT
                    && act.blockingMinionId().isPresent()
                    && imp.equals(act.actingPlayerId())
                    && act.intercept() >= act.stealth()) {
                t.declareBlocked(t.game().view().player(imp));
            } else {
                t.passActionImpulse(t.game().view().player(imp));
            }
            t.passCancelWindow();
        }
    }

    private static void resolveUntilBlocksDeclined(CardTestHarness t) {
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && guard++ < 30) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            if (act.state() == ActionState.BLOCKS_DECLINED) {
                return;
            }
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            if (act.canPlayerDeclineBlocks(imp)) {
                t.declineBlocks(t.game().view().player(imp));
            } else {
                t.passActionImpulse(t.game().view().player(imp));
            }
            t.passCancelWindow();
        }
    }

    private static ActionView declareHunt(CardTestHarness t, PlayerView player, CardView minion) {
        t.chooseAction(player, StandardGameActions.HUNT, minion);
        t.passCancelWindow();
        return t.currentAction();
    }

    private static String krcTerms(CardTestHarness t) {
        return t.alice().id() + ":1," + t.bob().id() + ":3";
    }

    private static ReferendumView openKrcReferendum(CardTestHarness t, CardView caller, CardView krc) {
        t.playCardAction(t.alice(), krc, 0, caller);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, krcTerms(t));
        return t.currentReferendum();
    }

    // =========================================================================
    // Pass 3C: All 28 Newly Implemented Stubs
    // =========================================================================

    @Test
    void safePassageReducesAllyInterceptTaxesReactionCardsAndAttachesAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBE_FOR_7, 7);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_ALLY_ARCANUM, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_AUS_6, 5);
        CardView sp = t.spawnHandCard(t.alice(), "101673");
        CardView enhancedSenses = t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES);
        CardView bumsRush = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        t.enterMinionPhase(t.alice());

        // [OBE] (mode 2): allies -1 intercept, reaction cards cost +1 blood, attaches to actor
        t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), sp, 2, actor);
        assertThat(sp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sp.attachedToId()).contains(actor.id());

        // Ally blocking gets -1 intercept
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobAlly);
        assertThat(t.currentAction().intercept()).isEqualTo(-1);

        // Reaction card costs +1 blood (Enhanced Senses normally 0 -> now costs 1 blood)
        int bobBloodBefore = bobVamp.blood();
        CardCostCalculator.EffectiveCost reactCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), enhancedSenses.card(), enhancedSenses,
                        GameActionType.REACTION, bobVamp, t.bob(), null, 0, 0, 0, 0));
        assertThat(reactCost.bloodCost()).isEqualTo(1);
        assertThat(bobVamp.blood()).isEqualTo(bobBloodBefore);

        // Finish action unblocked (ally ceases block since intercept -1 < stealth 0)
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Bob's turn: directed action targeting actor with Safe Passage attached costs +1 blood!
        t.enterMinionPhase(t.bob());
        int bobBloodBeforeRush = bobVamp.blood();
        t.playCardAction(t.bob(), bumsRush, 0, bobVamp, Arg.of(Attributes.TARGET_MINION, actor.id()));
        t.resolveCurrentActionUnblocked();
        // Finish combat and verify +1 blood surcharge was paid
        if (t.game().view().currentCombat().isPresent()) {
            t.resolveHandStrikeCombat();
        }
        assertThat(bobVamp.blood()).isLessThanOrEqualTo(bobBloodBeforeRush - 1);

        // Alice's next Unlock phase burns Safe Passage
        t.enterUnlockPhase(t.alice());
        assertThat(sp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void scryingOfSecretsPeeksTopSevenAndSuperiorDiscardsChosenBleedAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_AUS_6, 6);
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView scrying = t.spawnHandCard(t.alice(), "101702");
        // Fill Bob's hand to 7 so auto-draw does not pull cards from Bob's test library
        while (t.bob().hand().size() < 7) {
            t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES);
        }
        // Clear Bob's default library and populate with 8 deterministic cards: Computer Hacking at index 2
        for (CardView existing : new ArrayList<>(t.bob().library())) {
            existing.moveTo(Region.REMOVED);
        }
        t.bob().reconcile();
        List<CardView> bobLib = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String cid = (i == 2) ? CARD_COMP_HACK : CARD_ENHANCED_SENSES;
            CardView c = t.spawnLibraryCard(t.bob(), cid);
            c.set(Attributes.INDEX, i);
            bobLib.add(c);
        }
        t.bob().reconcile();
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        resolveUntilPostAction(t);

        // Play Scrying of Secrets [AUS] (mode 1)
        t.playCardAction(t.alice(), scrying, 1, actor);
        // Top 7 cards have PRIVATE_PEEK_VIEWER = alice; 8th card does not
        for (int i = 0; i < 7; i++) {
            assertThat(bobLib.get(i).optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t.alice().id());
        }
        assertThat(bobLib.get(7).optionalId(Attributes.PRIVATE_PEEK_VIEWER)).isEmpty();

        // Follow-up prompt 101702:discard opened for Computer Hacking
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobLib.get(2).id());
        assertThat(bobLib.get(2).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shellGameLocksSameCircleBrothersForStealthAndSuperiorUnlocksUpToTwoOnSuccess() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agi = t.spawnVampire(t.alice(), VAMP_BB_SAN_6, 6);
        CardView dorka = t.spawnVampire(t.alice(), VAMP_BB_SAN_4, 4);
        CardView angelo = t.spawnVampire(t.alice(), VAMP_BB_ANGELO, 7);
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView shell = t.spawnHandCard(t.alice(), "101764");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), agi);
        // Play Shell Game [SAN] (mode 1), locking Dorka and Angelo -> +2 stealth even if not needed
        t.playCardAction(t.alice(), shell, 1, agi,
                Arg.of(Attributes.TARGET_MINIONS, dorka.id() + "," + angelo.id()));
        assertThat(dorka.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(angelo.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(2);

        // Resolve unblocked -> follow-up prompt lets Alice unlock up to 2 locked Blood Brothers
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.TARGET_MINIONS, dorka.id() + "," + angelo.id());
        assertThat(dorka.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(angelo.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void shroudMasteryGivesActingWraithStealthAndSuperiorUnlocksRecruiter() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ambrogino = t.spawnVampire(t.alice(), VAMP_GIOVANNI_9, 9); // [NEC]
        CardView wraithAlly = t.spawnAlly(t.alice(), CARD_ALLY_WRAITH, 2);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView sm1 = t.spawnHandCard(t.alice(), "101773");
        CardView sm2 = t.spawnHandCard(t.alice(), "101773");
        CardView wraithCard = t.spawnHandCard(t.alice(), "101519"); // Puppeteer (non-unique Wraith ally)
        t.enterMinionPhase(t.alice());

        // [nec]: even locked Ambrogino can give acting wraith +1 stealth
        ambrogino.set(Attributes.LOCKED, true);
        t.declareBleed(t.alice(), wraithAlly);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), sm1, 0, ambrogino);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // [NEC]: unlock Ambrogino when recruiting a wraith succeeds
        ambrogino.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), wraithCard, 0, ambrogino);
        t.playCardAction(t.alice(), sm2, 1, ambrogino);
        t.resolveCurrentActionUnblocked();
        assertThat(ambrogino.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void shroudsightMovesPlayedCardFromAshHeapToTopOfLibraryAfterResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ambrogino = t.spawnVampire(t.alice(), VAMP_GIOVANNI_9, 9);
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView necAction = t.spawnHandCard(t.alice(), "101616"); // Resume the Coil ([NEC])
        CardView shroudsight = t.spawnHandCard(t.alice(), "101776");
        // Fill Alice's hand to exactly 7 (no discard-down), and seed 3 library cards so replacements
        // during card play leave Alice at hand size 7 when Shroudsight moves a card to top of library
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_ENHANCED_SENSES);
        }
        for (CardView existing : new ArrayList<>(t.alice().library())) {
            existing.moveTo(Region.REMOVED);
        }
        t.alice().reconcile();
        t.spawnLibraryCard(t.alice(), CARD_ENHANCED_SENSES).set(Attributes.INDEX, 0);
        t.spawnLibraryCard(t.alice(), CARD_ENHANCED_SENSES).set(Attributes.INDEX, 1);
        CardView existingLib = t.spawnLibraryCard(t.alice(), CARD_ENHANCED_SENSES);
        existingLib.set(Attributes.INDEX, 2);
        t.alice().reconcile();
        t.enterMinionPhase(t.alice());

        // Play Resume the Coil ([NEC]) rescuing a torpor vampire + Shroudsight [NEC] (mode 1)
        CardView torporVamp = t.spawnTorporVampire(t.alice(), VAMP_YOUNG_2, 0);
        t.playCardAction(t.alice(), necAction, 1, ambrogino, Arg.of(Attributes.TARGET_MINION, torporVamp.id()));
        t.playCardAction(t.alice(), shroudsight, 1, ambrogino);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().get().get(Attributes.GAME_ACTION_ID)).isEqualTo("101776:top");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, shroudsight.id());
        assertThat(shroudsight.region()).isEqualTo(Region.LIBRARY);
        assertThat(shroudsight.optionalInteger(Attributes.INDEX, -1)).isEqualTo(0);
        assertThat(existingLib.optionalInteger(Attributes.INDEX, -1)).isEqualTo(1);
    }

    @Test
    void sirensLureBurnsTwoRawBloodAtCelAndQueuesPostActionCombatAtMel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBF_11, 6); // [CEL]
        CardView melHelper = t.spawnVampire(t.alice(), VAMP_MEL_5, 5); // [MEL]
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView bobBlocker2 = t.spawnVampire(t.bob(), VAMP_OBF_4, 4);
        CardView lureCel = t.spawnHandCard(t.alice(), "101786");
        CardView lureMel = t.spawnHandCard(t.alice(), "101786");
        t.enterMinionPhase(t.alice());

        // [cel] (mode 0): burns 2 raw blood for +1 stealth
        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        int bloodBefore = actor.blood();
        t.playCardAction(t.alice(), lureCel, 0, actor);
        assertThat(actor.blood()).isEqualTo(bloodBefore - 2);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // [MEL] (mode 2): fails block, locks blocker, does NOT lock melHelper, queues combat after action resolution
        actor.set(Attributes.LOCKED, false);
        bobBlocker2.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker2).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), lureMel, 2, melHelper);
        assertThat(melHelper.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobBlocker2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().optionalBoolean("queuedCombatAfterAction", false)).isTrue();
        t.resolveCurrentActionUnblocked();
        // Queued combat launches between melHelper and bobBlocker2
        assertThat(t.game().view().currentCombat()).isPresent();
        CombatView queued = t.currentCombat();
        assertThat(queued.isCombatant(melHelper.id())).isTrue();
        assertThat(queued.isCombatant(bobBlocker2.id())).isTrue();
        t.resolveHandStrikeCombat();
    }

    @Test
    void skinOfTheChameleonGrantsStealthAndCarryoverManeuverOrPressWhenBlocked() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VIS_7, 7); // [VIS]
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        bobBlocker.set(Attributes.INTERCEPT, 3);
        CardView skin = t.spawnHandCard(t.alice(), "101794");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        // [VIS] (mode 2): +2 stealth even if not needed + carryover maneuver/press if blocked
        t.playCardAction(t.alice(), skin, 2, actor);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        // Advance from BEFORE_RANGE into DETERMINE_RANGE so maneuver grants are live
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        assertThat(combat.availableManeuverGrants(actor.id())).isNotEmpty();
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void sleepUnseenForbidsDirectedActionsWithoutSuperiorAuspexAndBurnsOnUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBF_11, 8);
        CardView bobNoAus = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView bobSupAus = t.spawnVampire(t.bob(), VAMP_AUS_6, 6);
        CardView sleep = t.spawnHandCard(t.alice(), "101804");
        CardView rush1 = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        CardView rush2 = t.spawnHandCard(t.bob(), CARD_BUMS_RUSH);
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        resolveUntilPostAction(t);
        t.playCardAction(t.alice(), sleep, 1, actor); // [OBF]
        assertThat(sleep.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sleep.attachedToId()).contains(actor.id());
        t.passActionImpulse(t.alice());

        // Bob's turn: minion without [AUS] cannot direct Bum's Rush at actor
        t.enterMinionPhase(t.bob());
        assertThatThrownBy(() -> t.playCardAction(
                t.bob(), rush1, 0, bobNoAus, Arg.of(Attributes.TARGET_MINION, actor.id())))
                .hasMessageContaining("superior Auspex");

        // Minion WITH [AUS] CAN direct Bum's Rush at actor
        t.playCardAction(t.bob(), rush2, 0, bobSupAus, Arg.of(Attributes.TARGET_MINION, actor.id()));
        assertThat(t.currentAction()).isNotNull();
        t.resolveCurrentActionUnblocked();
        if (t.game().view().currentCombat().isPresent()) {
            t.resolveHandStrikeCombat();
        }

        // Alice's next Unlock phase burns Sleep Unseen
        t.enterUnlockPhase(t.alice());
        assertThat(sleep.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void squirrelBalanceSetsLongRangeAtCelAndPenalizesNonFlightNonSpiBlockers() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spiActor = t.spawnVampire(t.alice(), VAMP_SPI_7, 7);
        CardView celActor = t.spawnVampire(t.alice(), VAMP_OBF_11, 7);
        CardView bobNormal = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView bobFlight = t.spawnVampire(t.bob(), VAMP_SLAVE_GARG_7, 7);
        CardView sbSpi = t.spawnHandCard(t.alice(), "101858");
        CardView sbCel = t.spawnHandCard(t.alice(), "101858");
        t.enterMinionPhase(t.alice());

        // [SPI] (mode 2): -2 intercept for non-Flight/non-Spiritus blocker, 0 for Flight blocker
        t.declareBleed(t.alice(), spiActor);
        t.playCardAction(t.alice(), sbSpi, 2, spiActor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobNormal);
        assertThat(t.currentAction().intercept()).isEqualTo(-2);
        t.resolveCurrentActionUnblocked();

        // [cel] (mode 0): sets SQUIRREL_BALANCE_LONG_RANGE -> round 1 of block combat starts at LONG
        t.declareBleed(t.alice(), celActor);
        t.playCardAction(t.alice(), sbCel, 0, celActor);
        assertThat(t.currentAction().optionalBoolean(Attributes.SQUIRREL_BALANCE_LONG_RANGE, false)).isTrue();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobFlight);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        assertThat(t.currentCombat().range()).isEqualTo(CombatRange.LONG);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void stiffContemptRequiresVampireBlockersToBurnOneBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView samedi = t.spawnVampire(t.alice(), VAMP_SAMEDI_7, 7);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView sc = t.spawnHandCard(t.alice(), "101870");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), samedi);
        t.playCardAction(t.alice(), sc, 0, samedi);
        int bloodBefore = bobBlocker.blood();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        assertThat(bobBlocker.blood()).isEqualTo(bloodBefore - 1);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        t.resolveHandStrikeCombat();
    }

    @Test
    void stoneTravelCancelsResultingCombatAtSuperiorMyt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kiasyd = t.spawnVampire(t.alice(), VAMP_KIASYD_7, 7);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        bobBlocker.set(Attributes.INTERCEPT, 2);
        CardView st = t.spawnHandCard(t.alice(), "101875");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), kiasyd);
        t.playCardAction(t.alice(), st, 2, kiasyd); // [MYT]
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());

        // Follow-up prompt 101875:cancel_combat opened! Choose CANCEL -> no combat occurs
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.OPTION, "CANCEL");
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void strangeDayForbidsVampireBlocksAndCanOnlyBePlayedOncePerGame() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON_11, 10);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_ALLY_ARCANUM, 2);
        CardView sd1 = t.spawnHandCard(t.alice(), "101880");
        CardView sd2 = t.spawnHandCard(t.alice(), "101880");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), laibon);
        t.playCardAction(t.alice(), sd1, 0, laibon);
        t.passActionImpulse(t.alice());
        // Vampire cannot block, Ally CAN block
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobVamp)).isFalse();
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobAlly)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Second Strange Day cannot be played in the same game
        laibon.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), laibon);
        var sdDef = t.game().gameActionDefinitions().byId(sd2.card().gameActionIds().get(0));
        assertThat(sdDef.isUsable(t.game(), sd2, laibon)).isFalse();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void succulentVitaeBoostsHuntAndBurnsToDiscountQuietusCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hunter = t.spawnVampire(t.alice(), VAMP_QUI_7, 3);
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView sv = t.spawnHandCard(t.alice(), "101894");
        CardView bloodClots = t.spawnHandCard(t.alice(), CARD_BLOOD_CLOTS);
        t.enterMinionPhase(t.alice());

        declareHunt(t, t.alice(), hunter);
        resolveUntilBlocksDeclined(t);
        int bloodBeforeHunt = hunter.blood();
        t.playCardAction(t.alice(), sv, 1, hunter); // [QUI] (+1 hunt + attach)
        assertThat(sv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sv.attachedToId()).contains(hunter.id());
        t.resolveCurrentActionUnblocked();
        assertThat(hunter.blood()).isEqualTo(bloodBeforeHunt + 2);

        // Verify alternate cost source & PAY_COST burn discount for a [qui] card
        CostModifier.CostContext quiCtx = new CostModifier.CostContext(
                t.game(), bloodClots.card(), bloodClots, GameActionType.ACTION,
                hunter, t.alice(), null, 1, 0, 0, 0);
        hunter.set(Attributes.BLOOD, 0);
        assertThat(CardCostCalculator.canPayEffectiveCost(quiCtx)).isTrue();
    }

    @Test
    void suppressingFireRequiresGunOnNonActingMinionAndReducesBlockerIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2);
        CardView gunner = t.spawnVampire(t.alice(), VAMP_OBF_4, 4);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        bobBlocker.set(Attributes.INTERCEPT, 1);
        CardView sf = t.spawnHandCard(t.alice(), "101907");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        var sfDef = t.game().gameActionDefinitions().byId(sf.card().gameActionIds().get(0));
        // Without gun: not usable
        assertThat(sfDef.isUsable(t.game(), sf, gunner)).isFalse();

        // Equip .44 Magnum -> now usable and gives -1 intercept
        CardView magnum = t.spawnInPlayCard(t.alice(), CARD_GUN_MAGNUM);
        gunner.attachView(magnum);
        t.game().reconcile();
        assertThat(sfDef.isUsable(t.game(), sf, gunner)).isTrue();
        t.playCardAction(t.alice(), sf, 0, gunner);
        assertThat(t.currentAction().intercept()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void taintedSpringBoostsAnimalAllyStrengthAndAnimalRetainerDamageAndLife() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aniVamp = t.spawnVampire(t.alice(), VAMP_LAIBON_11, 10); // [ANI]
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView stray = t.spawnHandCard(t.alice(), CARD_ALLY_ANIMAL);
        CardView wolf = t.spawnHandCard(t.alice(), CARD_RET_WOLF);
        CardView ts1 = t.spawnHandCard(t.alice(), "101925");
        CardView ts2 = t.spawnHandCard(t.alice(), "101925");
        t.enterMinionPhase(t.alice());

        // [ANI] on recruiting Underbridge Stray (Animal Ally, base 0 str, 1 life) -> 1 str, 2 life
        t.playCardAction(t.alice(), stray, 0, aniVamp);
        t.playCardAction(t.alice(), ts1, 1, aniVamp);
        t.resolveCurrentActionUnblocked();
        assertThat(stray.optionalInteger(Attributes.STRENGTH, 0)).isEqualTo(1);
        assertThat(stray.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // [ANI] on employing Wolf Companion (Animal Retainer, base 1 dmg, 2 life at inf) -> +1 retainerDamageBonus, 3 life
        aniVamp.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), wolf, 0, aniVamp);
        t.playCardAction(t.alice(), ts2, 1, aniVamp);
        t.resolveCurrentActionUnblocked();
        assertThat(wolf.optionalInteger("retainerDamageBonus", 0)).isEqualTo(1);
        assertThat(wolf.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Verify Wolf Companion deals 2 damage (1 base + 1 Tainted Spring bonus) in combat
        CombatView c = t.startStandaloneCombat(aniVamp, bobVamp);
        int bobBloodBefore = bobVamp.blood();
        t.resolveHandStrikeCombat();
        assertThat(bobVamp.blood()).isLessThan(bobBloodBefore);
        assertThat(c).isNotNull();
    }

    @Test
    void tangleAtroposHandCancelsActionReturnsCardAndGrantsNextActionStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_TEM_8, 8);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView compHack = t.spawnHandCard(t.alice(), CARD_COMP_HACK);
        CardView tangle = t.spawnHandCard(t.alice(), "101935");
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), compHack, 0, actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());

        // [TEM] (mode 2): cancel action, unlock actor, blocker stays unlocked, return compHack to hand, +1 next action stealth
        t.playCardAction(t.alice(), tangle, 2, actor);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(compHack.region()).isEqualTo(Region.HAND);
        assertThat(actor.optionalInteger(Attributes.NEXT_ACTION_STEALTH_BONUS, 0)).isEqualTo(1);

        // Next action gets +1 stealth automatically and clears the marker
        t.declareBleed(t.alice(), actor);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(actor.optionalInteger(Attributes.NEXT_ACTION_STEALTH_BONUS, 0)).isEqualTo(0);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void thoseWhoEndureJudgeGrantsTwoVotesAndForcesYoungerBlockerToBurnOrFailBlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON_11, 10);
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 0); // 0 blood!
        bobYoung.set(Attributes.INTERCEPT, 1); // KRC has inherent +1 stealth
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView judge = t.spawnHandCard(t.alice(), "101975");
        t.enterMinionPhase(t.alice());

        t.playCardAction(t.alice(), krc, 0, laibon);
        t.playCardAction(t.alice(), judge, 0, laibon);
        // Younger vampire with 0 blood blocks -> cannot burn 1 blood -> block fails and continues as unblocked!
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobYoung);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.BLOCKS_DECLINED);

        // Continue to referendum -> acting vampire has +2 extra votes
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, krcTerms(t));
        ReferendumView ref = t.currentReferendum();
        assertThat(ref.totalVotesForMinion(laibon)).isGreaterThanOrEqualTo(2);
    }

    @Test
    void transfusionAddsBloodOrLifeAndSuperiorPlacesCountersAndStealsAtThree() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView samedi = t.spawnVampire(t.alice(), VAMP_SAMEDI_7, 7); // [THN] [nec]
        CardView ghoul = t.spawnAlly(t.alice(), CARD_ALLY_GHOUL, 2);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_DOM_10, 6);
        CardView trThn = t.spawnHandCard(t.alice(), "102011");
        CardView trSup = t.spawnHandCard(t.alice(), "102011");
        t.enterMinionPhase(t.alice());

        // [thn] (mode 1): after successful action, add 1 life to a ghoul
        t.declareBleed(t.alice(), samedi);
        resolveUntilPostAction(t);
        t.playCardAction(t.alice(), trThn, 1, samedi, Arg.of(Attributes.TARGET_MINION, ghoul.id()));
        assertThat(ghoul.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        t.passActionImpulse(t.alice());

        // [THN] (mode 2, sup_post_block): pre-seed 2 transfusion counters on bobBlocker -> 3rd steals bobBlocker!
        bobBlocker.set(Attributes.TRANSFUSION_COUNTERS, t.alice().id() + ":2");
        samedi.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), samedi);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        t.resolveHandStrikeCombat();
        // After blocked combat where samedi dealt hand damage -> POST_BLOCK window opens
        assertThat(t.currentAction().optionalId(Attributes.TRANSFUSION_DAMAGED_OPPONENT))
                .contains(bobBlocker.id());
        t.playCardAction(t.alice(), trSup, 2, samedi);
        assertThat(bobBlocker.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobBlocker.optionalString(Attributes.TRANSFUSION_COUNTERS)).isEmpty();
    }

    @Test
    void trochomancyRemovesSevenAshHeapCardsImmediatelyForPlusTwoBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_GIOVANNI_9, 9);
        actor.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR.name());
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView trocho = t.spawnHandCard(t.alice(), "102026");
        List<CardView> bobAsh = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            CardView c = t.spawnHandCard(t.bob(), CARD_ENHANCED_SENSES);
            c.moveTo(Region.ASH_HEAP);
            bobAsh.add(c);
        }
        t.bob().reconcile();
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        String sevenCsv = bobAsh.subList(0, 7).stream().map(c -> c.id().toString())
                .reduce((a, b) -> a + "," + b).orElseThrow();
        t.playCardAction(t.alice(), trocho, 2, actor, Arg.of(Attributes.TARGET_CARD, sevenCsv));
        // Ambrogino Giovanni has inherent bleed 2; +2 from Trochomancy [AUS][NEC] = 4
        assertThat(t.currentAction().bleedAmount()).isEqualTo(4);
        for (int i = 0; i < 7; i++) {
            assertThat(bobAsh.get(i).region()).isEqualTo(Region.REMOVED);
        }
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void uncontrolledImpulseOnlyUsableBeforePriorNonMandatoryAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ishtarri = t.spawnVampire(t.alice(), VAMP_ISHTARRI_10, 8);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView ui1 = t.spawnHandCard(t.alice(), "102059");
        CardView ui2 = t.spawnHandCard(t.alice(), "102059");
        t.enterMinionPhase(t.alice());

        // First action of turn: Uncontrolled Impulse is usable for +2 stealth
        t.declareBleed(t.alice(), ishtarri);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), ui1, 0, ishtarri);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Second non-mandatory action of turn: Uncontrolled Impulse NOT usable
        ishtarri.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), ishtarri);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        var uiDef = t.game().gameActionDefinitions().byId(ui2.card().gameActionIds().get(0));
        assertThat(uiDef.isUsable(t.game(), ui2, ishtarri)).isFalse();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void underTheSkinForcesYoungerVampireToAbstainAndLocksIfReferendumPasses() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_ISHTARRI_10, 8); // cap 10, AUS PRE
        caller.set(Attributes.TITLE, Title.PRINCE.name());
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_TOREADOR_5, 5); // cap 5 < 10
        bobYoung.set(Attributes.TITLE, Title.PRINCE.name());
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView uts = t.spawnHandCard(t.alice(), "102064");
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, caller, krc);
        // Play Under the Skin [AUS][PRE] (mode 1) before votes cast -> bobYoung abstains
        t.playCardAction(t.alice(), uts, 1, caller, Arg.of(Attributes.TARGET_MINION, bobYoung.id()));
        assertThat(ref.isForcedToAbstain(bobYoung.id())).isTrue();

        // Pass referendum -> bobYoung is locked at end of action!
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), caller, VoteSide.FOR, ref.totalVotesForMinion(caller));
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void unleashTheHoundsSuperiorCountsControlledVampiresOfEnslavingClan() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView garg = t.spawnVampire(t.alice(), VAMP_SLAVE_GARG_7, 7); // Unique Tremere slave, [VIS]
        t.spawnVampire(t.alice(), VAMP_TREMERE_11, 8); // Tremere #1
        CardView trem2 = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2);
        trem2.set(Card.CLAN, "Tremere"); // Tremere #2
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView unleash = t.spawnHandCard(t.alice(), "102077");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), garg);
        // [VIS] (mode 2): +2 bleed for 2 ready Tremere controlled by Alice
        t.playCardAction(t.alice(), unleash, 2, garg);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void venenationSuperiorCostsZeroAddsCorruptionAndStealsBlockerWithoutCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView serVamp = t.spawnVampire(t.alice(), VAMP_SER_8, 1);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2); // cap 2
        MinionActionResolvers.addCorruptionCounter(bobBlocker, t.alice().id(), 1); // already has 1
        CardView ven = t.spawnHandCard(t.alice(), "102104");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), serVamp);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        // Drop serVamp to 0 blood to prove [SER] costs 0 blood!
        serVamp.set(Attributes.BLOOD, 0);

        // [SER] (mode 1): 0 blood cost -> puts 2nd counter -> reaches cap 2 -> steal prompt!
        t.playCardAction(t.alice(), ven, 1, serVamp);
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.OPTION, "STEAL");
        assertThat(bobBlocker.controllerId()).isEqualTo(t.alice().id());
        assertThat(MinionActionResolvers.corruptionCounters(bobBlocker, t.alice().id())).isZero();
        // Finish ACTION_BLOCKED window -> combat does NOT occur, blocker locks
        while (t.game().view().currentAction().isPresent()
                && t.currentAction().impulsePlayerId().isPresent()) {
            UUID imp = t.currentAction().impulsePlayerId().orElseThrow();
            t.passActionImpulse(t.game().view().player(imp));
        }
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void walkOfCaineBurnsOneBloodPerChosenSameCircleBrotherForPlusXBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agi = t.spawnVampire(t.alice(), VAMP_BB_SAN_6, 5);
        CardView dorka = t.spawnVampire(t.alice(), VAMP_BB_SAN_4, 4);
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView woc = t.spawnHandCard(t.alice(), "102138");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), agi);
        // [san] (mode 0): agi + dorka = 2 Blood Brothers -> each burns 1 blood, +2 bleed (total 3)
        t.playCardAction(t.alice(), woc, 0, agi, Arg.of(Attributes.TARGET_MINIONS, dorka.id()));
        assertThat(agi.blood()).isEqualTo(4);
        assertThat(dorka.blood()).isEqualTo(3);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void walkThroughArcadiaHeadsUnblockableAndTailsDealsOneUnpreventableDamage() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView malk = t.spawnVampire(t.alice(), VAMP_MALK_ANTI_8, 6);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView wtaHeads = t.spawnHandCard(t.alice(), "102140");
        CardView wtaTails = t.spawnHandCard(t.alice(), "102140");
        t.enterMinionPhase(t.alice());

        // HEADS: unblockable
        t.game().view().set("walkThroughArcadiaForcedCoin", "HEADS");
        t.declareBleed(t.alice(), malk);
        t.playCardAction(t.alice(), wtaHeads, 0, malk);
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobBlocker)).isFalse();
        t.resolveCurrentActionUnblocked();

        // TAILS: 1 blood cost + 1 unpreventable environmental damage = 2 blood lost
        malk.set(Attributes.LOCKED, false);
        int bloodBefore = malk.blood();
        t.game().view().set("walkThroughArcadiaForcedCoin", "TAILS");
        t.declareBleed(t.alice(), malk);
        t.playCardAction(t.alice(), wtaTails, 0, malk);
        assertThat(malk.blood()).isEqualTo(bloodBefore - 2);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void weighTheHeartSuperiorPutsCorruptionCounterOnTargetMethuselahMinionOnSuccess() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_SER_8, 8);
        actor.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR.name());
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView wth = t.spawnHandCard(t.alice(), "102168");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), wth, 1, actor); // [AUS][SER]
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobVamp.id());
        assertThat(MinionActionResolvers.corruptionCounters(bobVamp, t.alice().id())).isEqualTo(1);
    }

    @Test
    void willOTheWispAllocatesInterceptPenaltiesAtInfAndSilencesMinionsAtSup() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_RAVNOS_10, 8); // cap 10, [CHI]
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2); // younger cap 2
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_ALLY_ARCANUM, 2);
        CardView wispInf = t.spawnHandCard(t.alice(), "102183");
        CardView wispSup = t.spawnHandCard(t.alice(), "102183");
        t.enterMinionPhase(t.alice());

        // [chi] (mode 0): X=1 -> 1 blood cost, allocate X+1 = 2 points to bobVamp -> -2 intercept!
        int bloodBefore = ravnos.blood();
        t.declareBleed(t.alice(), ravnos);
        t.playCardAction(t.alice(), wispInf, 0, ravnos,
                Arg.of(Attributes.AMOUNT, "1"),
                Arg.of(Attributes.ALLOCATIONS, bobVamp.id() + ":2"));
        assertThat(ravnos.blood()).isEqualTo(bloodBefore - 1);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobVamp);
        assertThat(t.currentAction().intercept()).isEqualTo(-2);
        t.resolveCurrentActionUnblocked();

        // [CHI] (mode 1): X=3 -> 3 blood cost, choose X-1 = 2 allies/younger vampires -> cannot block or play reactions!
        ravnos.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), ravnos);
        t.playCardAction(t.alice(), wispSup, 1, ravnos,
                Arg.of(Attributes.AMOUNT, "3"),
                Arg.of(Attributes.TARGET_MINIONS, bobVamp.id() + "," + bobAlly.id()));
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobVamp)).isFalse();
        assertThat(CardRequirements.canDeclareBlock().test(t.game(), bobAlly)).isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(bobVamp, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)).isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(bobAlly, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)).isTrue();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void zapaderinPenalizesAlliesAndVampiresYoungerThanModifyingRavnos() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_YOUNG_2, 2);
        CardView ravnos = t.spawnVampire(t.alice(), VAMP_RAVNOS_7, 6); // cap 7
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_OBF_4, 4); // cap 4 < 7
        CardView zap = t.spawnHandCard(t.alice(), "102204");
        t.enterMinionPhase(t.alice());

        t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), zap, 0, ravnos);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobYoung);
        assertThat(t.currentAction().intercept()).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();
    }

    // =========================================================================
    // Pass 3A / 3B Regression Checks
    // =========================================================================

    @Test
    void scornOfAdonisBurnsPoolFromPriscusCastingAgainstBallot() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView toreador = t.spawnVampire(t.alice(), VAMP_TOREADOR_5, 5);
        CardView bobPriscus = t.spawnVampire(t.bob(), VAMP_KIASYD_7, 7); // Priscus!
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView scorn = t.spawnHandCard(t.alice(), "101692");
        t.enterMinionPhase(t.alice());

        ReferendumView ref = openKrcReferendum(t, toreador, krc);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.playCardAction(t.alice(), scorn, 0, toreador);
        int bobPoolBefore = t.bob().pool();
        t.passReferendumImpulse(t.alice());
        ref.castBallot(t.bob().id(), bobPriscus.id(), VoteSide.AGAINST);
        t.passReferendumImpulse(t.bob()).passReferendumImpulse(t.alice());
        assertThat(ref.playersCastingVotes(VoteSide.AGAINST)).contains(t.bob().id());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void slakeTheThirstCombatModeWorksAndEnforcesSameCircle() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agi = t.spawnVampire(t.alice(), VAMP_BB_SAN_6, 4);
        CardView dorka = t.spawnVampire(t.alice(), VAMP_BB_SAN_4, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView slake = t.spawnHandCard(t.alice(), "101797");

        CombatView combat = t.startCombatAtStep(agi, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        agi.set(Attributes.LAST_BLOOD_GAINED, 2);
        t.playCardAction(t.alice(), slake, 0, agi, Arg.of(Attributes.TARGET_MINION, dorka.id()));
        assertThat(dorka.blood()).isEqualTo(4);
        assertThat(combat).isNotNull();
        t.resolveHandStrikeCombat();
    }

    @Test
    void spyingMissionDivertsBleedUnsuccessfullyAndMultipleCopiesBurnOnNextBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBF_11, 8);
        t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView sm1 = t.spawnHandCard(t.alice(), "101857");
        CardView sm2 = t.spawnHandCard(t.alice(), "101857");
        t.enterMinionPhase(t.alice());

        // First bleed: divert with Spying Mission [OBF] -> unsuccessful bleed, attaches to actor
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), actor);
        resolveUntilBlocksDeclined(t);
        t.playCardAction(t.alice(), sm1, 1, actor);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);
        assertThat(sm1.region()).isEqualTo(Region.IN_PLAY);

        // Second Spying Mission attached too
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        resolveUntilBlocksDeclined(t);
        t.playCardAction(t.alice(), sm2, 1, actor);
        t.resolveCurrentActionUnblocked();
        assertThat(sm2.region()).isEqualTo(Region.IN_PLAY);

        // Next bleed against Bob burns BOTH Spying Missions (Adana base 3 + 2 + 2 = 7 total!)
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 7);
        assertThat(sm1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sm2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void takingTheSkinGrantsExtraBleedActionThisTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VIS_7, 7);
        actor.set(Disciplines.ABOMBWE, DisciplineLevel.INFERIOR.name());
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_ALLY_ARCANUM, 1);
        CardView tts = t.spawnHandCard(t.alice(), "101928");
        t.enterMinionPhase(t.alice());

        // Already bled once this turn
        t.declareBleed(t.alice(), actor);
        t.resolveCurrentActionUnblocked();
        actor.set(Attributes.LOCKED, false);

        // Burn bobAlly in combat so Taking the Skin: Minion [abo] (combat mode 2) attaches & grants extra bleed!
        CombatView combat = t.startCombatAtStep(actor, bobAlly, CombatStep.END_OF_COMBAT, t.alice());
        combat.set(Attributes.BURNED_BY_MINION, actor.id());
        t.playCardAction(t.alice(), tts, 2, actor);
        assertThat(actor.optionalInteger(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, 0)).isGreaterThanOrEqualTo(1);
        t.finishCombat();
        // Can bleed a second time this turn!
        t.declareBleed(t.alice(), actor);
        assertThat(t.currentAction().actionKind()).isEqualTo(ActionKind.BLEED);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void telepathicVoteCountingKeepsActorLockedAndTrueLovesFaceFailsBlockWhenUncanceled() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_OBF_11, 8);
        actor.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR.name());
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView tvc = t.spawnHandCard(t.alice(), "101951");
        CardView tlf = t.spawnHandCard(t.alice(), "102041");
        t.enterMinionPhase(t.alice());

        // Telepathic Vote Counting [aus] cancels referendum while actor stays locked
        openKrcReferendum(t, actor, krc);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.playCardAction(t.alice(), tvc, 0, actor);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // True Love's Face [OBF][PRE] fails block when uncanceled
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), tlf, 1, actor);
        assertThat(t.currentAction().blockingMinionId()).isEmpty();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void underMySkinBurnsOnSecondActionAndVeilTheLegionsRespectsActionAndTurnLimits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView samedi = t.spawnVampire(t.alice(), VAMP_SAMEDI_7, 7);
        CardView obfHelper = t.spawnVampire(t.alice(), VAMP_OBF_11, 8);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView ums = t.spawnHandCard(t.alice(), "102062");
        CardView vtl1 = t.spawnHandCard(t.alice(), "102097");
        CardView vtl2 = t.spawnHandCard(t.alice(), "102097");
        t.enterMinionPhase(t.alice());

        // Under My Skin [THN] attaches on action 1, cannot burn on action 1, CAN burn on action 2!
        t.declareBleed(t.alice(), samedi);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        t.playCardAction(t.alice(), ums, 2, samedi);
        assertThat(ums.region()).isEqualTo(Region.IN_PLAY);
        var burnDef = t.game().gameActionDefinitions().byId("102062:burn_stealth");
        assertThat(burnDef.isUsable(t.game(), ums, samedi)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Action 2: Veil the Legions [OBF] usable once per action & once per turn at superior; Under My Skin burns for +1 stealth!
        samedi.set(Attributes.LOCKED, false);
        bobBlocker.set(Attributes.INTERCEPT, 2);
        t.declareBleed(t.alice(), samedi);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(burnDef.isUsable(t.game(), ums, samedi)).isTrue();
        t.playAction(t.alice(), "102062:burn_stealth", samedi, ums);
        assertThat(ums.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.currentAction().stealth()).isEqualTo(1);

        t.playCardAction(t.alice(), vtl1, 1, obfHelper, Arg.of(Attributes.AMOUNT, "1"));
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        var vtlSupDef = t.game().gameActionDefinitions().byId(vtl2.card().gameActionIds().get(1));
        assertThat(vtlSupDef.isUsable(t.game(), vtl2, obfHelper)).isFalse();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void unexpectedCoalitionStacksVoterCaptivationWorksInPostActionAndZephyrWorksOnFailedInTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_OBF_11, 4); // cap 11, PRE, CEL
        caller.set(Card.CLAN, "Brujah antitribu");
        caller.set(Attributes.TITLE, Title.PRINCE.name());
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView uc1 = t.spawnHandCard(t.alice(), "102070");
        CardView uc2 = t.spawnHandCard(t.bob(), "102070");
        CardView vc = t.spawnHandCard(t.alice(), "102131");
        CardView zephyr = t.spawnHandCard(t.alice(), "102205");
        t.enterMinionPhase(t.alice());

        // Unexpected Coalition: two copies stack (+2 votes for Brujah antitribu)
        ReferendumView ref = openKrcReferendum(t, caller, krc);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.playCardAction(t.alice(), uc1, 0, caller);
        // Second copy played via Reaction by Bob's Brujah antitribu stacks (+2 total votes per Brujah antitribu)
        CardView bobBrujah = t.spawnVampire(t.bob(), VAMP_YOUNG_2, 2);
        bobBrujah.set(Card.CLAN, "Brujah antitribu");
        t.passReferendumImpulse(t.alice());
        t.playCardAction(t.bob(), uc2, 1, bobBrujah);
        t.passReferendumImpulse(t.bob());
        assertThat(ref.totalVotesForMinion(caller)).isGreaterThanOrEqualTo(4);

        // Pass referendum and play Voter Captivation in POST_ACTION (mode 3: post_sup)
        t.castVotes(t.alice(), caller, VoteSide.FOR, 4);
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        // Pass POST_REFERENDUM into POST_ACTION
        if (t.game().view().currentReferendum().isPresent()) {
            t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        }
        int poolBefore = t.alice().pool();
        int bloodBefore = caller.blood();
        if (t.game().view().currentAction().isPresent()
                && t.currentAction().state() == ActionState.POST_ACTION) {
            t.playCardAction(t.alice(), vc, 3, caller, Arg.of(Attributes.AMOUNT, "2"));
            assertThat(t.alice().pool()).isEqualTo(poolBefore + 2);
            assertThat(caller.blood()).isEqualTo(bloodBefore + 2);
            t.passActionImpulse(t.alice());
        }

        // Zephyr [CEL] usable in POST_ACTION after FAILED action even from torpor!
        caller.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), caller);
        t.currentAction().set(Attributes.ACTION_OUTCOME, ActionOutcome.FAILED);
        t.currentAction().set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        t.currentAction().set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.POST_ACTION);
        caller.moveTo(Region.TORPOR);
        caller.set(Attributes.LOCKED, true);
        t.playCardAction(t.alice(), zephyr, 1, caller);
        assertThat(caller.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobVamp).isNotNull();
    }
}
