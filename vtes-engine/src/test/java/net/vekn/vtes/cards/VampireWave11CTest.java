package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsD;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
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
 * Integration tests for Wave 11C Group 2 crypt vampires (20 special-text Group 2 vampires:
 * {@code 200306}, {@code 200318}, {@code 200320}, {@code 200328}, {@code 200331}, {@code 200357},
 * {@code 200358}, {@code 200364}, {@code 200386}, {@code 200395}, {@code 200405}, {@code 200412},
 * {@code 200426}, {@code 200433}, {@code 200438}, {@code 200440}, {@code 200450}, {@code 200464},
 * {@code 200467}, {@code 200478}).
 */
class VampireWave11CTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment)
    private static final String CARD_OWL = "101340";                // Owl Companion (Retainer)
    private static final String CARD_ARCANE_LIB = "100081";         // Arcane Library (Master Location, 2 pool)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_AUSPEX_MASTER = "100114";      // Auspex (Master: Discipline)
    private static final String CARD_DOMINATE_MASTER = "100572";    // Dominate (Master: Discipline)
    private static final String CARD_BODY_ARSENAL = "100228";       // Body Arsenal (Combat, [vic], 2 blood)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String VAMP_CAM_SMALL = "200080";          // Andre LeRoux (Camarilla Toreador, cap 3)
    private static final String VAMP_CAM_TREMERE = "200031";        // Aisling Sturbridge (Camarilla Tremere, cap 5)
    private static final String VAMP_SABBAT_GANGREL = "200323";     // Darrell Boyce (Sabbat Gangrel antitribu, cap 6)
    private static final String VAMP_NOSFERATU = "200235";          // Calebros (Camarilla Nosferatu, cap 5)
    private static final String VAMP_SABBAT_HIGH = "200246";        // Carmen (Sabbat, cap 5)

    @Test
    void cynthiaDannyDariusDedefraDelilahDominiqueAndDominiqueAdvWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cynthia = t.spawnVampire(t.alice(), "200306", 6);
        CardView danny = t.spawnVampire(t.alice(), "200318", 7);
        CardView darius = t.spawnVampire(t.alice(), "200320", 9);
        CardView dedefra = t.spawnVampire(t.alice(), "200328", 5);
        CardView delilah = t.spawnVampire(t.alice(), "200331", 4);
        CardView dominique = t.spawnVampire(t.alice(), "200357", 7);
        CardView dominiqueAdv = t.spawnVampire(t.alice(), "200358", 7);

        CardView bobCam = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_GANGREL, 6);
        CardView bobMagnum = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        CardView bobOwl = t.spawnHandCard(t.bob(), CARD_OWL);
        CardView bobDoll = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_ARCANE_LIB);
        CardView aliceLoc = t.spawnInPlayCard(t.alice(), CARD_ARCANE_LIB);
        t.game().reconcile();

        // Cynthia (200306): Sabbat; +1 strength vs Camarilla, +0 vs Sabbat
        assertThat(cynthia.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        CombatView cynCam = t.startStandaloneCombat(cynthia, bobCam);
        assertThat(cynCam.effectiveStrength(cynthia.id())).isEqualTo(2);
        cynCam.enterEndOfCombat();
        t.finishCombat();
        CombatView cynSab = t.startStandaloneCombat(cynthia, bobSabbat);
        assertThat(cynSab.effectiveStrength(cynthia.id())).isEqualTo(1);
        cynSab.enterEndOfCombat();
        t.finishCombat();

        // Dedefra (200328): Independent; +1 strength vs Camarilla, +0 vs Sabbat
        assertThat(dedefra.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        CombatView dedCam = t.startStandaloneCombat(dedefra, bobCam);
        assertThat(dedCam.effectiveStrength(dedefra.id())).isEqualTo(2);
        dedCam.enterEndOfCombat();
        t.finishCombat();
        CombatView dedSab = t.startStandaloneCombat(dedefra, bobSabbat);
        assertThat(dedSab.effectiveStrength(dedefra.id())).isEqualTo(1);
        dedSab.enterEndOfCombat();
        t.finishCombat();

        // Danny Larkshill (200318): +1 strength vs younger vampire (cap 3 < 7), +0 vs older (cap 9 > 7)
        CombatView danYoung = t.startStandaloneCombat(danny, bobCam);
        assertThat(danYoung.effectiveStrength(danny.id())).isEqualTo(2);
        danYoung.enterEndOfCombat();
        t.finishCombat();
        CombatView danOlder = t.startStandaloneCombat(danny, darius);
        assertThat(danOlder.effectiveStrength(danny.id())).isEqualTo(1);
        danOlder.enterEndOfCombat();
        t.finishCombat();

        // Delilah Monroe (200331, cap 4): -1 intercept vs older vampire (cap 6), 0 vs younger (cap 3)
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.BLEED, bobSabbat, bobSabbat);
        ActionView olderBleed = t.currentAction();
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), olderBleed, bobSabbat, delilah)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();
        bobSabbat.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), StandardGameActions.BLEED, bobCam, bobCam);
        ActionView youngerBleed = t.currentAction();
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), youngerBleed, bobCam, delilah)).isZero();
        t.resolveCurrentActionUnblocked();

        // Darius Styx (200320): D action look at 1 random card from Bob's hand -> steals equipment/retainer, ignores master
        t.enterMinionPhase(t.alice());
        darius.set(CryptCardsD.DARIUS_FORCED_CARD, bobMagnum.id());
        t.playAction(t.alice(), "200320:look_hand_steal", darius, darius,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobMagnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobMagnum.attachedToId()).contains(darius.id());
        assertThat(bobMagnum.controllerId()).isEqualTo(t.alice().id());

        darius.set(Attributes.LOCKED, false);
        darius.clearUsedThisTurn();
        darius.set(CryptCardsD.DARIUS_FORCED_CARD, bobOwl.id());
        t.playAction(t.alice(), "200320:look_hand_steal", darius, darius,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobOwl.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobOwl.attachedToId()).contains(darius.id());
        assertThat(bobOwl.optionalInteger(Attributes.LIFE, 0)).isGreaterThan(0);

        darius.set(Attributes.LOCKED, false);
        darius.clearUsedThisTurn();
        darius.set(CryptCardsD.DARIUS_FORCED_CARD, bobDoll.id());
        t.playAction(t.alice(), "200320:look_hand_steal", darius, darius,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobDoll.region()).isEqualTo(Region.HAND);

        // Dominique (200357): D action places vandal counters on location; Arcane Library (cost 2) burns on 2nd counter
        t.playAction(t.alice(), "200357:vandal_location", dominique, dominique,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.optionalInteger(CryptCardsD.VANDAL_COUNTERS, 0)).isEqualTo(1);
        assertThat(bobLoc.region()).isEqualTo(Region.IN_PLAY);

        dominique.set(Attributes.LOCKED, false);
        dominique.clearUsedThisTurn();
        t.playAction(t.alice(), "200357:vandal_location", dominique, dominique,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Dominique (ADV) (200358): unlock phase burn controlled location for X pool = cost (2); MERGED Anarch Baron of Paris
        assertThat(dominiqueAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(dominiqueAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        dominiqueAdv.set(Attributes.MERGED, true);
        assertThat(dominiqueAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(dominiqueAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(dominiqueAdv.value(Attributes.CITY).value()).isEqualTo("Paris");

        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE);
        int poolBeforeDomAdv = t.alice().pool();
        t.playAction(t.alice(), "200358:burn_location_for_pool", t.alice(), dominiqueAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceLoc));
        assertThat(aliceLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeDomAdv + 2);
    }

    @Test
    void donalDragosDylanAdvEgothhaElisabettaEnzoAdvAndErinyiWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView donal = t.spawnVampire(t.alice(), "200364", 8);
        CardView dragos = t.spawnVampire(t.alice(), "200386", 7);
        CardView dylanAdv = t.spawnVampire(t.alice(), "200395", 6);
        CardView egothha = t.spawnVampire(t.alice(), "200405", 4);
        CardView elisabetta = t.spawnVampire(t.alice(), "200412", 6);
        CardView enzoAdv = t.spawnVampire(t.alice(), "200426", 8);
        CardView erinyi = t.spawnVampire(t.alice(), "200433", 3);

        CardView bodyArsenal = t.spawnHandCard(t.alice(), CARD_BODY_ARSENAL);
        CardView bobMinistry = t.spawnVampire(t.bob(), "200318", 5); // Danny Larkshill (Ministry)
        CardView bobGangrelAnti = t.spawnVampire(t.bob(), VAMP_SABBAT_GANGREL, 6);
        CardView bobAncilla = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // Dónal O'Connor (200364): any vampire blocking Dónal burns 1 blood before combat
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.BLEED, donal, donal);
        int blockerBloodBefore = bobMinistry.blood();
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobMinistry);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(bobMinistry.blood()).isEqualTo(blockerBloodBefore - 1);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        bobMinistry.set(Attributes.LOCKED, false);

        // Dragos (200386): does not burn blood to pay cost of combat cards (Body Arsenal costs 2 -> 0)
        CardCostCalculator.EffectiveCost dragosCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), bodyArsenal.card(), bodyArsenal, GameActionType.COMBAT,
                dragos, t.alice(), null, 2, 0, 0, 0));
        assertThat(dragosCost.bloodCost()).isZero();
        CardCostCalculator.EffectiveCost otherCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), bodyArsenal.card(), bodyArsenal, GameActionType.COMBAT,
                donal, t.alice(), null, 2, 0, 0, 0));
        assertThat(otherCost.bloodCost()).isEqualTo(2);

        // Dylan (ADV) (200395): +1 stealth when bleeding, +0 when hunting
        t.playAction(t.alice(), StandardGameActions.BLEED, dylanAdv, dylanAdv);
        assertThat(ActionModifier.stealthDelta(t.game(), t.currentAction(), dylanAdv)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        dylanAdv.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, dylanAdv, dylanAdv);
        assertThat(ActionModifier.stealthDelta(t.game(), t.currentAction(), dylanAdv)).isZero();
        t.resolveCurrentActionUnblocked();

        // Elisabetta Romano (200412): +1 bleed when bleeding Methuselah controlling a ready Ministry
        t.playAction(t.alice(), StandardGameActions.BLEED, elisabetta, elisabetta);
        assertThat(ActionModifier.bleedDelta(t.game(), t.currentAction(), elisabetta, t.bob())).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Egothha (200405): unlock phase prey burns top library card; if Master, Egothha gains 1 blood
        for (CardView c : t.bob().library()) {
            c.moveTo(Region.ASH_HEAP);
        }
        CardView topNonMaster = t.spawnLibraryCard(t.bob(), CARD_MAGNUM);
        topNonMaster.set(Attributes.INDEX, 0);
        CardView secondMaster = t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        secondMaster.set(Attributes.INDEX, 1);
        t.bob().reconcile();
        int egBloodBefore = egothha.blood();
        t.advanceToNextUnlock(t.alice());
        assertThat(topNonMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(egothha.blood()).isEqualTo(egBloodBefore);
        t.advanceToNextUnlock(t.alice());
        assertThat(secondMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(egothha.blood()).isEqualTo(egBloodBefore + 1);

        // Erinyi (200433): Flight + -1 strength in combat with a Gangrel antitribu
        assertThat(erinyi.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        CombatView erinyiVsGa = t.startStandaloneCombat(erinyi, bobGangrelAnti);
        assertThat(erinyiVsGa.effectiveStrength(erinyi.id())).isZero();
        erinyiVsGa.enterEndOfCombat();
        t.finishCombat();
        CombatView erinyiVsMin = t.startStandaloneCombat(erinyi, bobMinistry);
        assertThat(erinyiVsMin.effectiveStrength(erinyi.id())).isEqualTo(1);
        erinyiVsMin.enterEndOfCombat();
        t.finishCombat();

        // Enzo Giovanni (ADV) (200426): polling step burn 1 blood for +4 votes against; MERGED failed ref burns 1 prey pool
        enzoAdv.set(Attributes.MERGED, true);
        t.enterMinionPhase(t.bob());
        t.playFirstUsableAction(t.bob(), bobMinistry, bobAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        t.passReferendumImpulse(t.bob());
        int enzoBloodBefore = enzoAdv.blood();
        int bobPoolBeforeRefFail = t.bob().pool();
        assertThat(isProvidedUsable(t, enzoAdv, "200426:burn_for_against_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "200426:burn_for_against_votes", t.alice(), enzoAdv);
        assertThat(enzoAdv.blood()).isEqualTo(enzoBloodBefore - 1);
        assertThat(ref.effectiveVotesAgainst()).isGreaterThanOrEqualTo(4);
        // Resolve polling with passes -> referendum fails (1 FOR vs 4 AGAINST) -> MERGED burns 1 prey (Bob) pool
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            PlayerView imp = t.game().view().player(cur.impulsePlayerId().orElseThrow());
            t.passReferendumImpulse(imp);
        }
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeRefFail - 1);
    }

    @Test
    void ethanEtriusEzmereldaFeroxFidusAndFrancoisWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ethan = t.spawnVampire(t.alice(), "200438", 9);
        CardView etrius = t.spawnVampire(t.alice(), "200440", 5);
        CardView ezmerelda = t.spawnVampire(t.alice(), "200450", 11);
        CardView ferox = t.spawnVampire(t.alice(), "200464", 7);
        CardView fidus = t.spawnVampire(t.alice(), "200467", 4);
        CardView francois = t.spawnVampire(t.alice(), "200478", 5);

        CardView bobTremere = t.spawnVampire(t.bob(), VAMP_CAM_TREMERE, 5);
        CardView bobNosferatu = t.spawnVampire(t.bob(), VAMP_NOSFERATU, 5);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobTorpor = t.spawnVampire(t.bob(), VAMP_SABBAT_HIGH, 0);
        bobTorpor.moveTo(Region.TORPOR);

        CardView bobAuspexDisc = t.spawnInPlayCard(t.bob(), CARD_AUSPEX_MASTER);
        bobTremere.attachView(bobAuspexDisc);
        CardView bobDomDisc = t.spawnInPlayCard(t.bob(), CARD_DOMINATE_MASTER);
        bobTremere.attachView(bobDomDisc);
        t.game().reconcile();

        // Ethan Locke (200438, aus DOM): can steal Auspex (inferior -> superior), cannot steal Dominate (already DOM)
        t.enterMinionPhase(t.alice());
        assertThat(ethan.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        t.playAction(t.alice(), "200438:steal_discipline_card", ethan, ethan,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobAuspexDisc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAuspexDisc.attachedToId()).contains(ethan.id());
        assertThat(bobAuspexDisc.controllerId()).isEqualTo(t.alice().id());
        assertThat(ethan.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        ethan.set(Attributes.LOCKED, false);
        assertThat(isSelfActionUsable(t, ethan, "200438:steal_discipline_card")).isFalse();

        // Etrius (200440): +1 stealth D action steals up to 3 blood from a Tremere vampire
        int etriusBefore = etrius.blood();
        int tremBefore = bobTremere.blood();
        t.playAction(t.alice(), "200440:steal_blood_tremere", etrius, etrius,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTremere));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobTremere.blood()).isEqualTo(tremBefore - 3);
        assertThat(etrius.blood()).isEqualTo(etriusBefore + 3);

        // François Villon (200478, cap 10): +1 stealth D action steals up to 2 blood from a younger vampire
        int franBefore = francois.blood();
        int smallBefore = bobSmall.blood();
        t.playAction(t.alice(), "200478:steal_blood_younger", francois, francois,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobSmall.blood()).isEqualTo(smallBefore - 2);
        assertThat(francois.blood()).isEqualTo(franBefore + 2);

        // Fidus (200467): Flight + +1 stealth on undirected actions, +0 on directed bleed
        assertThat(fidus.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        t.playAction(t.alice(), StandardGameActions.HUNT, fidus, fidus);
        assertThat(ActionModifier.stealthDelta(t.game(), t.currentAction(), fidus)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        fidus.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.BLEED, fidus, fidus);
        assertThat(ActionModifier.stealthDelta(t.game(), t.currentAction(), fidus)).isZero();
        t.resolveCurrentActionUnblocked();

        // Ferox (200464, cap 7): Flight, younger vampires burn 1 blood to block, D enter combat with Nosferatu, cannot diablerize
        assertThat(ferox.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        t.playAction(t.alice(), "200464:enter_combat", ferox, ferox,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobNosferatu));
        ActionView feroxRush = t.currentAction();
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), feroxRush, ferox, bobSmall)).isEqualTo(1);
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), feroxRush, ferox, ethan)).isZero();
        t.resolveCurrentActionUnblocked();
        CombatView feroxCombat = t.currentCombat();
        assertThat(feroxCombat.isCombatant(ferox.id())).isTrue();
        assertThat(feroxCombat.isCombatant(bobNosferatu.id())).isTrue();
        feroxCombat.enterEndOfCombat();
        t.finishCombat();

        // Ezmerelda (200450): unlock phase remove from game to gain 11 pool
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE);
        int poolBeforeEz = t.alice().pool();
        assertThat(isProvidedUsable(t, ezmerelda, "200450:rfg_for_pool", t.alice())).isTrue();
        t.playAction(t.alice(), "200450:rfg_for_pool", t.alice(), ezmerelda);
        assertThat(ezmerelda.region()).isEqualTo(Region.REMOVED);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeEz + 11);

        // Ferox cannot commit diablerie (isolated negative check at end)
        ferox.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice());
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.DIABLERIE, ferox, ferox,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorpor)))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("diablerie");
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }

    private static boolean isSelfActionUsable(CardTestHarness t, CardView minion, String actionId) {
        return minion.usableGameActions().stream()
                .anyMatch(ga -> actionId.equals(ga.id()));
    }
}
