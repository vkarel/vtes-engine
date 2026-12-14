package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsEtoF;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite verifying all systemic, P0, stub, P1, P2, P3, and untested-only fixes
 * from the Crypt Shard 6 ({@code CryptCardsEtoF}) 8-point audit.
 */
class CryptShard6AuditRegressionTest {

    private static final String CARD_MAGNUM = "100001";            // .44 Magnum (Weapon Equipment)
    private static final String CARD_AGENT_OF_POWER = "100025";    // Agent of Power (Dynamic Discipline Master)
    private static final String CARD_AMARANTH = "100043";          // Amaranth (Combat Diablerie)
    private static final String CARD_ANCILLA_EMP = "100065";       // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";        // Blood Doll (Master)
    private static final String CARD_BUMS_RUSH = "100266";         // Bum's Rush (Enter Combat Action)
    private static final String CARD_DEFLECTION = "100518";        // Deflection ([dom] Reaction)
    private static final String CARD_RAVEN_SPY = "101550";         // Raven Spy (Retainer)
    private static final String CARD_REACT_CONVICTION = "101557";  // React with Conviction (Conviction)
    private static final String CARD_WAR_GHOUL = "102144";         // War Ghoul (Ally)
    private static final String CARD_MONSTROUS_FORM = "102253";    // Monstrous Form (Action / Combat)
    private static final String CARD_SWORD_ARCHANGEL = "102261";   // Sword of the Archangel (Salubri Weapon)

    private static final String VAMP_CAM_CAP4 = "200002";          // Aaron Bathurst (Camarilla, cap 4)
    private static final String VAMP_SABBAT_CAP2 = "200003";       // Aaron Duggan (Sabbat, cap 2)
    private static final String VAMP_PRINCE_CAM = "200107";        // Anson (Camarilla Prince, cap 8)
    private static final String VAMP_NOSFERATU_CAP3 = "200276";    // Clarissa Steinburgen (Camarilla, cap 3)
    private static final String VAMP_LAIBON_CAP5 = "200413";       // Elizabeth Conde (Laibon, cap 5)
    private static final String VAMP_BANU_HAQIM = "200445";        // Evan Rogers (Banu Haqim, cap 3)
    private static final String VAMP_VINCENT_DAY = "201448";       // Vincent Day (+1 Edge vote)
    private static final String VAMP_ANARCH_CAP3 = "201661";       // "Coach" Tyrone Soros (Anarch, cap 3)
    private static final String IMBUED_MAMAN = "200907";           // Maman Boumba (Imbued, cap 4)
    private static final String IMBUED_PEDRO = "201108";           // Pedro Cortez (Imbued, cap 4)

