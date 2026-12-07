package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 9C Group 5 crypt vampires (20 special-text Group 5 vampires:
 * {@code 200753}, {@code 200768}, {@code 200775}, {@code 201517}, {@code 200865}, {@code 200879},
 * {@code 200885}, {@code 200894}, {@code 201007}, {@code 201049}, {@code 201070}, {@code 201122},
 * {@code 201168}, {@code 201191}, {@code 201214}, {@code 201223}, {@code 201247}, {@code 201271},
 * {@code 201279}, {@code 201283}).
 */
class VampireWave9CTest {

    private static final String CARD_LOCATION = "100037";      // Alamut (Location)
    private static final String CARD_GEHENNA = "100011";       // Absimiliard's Army (Gehenna)
    private static final String CARD_POLITICAL = "101053";     // Kine Resources Contested
    private static final String CARD_ANI_COMBAT = "100029";    // Aid from Bats ([ani])
    private static final String CARD_QUI_COMBAT = "101944";    // Taste of Death ([qui])
    private static final String CARD_REACTION = "102218";      // Bait and Switch (Reaction)
    private static final String VAMP_TITLED_CAM = "200753";    // Karen Suadela (Prince)
    private static final String VAMP_TRE_ANTI = "200246";      // Carmen (Tremere antitribu, Black Hand, Sabbat)
    private static final String VAMP_TREMERE = "200489";       // Gabrielle di Righetti (Tremere)
    private static final String VAMP_VENTRUE = "200226";       // Bulscu (Ventrue, cap 8)
    private static final String VAMP_LASOMBRA = "201517";      // Lord Leopold Valdemar (Lasombra, Sabbat)
    private static final String VAMP_SALUBRI_1 = "200206";     // Blanche Hill (Salubri)
    private static final String VAMP_SALUBRI_2 = "200963";     // Matthias (Salubri)
    private static final String VAMP_SALUBRI_3 = "200995";     // Miriam Benyona (Salubri)

    @Test
    void karenKellerKestrelleLeopoldAndLubomiraWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView karen = t.spawnVampire(t.alice(), "200753", 5);
        CardView kestrelle = t.spawnVampire(t.alice(), "200775", 6);
        CardView leopold = t.spawnVampire(t.alice(), "201517", 4);
        CardView lubomira = t.spawnVampire(t.alice(), "200865", 3);
        CardView keller = t.spawnVampire(t.bob(), "200768", 4);
        CardView bobTitled = t.spawnVampire(t.bob(), VAMP_TITLED_CAM, 7);
        t.game().reconcile();

        // Karen Suadela: +1 stealth on undirected actions (hunt base 1 + 1 = 2)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, karen, null);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Kestrelle Hayes: +1 stealth vs Bob who has no ready Sabbat vampire; burns 1 blood from Keller Thiel!
        int kesBloodBefore = kestrelle.blood();
        ActionView kesBleed = t.declareBleed(t.alice(), kestrelle);
        assertThat(kesBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(kestrelle.blood()).isEqualTo(kesBloodBefore - 1);

        // Lubomira Hradok: bleeding Bob (who controls ready titled Karen) sets SKIP_NEXT_UNLOCK
        t.declareBleed(t.alice(), lubomira);
        t.resolveCurrentActionUnblocked();
        assertThat(lubomira.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
        assertThat(keller.isInPlay()).isTrue();

        // Lord Leopold Valdemar: ranged strike steals 2 blood at LONG range
        CombatView leoCombat = t.startCombatAtStep(leopold, bobTitled, CombatStep.CHOOSE_STRIKES, t.alice());
        leoCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        int leoBloodBefore = leopold.blood();
        int bobBloodBefore = bobTitled.blood();
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, leopold, "201517:steal_2");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(leopold.blood()).isEqualTo(leoBloodBefore + 2);
        assertThat(bobTitled.blood()).isEqualTo(bobBloodBefore - 2);
    }

