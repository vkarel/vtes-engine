package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Anarchs Gangrel ({@code Anarchs:PG}) precon crypt vampires:
 * Beckett ({@code 200183}), Chandler Hungerford ({@code 200265}),
 * Faruq ({@code 200457}), Iliana ({@code 200626}),
 * Ingrid Rossler ({@code 200634}), Katarina ({@code 200761}),
 * Lord Ashton ({@code 200853}), Ramona ({@code 201158}),
 * and Xaviar ({@code 201477}).
 */
class AnarchsCryptBatch2Test {

    private static final String BECKETT = "200183";
    private static final String CHANDLER = "200265";
    private static final String FARUQ = "200457";
    private static final String ILIANA = "200626";
    private static final String INGRID = "200634";
    private static final String KATARINA = "200761";
    private static final String LORD_ASHTON = "200853";
    private static final String RAMONA = "201158";
    private static final String XAVIAR = "201477";
    private static final String ABD_AL_RASHID = "200004"; // Banu Haqim
    private static final String ANDREI_PUXON = "200084"; // Ravnos
    private static final String PRIORITY_CONTRACT = "101487";
    private static final String ANIMALISM_MASTER = "100070";
    private static final String FORTITUDE_MASTER = "100774";
    private static final String PROTEAN_MASTER = "101498";