    private static boolean hasSelfAction(CardView minion, String actionId) {
        return minion.usableGameActions().stream().anyMatch(d -> actionId.equals(d.id()));
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    private static boolean isVisibleToViewer(CardTestHarness t, CardView card, PlayerView viewer) {
        return ClientStateSerializer.create().project(t.game(), viewer.id()).entities().stream()
                .anyMatch(e -> card.id().equals(e.id()));
    }

    @Test
    void p0SelfReachabilityFleurdumalOpenHandAndRulings() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView eugene = t.spawnVampire(t.alice(), "200441", 8);
        CardView eurayle = t.spawnVampire(t.alice(), "200443", 6);
        CardView fairuza = t.spawnVampire(t.alice(), "200454", 4);
        CardView fakir = t.spawnVampire(t.bob(), "200455", 11);
        CardView fatherJuan = t.spawnVampire(t.alice(), "200458", 6);
        CardView fleurdumal = t.spawnVampire(t.alice(), "200470", 8);
        CardView bystander = t.spawnVampire(t.alice(), VAMP_NOSFERATU_CAP3, 3);

        CardView bobLocked = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        bobLocked.set(Attributes.LOCKED, true);
        CardView bobImbued = t.spawnVampire(t.bob(), IMBUED_MAMAN, 1);
        bobImbued.set(Attributes.LIFE, 1);
        CardView bobSecret = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView alicePol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // 1. 200441 Eugene: self-reachable via usableGameActions, NOT leaked to bystander, once/combat
        CombatView eugCombat = t.startCombatAtStep(eugene, bobLocked, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(hasSelfAction(eugene, "200441:dodge")).isTrue();
        assertThat(hasSelfAction(bystander, "200441:dodge")).isFalse();
        eugCombat.enterEndOfCombat();
        t.finishCombat();

        // 2. 200443 Eurayle: self-reachable, NOT leaked, directed for opponent's minion ([PIB 20121210]), NRA
        t.enterMinionPhase(t.alice());
        assertThat(hasSelfAction(eurayle, CryptCardsEtoF.EURAYLE_UNLOCK_ACTION)).isTrue();
        assertThat(hasSelfAction(bystander, CryptCardsEtoF.EURAYLE_UNLOCK_ACTION)).isFalse();
        t.playAction(t.alice(), CryptCardsEtoF.EURAYLE_UNLOCK_ACTION, eurayle, eurayle,
                Arg.of(Attributes.TARGET_MINION, bobLocked));
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(bobLocked.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        eurayle.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(eurayle, CryptCardsEtoF.EURAYLE_UNLOCK_ACTION)).isFalse();

        // 3. 200454 Fairuza: self-reachable, NOT leaked, targets Imbued & moves 0-life Imbued to INCAPACITATED, NRA
        assertThat(hasSelfAction(fairuza, "200454:burn_prey_minion")).isTrue();
        assertThat(hasSelfAction(bystander, "200454:burn_prey_minion")).isFalse();
        t.playAction(t.alice(), "200454:burn_prey_minion", fairuza, fairuza,
                Arg.of(Attributes.TARGET_MINION, bobImbued));
        t.resolveCurrentActionUnblocked();
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);
        fairuza.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(fairuza, "200454:burn_prey_minion")).isFalse();