    @Test
    void ludmijlaLunaMacAlisterMontecalmeAndNergalWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ludmijla = t.spawnVampire(t.alice(), "200879", 7);
        CardView luna = t.spawnVampire(t.alice(), "200885", 10);
        luna.set(Attributes.LOCKED, true);
        CardView montecalme = t.spawnVampire(t.alice(), "201007", 10);
        CardView nergal = t.spawnVampire(t.alice(), "201049", 10);
        CardView macAlister = t.spawnVampire(t.bob(), "200894", 6);
        CardView otherTremere = t.spawnVampire(t.bob(), VAMP_TREMERE, 10);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_LOCATION);
        CardView ashPol1 = t.spawnHandCard(t.alice(), CARD_POLITICAL);
        CardView ashPol2 = t.spawnHandCard(t.bob(), CARD_POLITICAL);
        t.alice().discardCard(ashPol1);
        t.bob().discardCard(ashPol2);
        t.game().reconcile();

        // Ludmijla Rakoczy: [ani] cards cost -1 blood
        Card aniCard = t.game().cards().byId(CARD_ANI_COMBAT);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), aniCard, null, GameActionType.COMBAT, ludmijla, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(0);

        // Montecalme: +1 stealth political action to burn a location; Luna removes 2 pol cards for +2 votes
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201007:burn_location_ref", montecalme, montecalme);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobLoc.id().toString());
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        // Now in POLLING: Luna (even while locked) removes both political cards from ash heaps for +2 votes!
        t.playAction(t.alice(), "200885:remove_pol_votes", t.alice(), luna,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ashPol1.id() + "," + ashPol2.id()));
        assertThat(ashPol1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(ashPol2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(t.game().view().currentReferendum().orElseThrow().totalVotesForMinion(luna)).isEqualTo(3);
        t.resolveReferendumFor(t.alice(), montecalme);
        assertThat(bobLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Nergal (ADV): while acting, reaction cards cost +1 blood; burn 1 blood for +1 stealth
        int nergalBloodBefore = nergal.blood();
        ActionView nergalBleed = t.declareBleed(t.alice(), nergal);
        Card reactCard = t.game().cards().byId(CARD_REACTION);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), reactCard, null, GameActionType.REACTION, otherTremere, t.bob(), null, 0, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), otherTremere);
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "201049:burn_stealth", nergal, nergal);
        assertThat(nergal.blood()).isEqualTo(nergalBloodBefore - 1);
        assertThat(nergalBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // MacAlister Marshall: other Tremere get +1 intercept during actions directed at MacAlister
        CardView gabrielle = t.spawnVampire(t.alice(), VAMP_TREMERE, 10);
        t.playAction(t.alice(), "200489:steal_blood_life", gabrielle, gabrielle,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, macAlister));
        ActionView actOnMac = t.game().view().currentAction().orElseThrow();
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), actOnMac, gabrielle, otherTremere)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void obaluayePhilippeRathmereRighteousAndRuxandraWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView obaluaye = t.spawnVampire(t.alice(), "201070", 3);
        CardView philippe = t.spawnVampire(t.alice(), "201122", 7);
        CardView rathmere = t.spawnVampire(t.alice(), "201168", 5);
        CardView righteous = t.spawnVampire(t.alice(), "201191", 8);
        CardView ruxandra = t.spawnTorporVampire(t.alice(), "201214", 5);
        ruxandra.set(Attributes.LOCKED, false);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 8);
        CardView bobInfernal = t.spawnVampire(t.bob(), "201049", 10); // Nergal (Infernal)
        CardView bobVentrue = t.spawnVampire(t.bob(), VAMP_VENTRUE, 8);
        CardView hand1 = t.spawnHandCard(t.alice(), CARD_LOCATION);
        CardView hand2 = t.spawnHandCard(t.alice(), CARD_POLITICAL);
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.alice(), CARD_LOCATION);
        }
        t.spawnLibraryCard(t.alice(), CARD_LOCATION);
        t.spawnLibraryCard(t.alice(), CARD_POLITICAL);
        t.game().reconcile();

        // Philippe de Marseilles: unlock phase with Gehenna in play -> remove from game for +6 pool
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA);
        int alicePoolBefore = t.alice().pool();
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201122:gehenna_remove_pool", t.alice(), philippe);
        assertThat(philippe.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 6);

        // Obaluaye: +1 stealth when hunting (base 1 + 1 = 2); burns if controller controls 4+ Salubri
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, obaluaye, null);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        t.spawnVampire(t.alice(), VAMP_SALUBRI_1, 5);
        t.spawnVampire(t.alice(), VAMP_SALUBRI_2, 5);
        t.spawnVampire(t.alice(), VAMP_SALUBRI_3, 5);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(obaluaye.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Rathmere: +1 strength (1 -> 2) in combat with a Sabbat vampire
        t.startStandaloneCombat(rathmere, bobSabbat);
        assertThat(rathmere.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        t.resolveHandStrikeCombat();

        // Righteous Endeavor: +1 strength vs infernal minion & +1 intercept vs infernal minion
        t.startStandaloneCombat(righteous, bobInfernal);
        assertThat(righteous.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        t.resolveHandStrikeCombat();
        t.enterMinionPhase(t.bob());
        ActionView infBleed = t.declareBleed(t.bob(), bobInfernal);
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), infBleed, bobInfernal, righteous)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Ruxandra: Ventrue -1 intercept against Ruxandra; lock (even in torpor) to multi-discard & replace
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), infBleed, ruxandra, bobVentrue)).isEqualTo(-1);
        t.enterDiscardPhase(t.alice());
        int handSizeBefore = t.alice().hand().size();
        t.playAction(t.alice(), "201214:multi_discard", t.alice(), ruxandra,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, hand1.id() + "," + hand2.id()));
        assertThat(ruxandra.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hand1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(hand2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hand().size()).isEqualTo(handSizeBefore);
    }

    @Test
    void sajidSaulShaggydogSheelaAndShevaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sajid = t.spawnVampire(t.alice(), "201223", 4);
        CardView saul = t.spawnVampire(t.alice(), "201247", 8);
        CardView shaggydog = t.spawnVampire(t.alice(), "201271", 7);
        CardView sheela = t.spawnTorporVampire(t.alice(), "201279", 2);
        sheela.set(Attributes.LOCKED, false);
        CardView treAnti = t.spawnVampire(t.alice(), VAMP_TRE_ANTI, 5);
        CardView sheva = t.spawnVampire(t.alice(), "201283", 4);
        CardView bobLasombra = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 8);
        t.game().reconcile();

        // Sajid al Misbah: [qui] cards cost -1 blood; cannot block older vampire (cap 8 > 4)
        Card quiCard = t.game().cards().byId(CARD_QUI_COMBAT);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), quiCard, null, GameActionType.COMBAT, sajid, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(0);
        assertThat(VampireSpecialRules.isBlockingForbidden(t.game(), null, bobLasombra, sajid)).isTrue();

        // Sheela Na Gig (has Flight, works in torpor): locks to give acting Tremere antitribu +1 bleed
        assertThat(CardRequirements.vampireWith("fli").test(t.game(), sheela)).isTrue();
        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), treAnti);
        t.playAction(t.alice(), "201279:lock_bleed", t.alice(), sheela);
        assertThat(sheela.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // Saul Meira: during discard phase, burn 1 blood to unlock another ready Black Hand vampire (Carmen)
        t.enterDiscardPhase(t.alice());
        int saulBloodBefore = saul.blood();
        t.playAction(t.alice(), "201247:discard_unlock_bh", t.alice(), saul,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, treAnti));
        assertThat(saul.blood()).isEqualTo(saulBloodBefore - 1);
        assertThat(treAnti.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Shaggydog: optional press on round 1
        CombatView shagCombat = t.startCombatAtStep(shaggydog, bobLasombra, CombatStep.PRESS, t.alice());
        t.pressFromEffect(t.alice(), "201271:combat", "201271:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(shagCombat.round()).isEqualTo(2);
        t.resolveHandStrikeCombat();

        // Sheva Carr: +1 strength (1 -> 2) in combat with a Lasombra
        t.startStandaloneCombat(sheva, bobLasombra);
        assertThat(sheva.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        t.resolveHandStrikeCombat();
    }
}