    @Test
    void beckettDrawsThreeCardsAtPlusOneStealthAndPromptsDiscardDownToHandSize() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView beckett = t.spawnVampire(t.alice(), BECKETT, 7);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), "100504");
        }
        for (int i = 0; i < 3; i++) {
            t.spawnLibraryCard(t.alice(), "100244");
        }
        assertThat(t.alice().hand()).hasSize(6);

        t.playAction(t.alice(), "200183:draw_three", beckett, beckett);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        // Drew 3 cards (6 -> 9), must discard 2 cards down to hand size 7
        assertThat(t.alice().hand()).hasSize(9);
        for (int i = 0; i < 2; i++) {
            assertThat(t.game().view().currentGameAction())
                    .isPresent()
                    .get()
                    .satisfies(ga -> assertThat(ga.definition().id())
                            .isEqualTo(StandardGameActions.FRAGMENT_DISCARD));
            CardView discard = t.alice().hand().getFirst();
            t.game().input().receive(t.extFor(t.alice()), ProvideGameActionArgument.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .argumentName(Attributes.TARGET_CARD)
                    .value(discard.id().toString())
                    .build());
            t.game().handleAllEvents();
            t.passCancelWindow();
        }
        assertThat(t.alice().hand()).hasSize(7);
        assertThat(t.game().view().currentGameAction()).isEmpty();
    }

    @Test
    void chandlerHungerfordGetsInterceptOnlyAgainstOtherGangrel() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView gangrel = t.spawnVampire(t.alice(), RAMONA, 4);
        CardView nonGangrel = t.spawnVampire(t.alice(), ABD_AL_RASHID, 4);
        CardView chandler = t.spawnVampire(t.bob(), CHANDLER, 3);

        // Blocking Gangrel -> +1 intercept
        t.declareBleed(t.alice(), gangrel);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), chandler);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passAllActionImpulse().resolveHandStrikeCombat();

        // Blocking non-Gangrel -> 0 intercept
        chandler.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), nonGangrel);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), chandler);
        assertThat(t.currentAction().intercept()).isZero();
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passAllActionImpulse().resolveHandStrikeCombat();
    }

    @Test
    void faruqEntersCombatWithBanuHaqimAndGetsPlusOneStrengthInThatCombatOnly() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView faruq = t.spawnVampire(t.alice(), FARUQ, 8);
        CardView nonBanu = t.spawnVampire(t.bob(), RAMONA, 4);
        t.game().reconcile();

        // Not usable when no other Methuselah controls a Banu Haqim
        assertThat(faruq.usableGameActions())
                .noneMatch(d -> "200457:enter_combat".equals(d.id()));

        CardView banu = t.spawnVampire(t.bob(), ABD_AL_RASHID, 5);
        assertThat(faruq.usableGameActions())
                .anyMatch(d -> "200457:enter_combat".equals(d.id()));

        t.playAction(t.alice(), "200457:enter_combat", faruq, faruq,
                Arg.of(Attributes.TARGET_MINION, banu.id()));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        CombatView combat = t.currentCombat();
        assertThat(combat.defendingMinionId()).isEqualTo(banu.id());
        // Gets +1 strength (base 1 + 1 = 2) in that combat
        assertThat(combat.effectiveStrength(faruq.id())).isEqualTo(2);
        t.resolveHandStrikeCombat();

        // Normal combat with non-Banu Haqim does NOT grant +1 strength
        CombatView normalCombat = t.startCombatAtStep(faruq, nonBanu, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(normalCombat.effectiveStrength(faruq.id())).isEqualTo(1);
        t.resolveHandStrikeCombat();
    }

    @Test
    void ilianaCannotHaveContractsPlacedOnHer() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.enterMasterPhase(t.alice(), 1);
        CardView hunter = t.spawnVampire(t.alice(), ABD_AL_RASHID, 5);
        CardView iliana = t.spawnVampire(t.bob(), ILIANA, 7);
        CardView contract = t.spawnHandCard(t.alice(), PRIORITY_CONTRACT);

        // When prey's only ready minion is Iliana, Priority Contract is NOT usable
        assertThat(t.usableActions(contract, t.alice())).isEmpty();

        // Adding another minion makes Priority Contract usable, and Iliana is excluded from candidates
        CardView validTarget = t.spawnVampire(t.bob(), RAMONA, 4);
        assertThat(t.usableActions(contract, t.alice())).hasSize(1);
        assertThat(iliana.integerValue(Attributes.CONTRACTS_FORBIDDEN, 0).value()).isGreaterThan(0);
        assertThat(hunter.region()).isEqualTo(Region.READY);
        assertThat(validTarget.region()).isEqualTo(Region.READY);
    }

    @Test
    void ingridRosslerGrantsPlusTwoTransfersWhenReadyAtInfluencePhaseBegin() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ingrid = t.spawnVampire(t.alice(), INGRID, 9);

        // Default initial influence transfer is 1; with ready Ingrid it becomes 1 + 2 = 3
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        assertThat(t.alice().transfers()).isEqualTo(3);

        // In torpor (not ready), Ingrid does NOT grant +2 transfers (next turn base is 2)
        ingrid.moveTo(Region.TORPOR);
        t.enterPhase(t.alice(), Phase.MINION);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        assertThat(t.alice().transfers()).isEqualTo(2);
    }

    @Test
    void katarinaGetsPlusOneBleedOnlyWhenTargetControlsReadyRavnos() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView katarina = t.spawnVampire(t.alice(), KATARINA, 9);

        // Bob has no Ravnos -> base bleed 1
        t.declareBleed(t.alice(), katarina);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        // Bob controls a ready Ravnos -> +1 bleed (total 2)
        katarina.set(Attributes.LOCKED, false);
        CardView ravnos = t.spawnVampire(t.bob(), ANDREI_PUXON, 5);
        t.declareBleed(t.alice(), katarina);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        // Ravnos in torpor -> no bonus bleed (base 1)
        katarina.set(Attributes.LOCKED, false);
        ravnos.moveTo(Region.TORPOR);
        t.declareBleed(t.alice(), katarina);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void lordAshtonLetsOtherGangrelSearchLibraryForAniForProDisciplineMaster() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ashton = t.spawnVampire(t.alice(), LORD_ASHTON, 5);
        CardView chandler = t.spawnVampire(t.alice(), CHANDLER, 3); // Gangrel (PRO only, no ani/for)
        CardView nonGangrel = t.spawnVampire(t.alice(), ABD_AL_RASHID, 5);
        // Fill Alice's hand to 7 so DrawToHandSizeEvent does not draw library cards
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), "100504");
        }
        CardView aniMaster = t.spawnLibraryCard(t.alice(), ANIMALISM_MASTER);
        t.spawnLibraryCard(t.alice(), FORTITUDE_MASTER);
        t.spawnLibraryCard(t.alice(), PROTEAN_MASTER);
        t.game().reconcile();

        // Lord Ashton himself and non-Gangrel cannot use the provided action; other Gangrel can
        assertThat(ashton.usableGameActions())
                .noneMatch(d -> "200853:discipline_search".equals(d.id()));
        assertThat(nonGangrel.usableGameActions())
                .noneMatch(d -> "200853:discipline_search".equals(d.id()));
        assertThat(chandler.usableGameActions())
                .anyMatch(d -> "200853:discipline_search".equals(d.id()));

        t.playAction(t.alice(), "200853:discipline_search", chandler, ashton,
                Arg.of(Attributes.TARGET_CARD, aniMaster.id()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        assertThat(aniMaster.region()).isEqualTo(Region.IN_PLAY);
        assertThat(chandler.attachedViews()).anyMatch(v -> aniMaster.id().equals(v.id()));
        assertThat(CardRequirements.hasDiscipline("ani").test(t.game(), chandler)).isTrue();
    }

    @Test
    void ramonaMovesOneBloodFromControlledReadyGangrelDuringUnlockPhase() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ramona = t.spawnVampire(t.alice(), RAMONA, 2);
        CardView donor = t.spawnVampire(t.alice(), CHANDLER, 3);
        t.game().reconcile();

        // Not usable in Minion phase
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "201158:move_blood".equals(d.id()));

        // Usable once during Alice's Unlock phase
        t.enterUnlockPhase(t.alice());
        assertThat(t.alice().usableGameActions())
                .anyMatch(d -> "201158:move_blood".equals(d.id()));

        t.playAction(t.alice(), "201158:move_blood", t.alice(), ramona,
                Arg.of(Attributes.TARGET_MINION, donor.id()));

        assertThat(donor.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(2);
        assertThat(ramona.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
        // Once per unlock phase
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "201158:move_blood".equals(d.id()));
    }

    @Test
    void xaviarPreventsOneDamageEachCombatAndBurnsTwoBloodBeforeRangeForPlusTwoStrength() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView xaviar = t.spawnVampire(t.alice(), XAVIAR, 10);
        CardView bob = t.spawnVampire(t.bob(), FARUQ, 8);
        bob.set(Attributes.STRENGTH, 2);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(xaviar, bob, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(xaviar.usableGameActions())
                .anyMatch(d -> "201477:strength".equals(d.id()));

        // Burn 2 blood before range -> +2 strength for remainder of combat (1 + 2 = 3), once per combat
        t.playAction(t.alice(), "201477:strength", xaviar, xaviar);
        assertThat(xaviar.region()).isEqualTo(Region.READY);
        assertThat(xaviar.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(8);
        assertThat(combat.effectiveStrength(xaviar.id())).isEqualTo(3);
        assertThat(xaviar.usableGameActions())
                .noneMatch(d -> "201477:strength".equals(d.id()));

        // Choose hand strikes: Xaviar deals 3, Bob deals 2 -> Xaviar prevents 1 damage using innate 201477:prevent
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);

        int pktId = t.damagePacketFor(xaviar).packetId();
        t.preventDamage(t.alice(), pktId, t.findCombatEffect("201477:prevent").id(), "prevent", 1);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(xaviar.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(7); // 8 - (2 - 1)
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5); // 8 - 3
        t.finishCombat();
    }
}
