package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsShToSz;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 10I Group 3 crypt vampires (final 15 special-text Group 3 vampires:
 * {@code 200204}, {@code 200590}, {@code 200733}, {@code 200758}, {@code 200779}, {@code 200942},
 * {@code 200982}, {@code 200985}, {@code 201001}, {@code 201040}, {@code 201148}, {@code 201299},
 * {@code 201326}, {@code 201456}, {@code 201492}).
 */
class VampireWave10ITest {

    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_BLOOD_HUNT = "100202";         // Blood Hunt (Action)
    private static final String CARD_ECHO_HARMONIES = "100608";     // Echo of Harmonies ([mel pre] Action Modifier)
    private static final String CARD_RAVEN_SPY = "101550";          // Raven Spy (Animal Retainer, +1 intercept)
    private static final String CARD_SIDESLIP = "101779";           // Sideslip ([cel] Combat)
    private static final String CARD_TELEPATHIC_MIS = "101949";     // Telepathic Misdirection ([aus] Reaction, 1 blood)
    private static final String VAMP_CAM_SMALL = "200080";          // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_SABBAT = "200246";             // Carmen (Sabbat, cap 5)
    private static final String VAMP_PRINCE = "200753";             // Karen Suadela (Camarilla Prince, cap 7, 2 votes)
    private static final String VAMP_INFERNAL = "200985";           // Midget (Infernal, cap 3)

    @Test
    void blackhorseHenryJugglerKarshAdvAndKhaluWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView blackhorse = t.spawnVampire(t.alice(), "200204", 7);
        CardView henry = t.spawnVampire(t.alice(), "200590", 6);
        CardView juggler = t.spawnVampire(t.alice(), "200733", 7);
        CardView karshAdv = t.spawnVampire(t.alice(), "200758", 10);
        CardView khalu = t.spawnVampire(t.alice(), "200779", 7);