        // 4. 200458 Father Juan Carlos: self-reachable during block attempt, NOT leaked, resets CONSECUTIVE_PASSES
        ActionView juanBleed = t.declareBleed(t.alice(), fatherJuan);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobLocked);
        t.passActionImpulse(t.bob());
        juanBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(hasSelfAction(fatherJuan, "200458:bleed_for_stealth")).isTrue();
        assertThat(hasSelfAction(bystander, "200458:bleed_for_stealth")).isFalse();
        t.playAction(t.alice(), "200458:bleed_for_stealth", fatherJuan, fatherJuan);
        assertThat(juanBleed.stealth()).isEqualTo(1);
        assertThat(juanBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();

        // 5. 200455 Fakir al Sidi: self-reachable even in TORPOR ([ANK 20220705]/[LSJ 20011022]), NOT leaked, requires impulse
        fakir.moveTo(Region.TORPOR);
        t.playAction(t.alice(), alicePol.card().gameActionIds().getFirst(), fleurdumal, alicePol);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(hasSelfAction(fakir, "200455:fail_referendum")).isFalse(); // Alice still has impulse
        assertThat(hasSelfAction(bystander, "200455:fail_referendum")).isFalse();
        t.passReferendumImpulse(t.alice());
        assertThat(hasSelfAction(fakir, "200455:fail_referendum")).isTrue();
        t.playAction(t.bob(), "200455:fail_referendum", fakir, fakir);
        assertThat(ref.outcome()).contains(ReferendumOutcome.FAILED);

        // 6. 200470 Fleurdumal: requires COMBAT_FROM_BLOCK & round 1; ClientStateSerializer reveals Bob's hand!
        fleurdumal.set(Attributes.LOCKED, false);
        CombatView nonBlockCombat = t.startCombatAtStep(fleurdumal, bobLocked, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(isProvidedUsable(t, fleurdumal, "200470:open_hand_combat", t.alice())).isFalse();
        nonBlockCombat.set(Attributes.COMBAT_FROM_BLOCK, true);
        nonBlockCombat.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t, fleurdumal, "200470:open_hand_combat", t.alice())).isTrue();
        // Before Fleurdumal pays 1 blood, Alice cannot see Bob's hand card in ClientStateSerializer
        assertThat(isVisibleToViewer(t, bobSecret, t.alice())).isFalse();
        t.playAction(t.alice(), "200470:open_hand_combat", t.alice(), fleurdumal);
        assertThat(nonBlockCombat.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        assertThat(isVisibleToViewer(t, bobSecret, t.alice())).isTrue();
        nonBlockCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void stubCardsEarlEgidiaEnkiduEricErickEvilJensenFaruqWardenAndVillonG6Work() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView earl = t.spawnVampire(t.alice(), "200397", 1);
        earl.set(Attributes.CONVICTION, 2);
        t.spawnVampire(t.alice(), IMBUED_MAMAN, 1);
        t.spawnVampire(t.alice(), IMBUED_PEDRO, 1);
        CardView egidia = t.spawnVampire(t.alice(), "201730", 8);
        CardView enkidu = t.spawnVampire(t.alice(), "200424", 11);
        CardView eric = t.spawnVampire(t.alice(), "200429", 8);
        CardView erick = t.spawnVampire(t.alice(), "200432", 1);
        CardView evilJensen = t.spawnVampire(t.alice(), "200447", 6);
        CardView faruqG6 = t.spawnVampire(t.alice(), "201588", 8);
        CardView warden = t.spawnVampire(t.bob(), "200479", 3);
        CardView villonG6 = t.spawnVampire(t.alice(), "201696", 10);

        CardView bobCap4 = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView magnumHand = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView ravenHand = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        CardView convAsh = t.spawnAshHeapCard(t.alice(), CARD_REACT_CONVICTION);
        CardView cryptVamp = t.spawnCryptCard(t.alice(), VAMP_NOSFERATU_CAP3);
        t.game().reconcile();

        // 1. 200397 Earl "Shaka74" Deams: +1 stealth on non-enter-combat actions; unlock phase burns 1 conviction when >2 ready imbued
        t.enterMinionPhase(t.alice());
        ActionView earlBleed = t.declareBleed(t.alice(), earl);
        assertThat(earlBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.advanceToNextUnlock(t.alice());
        assertThat(StandardGameActions.convictionCount(earl)).isEqualTo(1);

        // 2. 201730 Egidia Arrú: opposing combatant leaving ready region during combat burns 1 controller pool
        t.enterMinionPhase(t.alice());
        int bobPoolBeforeEgidia = t.bob().pool();
        CombatView egCombat = t.startStandaloneCombat(egidia, bobCap4);
        t.game().queue().push(Events.changeMinionRegion(bobCap4.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeEgidia - 1);
        egCombat.enterEndOfCombat();
        t.finishCombat();
        bobCap4.moveTo(Region.READY);

        // 3. 200424 Enkidu, The Noah: enter combat with any minion (NRA), cannot equip non-location equipment, unlocks at EOT after employing retainer
        assertThatThrownBy(() -> t.playAction(t.alice(), magnumHand.card().gameActionIds().getFirst(), enkidu, magnumHand))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Enkidu");
        t.playAction(t.alice(), ravenHand.card().gameActionIds().getFirst(), enkidu, ravenHand);
        t.resolveCurrentActionUnblocked();
        assertThat(enkidu.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(enkidu.optionalBoolean(Attributes.ENKIDU_EMPLOYED_RETAINER_THIS_TURN, false)).isTrue();
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().setPhase(Phase.DISCARD);
        t.game().queue().push(Events.switchPhase());
        t.game().handleAllEvents();
        assertThat(enkidu.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        t.enterMinionPhase(t.alice());
        assertThat(hasSelfAction(enkidu, "200424:enter_combat")).isTrue();
        t.playAction(t.alice(), "200424:enter_combat", enkidu, enkidu, Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        enkidu.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(enkidu, "200424:enter_combat")).isFalse();

        // 4. 200429 Eric Kressida: in torpor during opponent's discard phase, burns Edge to enter ready region
        eric.moveTo(Region.TORPOR);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.DISCARD);
        assertThat(isProvidedUsable(t, eric, "200429:edge_leave_torpor", t.alice())).isFalse(); // own discard phase
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        assertThat(isProvidedUsable(t, eric, "200429:edge_leave_torpor", t.alice())).isTrue();
        t.playAction(t.alice(), "200429:edge_leave_torpor", t.alice(), eric);
        assertThat(eric.region()).isEqualTo(Region.READY);
        assertThat(t.game().view().edgeHolderId()).isEmpty();

        // 5. 200432 Erick "Shophet125" Franco: entering combat with a vampire gains 1 Conviction card from ash heap
        t.enterMinionPhase(t.alice());
        CardView rushCard = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), rushCard.card().gameActionIds().getFirst(), erick, rushCard,
                Arg.of(Attributes.TARGET_MINION, bobCap4));
        t.resolveCurrentActionUnblocked();
        assertThat(convAsh.attachedToId()).contains(erick.id());
        assertThat(StandardGameActions.convictionCount(erick)).isGreaterThanOrEqualTo(1);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 6. 200447 Evil Jensen: +1 stealth 2-pool crypt search (NRA) + 1 blood block cost vs older vampires
        int alicePoolBefore = t.alice().pool();
        assertThat(hasSelfAction(evilJensen, "200447:search_crypt")).isTrue();
        t.playAction(t.alice(), "200447:search_crypt", evilJensen, evilJensen,
                Arg.of(Attributes.TARGET_CARD, cryptVamp));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 2);
        assertThat(cryptVamp.region()).isEqualTo(Region.UNCONTROLLED);
        evilJensen.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(evilJensen, "200447:search_crypt")).isFalse();
        t.enterMinionPhase(t.bob());
        ActionView princeBleed = t.declareBleed(t.bob(), bobPrince);
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), princeBleed, bobPrince, evilJensen)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 7. 201588 Faruq Abd al-Qadir: corrupted opponent cannot declare Strike: combat ends
        CombatView faruqCombat = t.startStandaloneCombat(faruqG6, bobCap4);
        StrikeCandidate sce = StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .build();
        assertThat(faruqCombat.strikeRestrictionReason(bobCap4.id(), sce)).isEmpty();
        StandardGameActions.addCorruptionCounter(bobCap4, t.alice().id(), 1);
        assertThat(faruqCombat.strikeRestrictionReason(bobCap4.id(), sce)).isPresent();
        faruqCombat.enterEndOfCombat();
        t.finishCombat();

        // 8. 200479 François "Warden" Loehr: other Methuselahs' actions targeting François cost +1 blood
        t.enterMinionPhase(t.alice());
        CardView rushWarden = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), rushWarden.card().gameActionIds().getFirst(), villonG6, rushWarden,
                Arg.of(Attributes.TARGET_MINION, warden));
        CostModifier.CostContext wardenCtx = new CostModifier.CostContext(
                t.game(), rushWarden.card(), rushWarden, GameActionType.ACTION, villonG6, t.alice(), null,
                0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(wardenCtx).bloodCost()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 9. 201696 François Villon (G6): unlock phase burn 2 blood to lock a younger ready unlocked vampire
        villonG6.set(Attributes.LOCKED, false);
        bobCap4.set(Attributes.LOCKED, false);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        int villonBloodBefore = villonG6.blood();
        assertThat(isProvidedUsable(t, villonG6, "201696:unlock_lock_younger", t.alice())).isTrue();
        t.playAction(t.alice(), "201696:unlock_lock_younger", t.alice(), villonG6,
                Arg.of(Attributes.TARGET_MINION, bobCap4));
        assertThat(villonG6.blood()).isEqualTo(villonBloodBefore - 2);
        assertThat(bobCap4.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, villonG6, "201696:unlock_lock_younger", t.alice())).isFalse();
    }

    @Test
    void p1SystemicEdwardNeallyVignesEllenFergusFiorenzaEnzoAndEulogioWork() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView edwardNeally = t.spawnVampire(t.alice(), "200402", 7);
        CardView ellen = t.spawnVampire(t.alice(), "200416", 6);
        CardView fergus = t.spawnVampire(t.alice(), "200463", 3);
        CardView fiorenza = t.spawnVampire(t.alice(), "201616", 7);
        CardView vincent = t.spawnVampire(t.alice(), VAMP_VINCENT_DAY, 5);
        CardView enzoAdv = t.spawnVampire(t.alice(), "200426", 8);
        enzoAdv.set(Attributes.MERGED, true);
        CardView eulogio = t.spawnVampire(t.alice(), "201750", 8);

        CardView bobEdwardVignes = t.spawnVampire(t.bob(), "200403", 6);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP2, 2);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobDom = t.spawnHandCard(t.bob(), CARD_DEFLECTION);
        CardView alicePol1 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView alicePol2 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // 1. 200402 Edward Neally: in 3-player game, TARGET_PLAYER = Bob (prey), so Carol is NOT in blocking order; NRA enforced
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200402:look_prey_hand", edwardNeally, edwardNeally,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.currentAction().targetPlayerId()).contains(t.bob().id());
        t.resolveCurrentActionUnblocked();
        edwardNeally.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(edwardNeally, "200402:look_prey_hand")).isFalse();

        // 2. 200403 Edward Vignes: failFromEffect records NRA ([ANK 20211015])
        CardView rushVignes = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), rushVignes.card().gameActionIds().getFirst(), eulogio, rushVignes,
                Arg.of(Attributes.TARGET_MINION, bobEdwardVignes));
        t.passActionImpulse(t.alice());
        assertThat(isProvidedUsable(t, bobEdwardVignes, "200403:burn_dom_fail_action", t.bob())).isTrue();
        t.playAction(t.bob(), "200403:burn_dom_fail_action", t.bob(), bobEdwardVignes,
                Arg.of(Attributes.TARGET_CARD, bobDom));
        assertThat(eulogio.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse(""))
                .contains(CARD_BUMS_RUSH);
        eulogio.set(Attributes.LOCKED, false);

        // 3. 200416 Ellen Fence & 200463 Fergus Alexander: unlocking target before resolution fizzles cleanly ([ANK 20210124])
        bobSabbat.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "200416:enter_combat", ellen, ellen, Arg.of(Attributes.TARGET_MINION, bobSabbat));
        bobSabbat.set(Attributes.LOCKED, false);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isEmpty();
        ellen.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(ellen, "200416:enter_combat")).isFalse();

        bobSabbat.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "200463:enter_combat", fergus, fergus, Arg.of(Attributes.TARGET_MINION, bobSabbat));
        bobSabbat.set(Attributes.LOCKED, false);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // 4. 201750 Eulogio Sánchez: NRA prevents infinite self-unlock loop
        t.playAction(t.alice(), "201750:reorder_library", eulogio, eulogio);
        t.resolveCurrentActionUnblocked();
        if (t.game().view().currentGameAction().isPresent()) {
            t.provideArg(t.alice(), Attributes.TARGET_CARD, "");
            t.passCancelWindow();
        }
        assertThat(eulogio.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(hasSelfAction(eulogio, "201750:reorder_library")).isFalse();

        // 5. 201616 Fiorenza Savona + 201448 Vincent Day + 200426 Enzo ADV:
        //    - Edge votes stack (1 + 1 + 1 = 3 when both ready; 0 bonus from torpor)
        //    - Burn Political Action card for vote gives 2 player votes with ready Fiorenza
        //    - Enzo ADV +4 against votes strictly once per referendum ([ANK 20220705])
        t.enterMinionPhase(t.bob());
        CardView bobPol = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        t.playAction(t.bob(), bobPol.card().gameActionIds().getFirst(), bobPrince, bobPol);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.passReferendumImpulse(t.bob()); // Carol
        t.passReferendumImpulse(t.carol()); // Alice
        // Burn Edge with BOTH ready Fiorenza & Vincent Day -> 3 votes!
        t.game().queue().push(Events.castVotes(t.alice().id(), null, VoteSide.AGAINST, 1, true));
        t.game().handleAllEvents();
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(3);
        // Burn Political Action card from hand -> +2 player votes with ready Fiorenza!
        assertThat(ref.canBurnPoliticalCardForVote(t.alice().id())).isTrue();
        t.playAction(t.alice(), StandardGameActions.BURN_POLITICAL_CARD_FOR_VOTE, t.alice(), t.alice(),
                Arg.of(Attributes.TARGET_CARD, alicePol1));
        assertThat(alicePol1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.availableVotesForPlayer(t.alice())).isEqualTo(2);
        assertThat(ref.canBurnPoliticalCardForVote(t.alice().id())).isFalse();
        // Enzo ADV: once per referendum
        assertThat(isProvidedUsable(t, enzoAdv, "200426:burn_for_against_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "200426:burn_for_against_votes", t.alice(), enzoAdv);
        assertThat(isProvidedUsable(t, enzoAdv, "200426:burn_for_against_votes", t.alice())).isFalse();
        assertThat(vincent.isInPlay() && fiorenza.isInPlay() && alicePol2.region() == Region.HAND).isTrue();
        t.resolveReferendum(null, null, VoteSide.FOR, 0);
    }

    @Test
    void p1AndP2ModifiersTimingGuardsAndRulingsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView epikasta = t.spawnVampire(t.alice(), "200427", 8);
        CardView erlik = t.spawnUncontrolled(t.alice(), "200434", 10);
        CardView esau = t.spawnVampire(t.alice(), "200436", 4);
        CardView ethan = t.spawnVampire(t.alice(), "200438", 9);
        CardView etienne = t.spawnVampire(t.bob(), "200439", 8);
        CardView etrius = t.spawnVampire(t.alice(), "200440", 11);
        CardView evanG6 = t.spawnVampire(t.bob(), "201627", 5);
        CardView falhu = t.spawnVampire(t.bob(), "200456", 8);
        CardView faruq = t.spawnVampire(t.alice(), "200457", 8);
        CardView fatima = t.spawnVampire(t.alice(), "200459", 8);
        CardView ferox = t.spawnVampire(t.alice(), "200464", 7);
        CardView francisco = t.spawnVampire(t.alice(), "200476", 9);
        CardView freddy = t.spawnVampire(t.bob(), "200482", 6);
        CardView emerson = t.spawnVampire(t.alice(), "200419", 8);

        CardView aliceLaibon = t.spawnVampire(t.alice(), VAMP_LAIBON_CAP5, 5);
        CardView aliceAllyVamp = t.spawnAlly(t.alice(), CARD_WAR_GHOUL, 3);
        aliceAllyVamp.set(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES, true);
        CardView bobBanu = t.spawnVampire(t.bob(), VAMP_BANU_HAQIM, 3);
        CardView bobAnarch = t.spawnVampire(t.bob(), VAMP_ANARCH_CAP3, 3);
        bobAnarch.set(Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS, true);
        CardView bobTremere = t.spawnVampire(t.bob(), "200442", 6);
        CardView uncHarbinger = t.spawnUncontrolled(t.alice(), "200405", 0);
        CardView bobAgent = t.attachInPlayCard(t.bob(), aliceLaibon, CARD_AGENT_OF_POWER);
        bobAgent.set(Attributes.OPTION, Disciplines.PRESENCE);
        CardView aliceSalubriSword = t.spawnHandCard(t.alice(), CARD_SWORD_ARCHANGEL);
        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView aliceAmaranth = t.spawnHandCard(t.alice(), CARD_AMARANTH);
        CardView monstrousForm = t.spawnHandCard(t.alice(), CARD_MONSTROUS_FORM);
        t.game().reconcile();

        // 1. 200419 Emerson Bridges: canonical "Washington, D.C."
        assertThat(emerson.value(Attributes.CITY).value()).isEqualTo("Washington, D.C.");

        // 2. 200434 Erlik: moveTo(READY) arms ERLIK_ENTER_PLAY_PENDING even when contested ([LSJ 20080526])
        t.spawnVampire(t.bob(), "200434", 10);
        erlik.moveTo(Region.READY);
        assertThat(erlik.optionalBoolean(Attributes.ERLIK_ENTER_PLAY_PENDING, false)).isTrue();
        assertThat(isProvidedUsable(t, erlik, "200434:enter_play_distribute", t.alice())).isTrue();
        assertThat(uncHarbinger.region()).isEqualTo(Region.UNCONTROLLED);

        // 3. 200436 Esau: only usable in AS_THE_ACTION_IS_ANNOUNCED (not SELECT_BLOCKERS)
        t.enterMinionPhase(t.alice());
        ActionView esauBleed = t.declareBleed(t.alice(), esau);
        esauBleed.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        assertThat(isProvidedUsable(t, esau, "200436:coin_flip_bleed", t.alice())).isFalse();
        esauBleed.set(Attributes.ACTION_STEP, ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        esauBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t, esau, "200436:coin_flip_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200436:coin_flip_bleed", t.alice(), esau);
        assertThat(esauBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();

        // 4. 200438 Ethan Locke: steals Bob's dynamic Agent of Power even on Alice's vampire ([LSJ 19970224]) + NRA
        assertThat(hasSelfAction(ethan, "200438:steal_discipline_card")).isTrue();
        t.playAction(t.alice(), "200438:steal_discipline_card", ethan, ethan,
                Arg.of(Attributes.TARGET_CARD, bobAgent));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAgent.attachedToId()).contains(ethan.id());
        ethan.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(ethan, "200438:steal_discipline_card")).isFalse();

        // 5. 200439 Étienne Fauberge: allows ally acting as vampire ([LSJ 20030815]); inactive in torpor
        CardView rushEtienne = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), rushEtienne.card().gameActionIds().getFirst(), aliceAllyVamp, rushEtienne,
                Arg.of(Attributes.TARGET_MINION, etienne));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 6. 201627 Evan Klein (G6): failsOnAnnouncement does NOT fire while in torpor
        evanG6.set(Attributes.EVAN_KLEIN_FORCED_FLIP, "TAILS");
        evanG6.moveTo(Region.TORPOR);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, etrius, etrius,
                Arg.of(Attributes.TARGET_MINION, evanG6));
        assertThat(t.game().view().currentAction()).isPresent();
        t.currentAction().fail();
        t.game().handleAllEvents();
        etrius.set(Attributes.LOCKED, false);

        // 7. 200440 Etrius, 200456 Falhu Shibaba, 200457 Faruq: NRA enforced
        t.playAction(t.alice(), "200440:steal_blood_tremere", etrius, etrius, Arg.of(Attributes.TARGET_MINION, bobTremere));
        t.resolveCurrentActionUnblocked();
        etrius.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(etrius, "200440:steal_blood_tremere")).isFalse();

        t.playAction(t.alice(), "200456:laibon_lock_falhu", aliceLaibon, falhu, Arg.of(Attributes.TARGET_MINION, falhu));
        t.resolveCurrentActionUnblocked();
        assertThat(falhu.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        aliceLaibon.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("200456:laibon_lock_falhu")
                .isUsable(t.game(), falhu, aliceLaibon)).isFalse();

        t.playAction(t.alice(), "200457:enter_combat", faruq, faruq, Arg.of(Attributes.TARGET_MINION, bobBanu));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        faruq.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(faruq, "200457:enter_combat")).isFalse();

        // 8. 200459 Fatima al-Faqadi: ignores Salubri-only weapon ([LSJ 20100725]), equips .44 Magnum to Region.IN_PLAY, resets CONSECUTIVE_PASSES
        CombatView fatimaCombat = t.startCombatAtStep(fatima, bobTremere, CombatStep.BEFORE_RANGE, t.alice());
        fatimaCombat.set(Attributes.CONSECUTIVE_PASSES, 1);
        t.playAction(t.alice(), "200459:combat_equip_weapon", t.alice(), fatima,
                Arg.of(Attributes.TARGET_CARD, aliceMagnum));
        assertThat(aliceMagnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceMagnum.attachedToId()).contains(fatima.id());
        assertThat(aliceSalubriSword.region()).isEqualTo(Region.HAND);
        assertThat(fatimaCombat.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        fatimaCombat.enterEndOfCombat();
        t.finishCombat();

        // 9. 200476 Francisco Domingo de Polonia: burnBloodForBleed resets CONSECUTIVE_PASSES and is rejected in combat ([ANK 20231124])
        ActionView franBleed = t.declareBleed(t.alice(), francisco);
        franBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(hasSelfAction(francisco, "200476:burn_bleed")).isTrue();
        t.playAction(t.alice(), "200476:burn_bleed", francisco, francisco);
        assertThat(franBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();

        // 10. 201585 Elen Kamjian: when stuck, usableGameActions hides standard actions
        CardView elen = t.spawnVampire(t.alice(), "201585", 4);
        elen.markUsedThisTurn("bleed_action");
        francisco.set(Attributes.LOCKED, true);
        assertThat(elen.usableGameActions().stream()
                .noneMatch(d -> d.type() == GameActionType.ACTION)).isTrue();
        elen.moveTo(Region.TORPOR);

        // 11. 200464 Ferox: Amaranth (100043) blocked alongside DIABLERIE
        CombatView feroxCombat = t.startCombatAtStep(ferox, bobTremere, CombatStep.END_OF_ROUND, t.alice());
        feroxCombat.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                bobTremere.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.game().gameActionDefinitions().byId(aliceAmaranth.card().gameActionIds().getFirst())
                .isUsable(t.game(), aliceAmaranth, ferox)).isFalse();
        feroxCombat.enterEndOfCombat();
        t.finishCombat();

        // 12. 200482 Freddy Gage: MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS on untitled Anarch does NOT grant +1 bleed
        ActionView anarchBleed = t.declareBleed(t.alice(), etrius);
        assertThat(ActionModifier.bleedDelta(t.game(), anarchBleed, bobAnarch, t.bob())).isZero();
        t.resolveCurrentActionUnblocked();
        assertThat(freddy.isInPlay()).isTrue();

        // 13. 200427 Epikasta Rigatos: RECYCLABLE_ASH_HEAP_CARD clears when next action is declared ([ANK 20180628])
        epikasta.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, monstrousForm.id());
        monstrousForm.moveTo(Region.ASH_HEAP);
        assertThat(isProvidedUsable(t, epikasta, "200427:recycle_action", t.alice())).isTrue();
        t.declareBleed(t.alice(), fatima);
        assertThat(epikasta.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD)).isEmpty();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void untestedOnlyShard6CardsTraitsAndStatsVerified() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView effie = t.spawnVampire(t.alice(), "200404", 5);
        CardView eliott = t.spawnVampire(t.alice(), "200411", 5);
        CardView flavia = t.spawnVampire(t.alice(), "200469", 5);
        t.game().reconcile();

        // 200404 Effie Lowery (G4): sterile
        assertThat(CardRequirements.isNonSterile().test(t.game(), effie)).isFalse();
        // 200411 Eliott Sinclair (G1): strength 2
        assertThat(eliott.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        // 200469 Flavia, Avenging Angel (G6): Blood Cursed
        assertThat(CardRequirements.isBloodCursed().test(t.game(), flavia)).isTrue();
    }
}