        CardView aliceBloodDoll = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceSideslip = t.spawnHandCard(t.alice(), CARD_SIDESLIP);
        CardView aliceBloodHuntAsh = t.spawnHandCard(t.alice(), CARD_BLOOD_HUNT);
        aliceBloodHuntAsh.moveTo(Region.ASH_HEAP);
        t.alice().reconcile();
        // Fill Alice's hand to 7 cards so playing 1 card replaces exactly 1 card (lib1) leaving lib2 on top
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            t.alice().reconcile();
        }
        CardView lib1 = t.spawnLibraryCard(t.alice(), CARD_ANCILLA_EMP);
        CardView lib2 = t.spawnLibraryCard(t.alice(), CARD_RAVEN_SPY);

        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobInfernal = t.spawnVampire(t.bob(), VAMP_INFERNAL, 3);
        CardView bobAncilla = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // Blackhorse Tanner (200204): once/turn place just-drawn card on bottom of library and draw a new card
        t.enterMasterPhase(t.alice(), 1);
        t.playFirstUsableAction(t.alice(), t.alice(), aliceBloodDoll,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, blackhorse));
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.LIBRARY);
        assertThat(isProvidedUsable(t, blackhorse, "200204:bottom_redraw", t.alice())).isTrue();
        t.playAction(t.alice(), "200204:bottom_redraw", t.alice(), blackhorse);
        assertThat(lib1.region()).isEqualTo(Region.LIBRARY);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(isProvidedUsable(t, blackhorse, "200204:bottom_redraw", t.alice())).isFalse();

        // Henry Taylor (200590): after action resolution, move a combat card Henry played from ash heap to top of library
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), henry);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bobSabbat);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.playFirstUsableAction(t.alice(), henry, aliceSideslip);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(aliceSideslip.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(isProvidedUsable(t, henry, "200590:recover_combat_card", t.alice())).isTrue();
        t.playAction(t.alice(), "200590:recover_combat_card", t.alice(), henry,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceSideslip));
        assertThat(aliceSideslip.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().library().getFirst().id()).isEqualTo(aliceSideslip.id());
        assertThat(isProvidedUsable(t, henry, "200590:recover_combat_card", t.alice())).isFalse();

        // Juggler (200733): once/combat burn 1 blood for maneuver; at long range burn 1 blood for dodge + limited additional strike
        int jugglerBloodBefore = juggler.blood();
        CombatView jugglerCombat = t.startCombatAtStep(juggler, bobSabbat, CombatStep.DETERMINE_RANGE, t.alice());
        t.maneuver(t.alice(), t.findCombatEffect("200733:combat").id(), "200733:maneuver", CombatRange.LONG);
        assertThat(juggler.blood()).isEqualTo(jugglerBloodBefore - 1);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(jugglerCombat.range()).isEqualTo(CombatRange.LONG);
        t.playAction(t.alice(), "200733:long_dodge_add_strike", juggler, juggler);
        assertThat(juggler.blood()).isEqualTo(jugglerBloodBefore - 2);
        assertThat(jugglerCombat.limitedAdditionalStrikeUsed(juggler.id())).isTrue();
        assertThat(jugglerCombat.actingDeclaredStrike()).isPresent();
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        jugglerCombat.enterEndOfCombat();
        t.finishCombat();

        // Karsh (ADV) (200758): play Blood Hunt from ash heap as prince; cannot block infernal; +3 blood hunt votes; MERGED Imperator +1 intercept
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobInfernal, karshAdv)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobSabbat, karshAdv)).isFalse();
        t.playAction(t.alice(), "200758:play_blood_hunt", karshAdv, karshAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceBloodHuntAsh),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSabbat));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(aliceBloodHuntAsh.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobSabbat.attachedViews()).anyMatch(v -> v.id().equals(aliceBloodHuntAsh.id()));

        // Verify Karsh (ADV) blood hunt & MERGED Imperator votes + intercept
        t.enterMinionPhase(t.bob());
        bobSabbat.set(Attributes.LOCKED, false);
        t.declareBleed(t.bob(), bobSabbat);
        assertThat(karshAdv.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        karshAdv.set(Attributes.MERGED, true);
        assertThat(karshAdv.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(karshAdv.integerValue(Attributes.INTERCEPT, 0).descriptions())
                .contains("+1 from Karsh (Merged)");
        t.resolveCurrentActionUnblocked();

        // Khalu (200779): burn 5 blood reflex to cancel a minion card played by predator/prey (no cost paid)
        bobSabbat.set(Attributes.LOCKED, false);
        int khaluBloodBefore = khalu.blood();
        t.chooseAction(t.bob(), bobAncilla.card().gameActions(t.game()).findFirst().orElseThrow().id(),
                bobSabbat, bobAncilla);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(isProvidedUsable(t, khalu, "200779:cancel_pred_prey_card", t.alice())).isTrue();
        t.playAction(t.alice(), "200779:cancel_pred_prey_card", t.alice(), khalu);
        t.passCancelWindow();
        assertThat(khalu.blood()).isEqualTo(khaluBloodBefore - 5);
        assertThat(bobAncilla.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void martheMichaelMidgetMithrasAndNedalWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView marthe = t.spawnVampire(t.alice(), "200942", 10);
        CardView michael = t.spawnVampire(t.alice(), "200982", 4);
        CardView midget = t.spawnVampire(t.alice(), "200985", 3);
        CardView mithras = t.spawnVampire(t.alice(), "201001", 11);
        CardView nedal = t.spawnVampire(t.alice(), "201040", 1);

        CardView aliceSideslip1 = t.spawnHandCard(t.alice(), CARD_SIDESLIP);
        CardView aliceSideslip2 = t.spawnHandCard(t.alice(), CARD_SIDESLIP);
        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobAusYoung = t.spawnVampire(t.bob(), "200639", 7); // Ira Rivers (cap 7 < 11, has AUS)
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobRaven = t.spawnInPlayCard(t.bob(), CARD_RAVEN_SPY);
        bobRaven.set(Attributes.LIFE, 1);
        bobSabbat.attachView(bobRaven);
        CardView bobTelepathic = t.spawnHandCard(t.bob(), CARD_TELEPATHIC_MIS);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Marthe Dizier (200942): after combat ends, burn 1 blood to move a card she played from ash heap to hand
        CombatView martheCombat = t.startCombatAtStep(marthe, bobSabbat, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playFirstUsableAction(t.alice(), marthe, aliceSideslip1);
        martheCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(aliceSideslip1.region()).isEqualTo(Region.ASH_HEAP);
        int martheBloodBefore = marthe.blood();
        assertThat(isProvidedUsable(t, marthe, "200942:recover_combat_card", t.alice())).isTrue();
        t.playAction(t.alice(), "200942:recover_combat_card", t.alice(), marthe,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceSideslip1));
        assertThat(marthe.blood()).isEqualTo(martheBloodBefore - 1);
        assertThat(aliceSideslip1.region()).isEqualTo(Region.HAND);
        t.discardDownToHandSize(t.alice(), aliceSideslip1, aliceAncilla);

        // Michael Luther (200982): draw 1 & discard down when entering combat + lock in referendum to force Camarilla vampire's votes
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        int libBeforeMichael = t.alice().library().size();
        CombatView michaelCombat = t.startCombatAtStep(michael, bobSabbat, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(isProvidedUsable(t, michael, "200982:combat_draw", t.alice())).isTrue();
        t.playAction(t.alice(), "200982:combat_draw", t.alice(), michael);
        assertThat(t.alice().library().size()).isEqualTo(libBeforeMichael - 1);
        t.discardDownToHandSize(t.alice(), aliceAncilla);
        assertThat(t.alice().hand().size()).isEqualTo(t.alice().effectiveHandSize());
        assertThat(isProvidedUsable(t, michael, "200982:combat_draw", t.alice())).isFalse();
        michaelCombat.enterEndOfCombat();
        t.finishCombat();

        // Mithras (+2 votes) calls referendum; Michael locks to flip Bob's Camarilla Prince's votes to FOR
        t.playFirstUsableAction(t.alice(), mithras, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, mithras)).isEqualTo(2);
        // Verify Karsh (ADV) blood hunt vote bonus + merged Imperator title (3 + 3 = 6 total votes)
        ref.setBloodHunt(true);
        CardView karshCheck = t.spawnVampire(t.alice(), "200758", 10);
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, karshCheck)).isEqualTo(3);
        assertThat(ref.totalVotesForMinion(karshCheck)).isEqualTo(3);
        karshCheck.set(Attributes.MERGED, true);
        assertThat(karshCheck.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.IMPERATOR);
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, karshCheck)).isEqualTo(3);
        assertThat(ref.totalVotesForMinion(karshCheck)).isEqualTo(6);
        ref.setBloodHunt(false);
        karshCheck.burn(Region.REMOVED);
        t.game().reconcile();

        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobPrince, VoteSide.AGAINST, 2);
        int votesForBeforeMichael = ref.effectiveVotesFor();
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(2);
        t.passReferendumImpulse(t.bob());
        assertThat(isProvidedUsable(t, michael, "200982:lock_force_cam_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "200982:lock_force_cam_votes", t.alice(), michael,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPrince),
                CardTestHarness.Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        assertThat(michael.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.effectiveVotesFor()).isEqualTo(votesForBeforeMichael + 2);
        assertThat(ref.effectiveVotesAgainst()).isZero();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Midget (200985): while acting or in combat, animal retainers (Raven Spy) lose their abilities (+1 intercept)
        assertThat(bobSabbat.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        t.declareBleed(t.alice(), midget);
        assertThat(net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(t.game(), bobRaven)).isTrue();
        assertThat(bobSabbat.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        t.resolveCurrentActionUnblocked();
        assertThat(bobSabbat.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // Mithras (201001): once/action burn 2 blood reflex to cancel reaction card played by a younger vampire (no cost paid)
        mithras.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), mithras);
        t.currentAction().set(Attributes.STEALTH, 1);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bobAusYoung);
        t.passActionImpulseTo(t.bob());
        int mithrasBloodBefore = mithras.blood();
        int ausYoungBloodBefore = bobAusYoung.blood();
        t.chooseAction(t.bob(), bobTelepathic.card().gameActions(t.game()).findFirst().orElseThrow().id(),
                bobAusYoung, bobTelepathic);
        assertThat(isProvidedUsable(t, mithras, "201001:cancel_younger_reaction", t.alice())).isTrue();
        t.playAction(t.alice(), "201001:cancel_younger_reaction", t.alice(), mithras);
        t.passCancelWindow();
        assertThat(mithras.blood()).isEqualTo(mithrasBloodBefore - 2);
        assertThat(bobAusYoung.blood()).isEqualTo(ausYoungBloodBefore); // cost not paid!
        assertThat(bobTelepathic.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Nedal, The Careless (201040): combat cards Nedal plays are not replaced until controller's next unlock phase
        if (aliceSideslip2.region() != Region.HAND) {
            aliceSideslip2.moveTo(Region.HAND);
            t.alice().reconcile();
        }
        while (t.alice().hand().size() > 7) {
            CardView drop = t.alice().hand().stream()
                    .filter(c -> !c.id().equals(aliceSideslip2.id()))
                    .findFirst()
                    .orElseThrow();
            drop.moveTo(Region.ASH_HEAP);
            t.alice().reconcile();
        }
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        assertThat(t.alice().hand().size()).isEqualTo(7);
        CombatView nedalCombat = t.startCombatAtStep(nedal, bobSabbat, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playFirstUsableAction(t.alice(), nedal, aliceSideslip2);
        assertThat(t.alice().delayedReplacementCount()).isEqualTo(1);
        assertThat(t.alice().hand().size()).isEqualTo(6); // NOT replaced yet!
        nedalCombat.enterEndOfCombat();
        t.finishCombat();

        // Next unlock phase replaces Nedal's delayed card!
        t.advanceToNextUnlock(t.alice());
        t.game().handleAllEvents();
        assertThat(t.alice().delayedReplacementCount()).isZero();
        assertThat(t.alice().hand().size()).isEqualTo(7);
    }

    @Test
    void rachelSmallpoxSundownAdvVladAndYseultWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView rachel = t.spawnVampire(t.alice(), "201148", 10);
        CardView smallpox = t.spawnVampire(t.alice(), "201299", 9);
        CardView sundownAdv = t.spawnVampire(t.alice(), "201326", 6);
        CardView vlad = t.spawnVampire(t.alice(), "201456", 10);
        CardView yseult = t.spawnVampire(t.alice(), "201492", 6);

        CardView aliceDiscardCard = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceAncilla1 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceAncilla2 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceEcho = t.spawnHandCard(t.alice(), CARD_ECHO_HARMONIES);
        CardView yseultPol = t.spawnHandCard(t.alice(), "100059");
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        t.game().reconcile();

        // Vlad Tepes (201456): uses/plays cards requiring any title or sect while remaining Independent/untitled
        // ([PIB 20150304]: alias applies only when playing/using cards, never outside card play)
        assertThat(vlad.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        assertThat(vlad.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), vlad)).isFalse();
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), vlad)).isFalse();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, "100928",
                net.vekn.vtes.enums.GameActionType.ACTION,
                () -> CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), vlad))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, "100928",
                net.vekn.vtes.enums.GameActionType.ACTION,
                () -> CardRequirements.hasSect(Sect.SABBAT).test(t.game(), vlad))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, "100928",
                net.vekn.vtes.enums.GameActionType.ACTION,
                () -> CardRequirements.hasAnySect(Sect.ANARCH, Sect.LAIBON).test(t.game(), vlad))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, "100928",
                net.vekn.vtes.enums.GameActionType.ACTION,
                () -> CardRequirements.hasTitle(Title.PRINCE).test(t.game(), vlad))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, "100928",
                net.vekn.vtes.enums.GameActionType.ACTION,
                () -> CardRequirements.hasAnyTitle(Title.JUSTICAR, Title.CARDINAL).test(t.game(), vlad))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, "100928",
                net.vekn.vtes.enums.GameActionType.ACTION,
                () -> CardRequirements.isTitled().test(t.game(), vlad))).isTrue();

        // Yseult (201492): cannot block vampires cap 5+; after replacing a [mel] card Yseult played (using [mel]), draw 1 extra card
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobPrince, yseult)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobSmall, yseult)).isFalse();
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), yseult, yseultPol);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        int libBeforeEcho = t.alice().library().size();
        String echoMelActionId = aliceEcho.card().gameActions(t.game())
                .filter(d -> d.requiredDisciplines().stream().anyMatch("mel"::equalsIgnoreCase))
                .findFirst().orElseThrow().id();
        t.playAction(t.alice(), echoMelActionId, yseult, aliceEcho);
        assertThat(t.alice().library().size()).isEqualTo(libBeforeEcho - 1); // replaced Echo of Harmonies
        assertThat(isProvidedUsable(t, yseult, "201492:mel_extra_draw", t.alice())).isTrue();
        int handBeforeExtra = t.alice().hand().size();
        t.playAction(t.alice(), "201492:mel_extra_draw", t.alice(), yseult);
        assertThat(t.alice().hand().size()).isEqualTo(handBeforeExtra + 1);
        t.discardDownToHandSize(t.alice(), aliceAncilla1, aliceAncilla2);
        assertThat(isProvidedUsable(t, yseult, "201492:mel_extra_draw", t.alice())).isFalse();
        t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        if (t.game().view().currentReferendum().isPresent()) {
            t.passReferendumImpulse(t.alice()).passReferendumImpulse(t.bob());
        }
        t.passAllActionImpulse();

        // Sundown (ADV) (201326) [MERGED]: during referendum polling, discard a political action card to force a vampire to abstain
        sundownAdv.set(Attributes.MERGED, true);
        t.playFirstUsableAction(t.alice(), rachel, aliceAncilla1);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(isProvidedUsable(t, sundownAdv, "201326:merged_abstain", t.alice())).isTrue();
        t.playAction(t.alice(), "201326:merged_abstain", t.alice(), sundownAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceAncilla2),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPrince));
        assertThat(aliceAncilla2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.isMinionAbstaining(bobPrince.id())).isTrue();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Smallpox Griet (201299): consecutive-round hand damage gives pox counter -> 1 damage on unlock -> burned if Smallpox leaves ready
        CombatView poxCombat = t.startStandaloneCombat(smallpox, bobPrince);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobPrince.optionalInteger(CryptCardsShToSz.SMALLPOX_POX_COUNTERS, 0)).isZero();
        // Advance into Round 2 and deal hand damage again
        poxCombat.startNewRoundFromEndOfCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobPrince.optionalInteger(CryptCardsShToSz.SMALLPOX_POX_COUNTERS, 0)).isEqualTo(1);
        poxCombat.enterEndOfCombat();
        t.finishCombat();

        int bobPrinceBloodBeforeUnlock = bobPrince.blood();
        t.enterUnlockPhase(t.bob());
        assertThat(isProvidedUsable(t, smallpox, "201299:pox_unlock_damage", bobPrince)).isTrue();
        assertThat(t.bob().hasMandatoryGameActions()).isTrue();
        t.playAction(t.bob(), "201299:pox_unlock_damage", bobPrince, smallpox);
        assertThat(bobPrince.blood()).isEqualTo(bobPrinceBloodBeforeUnlock - 1);
        assertThat(isProvidedUsable(t, smallpox, "201299:pox_unlock_damage", bobPrince)).isFalse();
        assertThat(t.bob().hasMandatoryGameActions()).isFalse();

        smallpox.moveTo(Region.TORPOR);
        t.pushAndHandle(Events.checkGameState());
        assertThat(bobPrince.optionalInteger(CryptCardsShToSz.SMALLPOX_POX_COUNTERS, 0)).isZero();

        // Rachel Brandywine (201148): end of discard phase shuffle cards discarded during that discard phase into library
        t.enterDiscardPhase(t.alice());
        if (aliceDiscardCard.region() != Region.HAND) {
            aliceDiscardCard.moveTo(Region.HAND);
            t.alice().reconcile();
        }
        while (t.alice().hand().size() < 8) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            t.alice().reconcile();
        }
        t.playAction(t.alice(), StandardGameActions.DISCARD_CARD, t.alice(), t.alice(),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceDiscardCard));
        assertThat(aliceDiscardCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(isProvidedUsable(t, rachel, "201148:shuffle_discarded", t.alice())).isTrue();
        t.playAction(t.alice(), "201148:shuffle_discarded", t.alice(), rachel);
        assertThat(aliceDiscardCard.region()).isEqualTo(Region.LIBRARY);
        assertThat(isProvidedUsable(t, rachel, "201148:shuffle_discarded", t.alice())).isFalse();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, net.vekn.vtes.views.View subject) {
        return subject.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, subject));
    }
}
