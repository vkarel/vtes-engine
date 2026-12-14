package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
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
 * Integration tests for Wave 10E Group 3 crypt vampires (20 special-text Group 3 vampires:
 * {@code 200137}, {@code 200223}, {@code 200248}, {@code 201204}, {@code 201304}, {@code 201333},
 * {@code 201375}, {@code 201384}, {@code 201397}, {@code 201423}, {@code 201434}, {@code 201435},
 * {@code 201445}, {@code 201465}, {@code 201469}, {@code 201478}, {@code 201486}, {@code 201487},
 * {@code 201502}, {@code 201505}).
 */
class VampireWave10ETest {

    private static final String CARD_ALIA = "100039";             // Alia, God's Messenger (Ally)
    private static final String CARD_ANCILLA = "100065";          // Ancilla Empowerment (Political Action)
    private static final String CARD_TASHA = "101943";            // Tasha Morgan (Retainer)
    private static final String CARD_TELEPATHIC = "101950";       // Telepathic Tracking ([aus] Combat)
    private static final String VAMP_CAM_SMALL = "200080";        // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_SABBAT = "200246";           // Carmen (Sabbat, cap 5)

    @Test
    void aristotleBrunhildeCarnaRosaSoldatJolanAndTobiasWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aristotle = t.spawnVampire(t.alice(), "200137", 9);
        CardView brunhilde = t.spawnVampire(t.alice(), "200223", 8);
        CardView carna = t.spawnVampire(t.alice(), "200248", 4);
        CardView carnaRetainer = t.attachInPlayCard(t.alice(), carna, CARD_TASHA);
        CardView rosa = t.spawnVampire(t.alice(), "201204", 5);
        CardView regent = t.spawnVampire(t.alice(), VAMP_SABBAT, 5);
        regent.set(Attributes.TITLE, Title.REGENT);
        CardView soldat = t.spawnVampire(t.alice(), "201304", 7);
        CardView jolan = t.spawnVampire(t.alice(), "201333", 9);
        CardView tobias = t.spawnVampire(t.alice(), "201375", 7);
        CardView yazid = t.spawnVampire(t.alice(), "201486", 8);

        CardView bobVentrue = t.spawnVampire(t.bob(), "201465", 8); // Weirich Waldburg (Ventrue)
        CardView aliaCard = t.spawnHandCard(t.alice(), CARD_ALIA);
        t.game().reconcile();

        // Aristotle de Laurent (200137): while ready, EACH Methuselah gets +1 hand size (7 -> 8)
        assertThat(aristotle.region()).isEqualTo(Region.READY);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        assertThat(t.bob().effectiveHandSize()).isEqualTo(8);

        // Unlock phase: Rosa Martínez (201204) gains 1 blood (another ready Regent); Carna (200248) burns retainer for +2 blood
        t.advanceToNextUnlock(t.alice());
        assertThat(rosa.blood()).isEqualTo(6);

        assertThat(isProvidedUsable(t, carna, "200248:unlock_burn_retainer", t.alice())).isTrue();
        t.playAction(t.alice(), "200248:unlock_burn_retainer", t.alice(), carna,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, carnaRetainer));
        t.pushAndHandle(Events.checkGameState());
        assertThat(carnaRetainer.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(carna.blood()).isEqualTo(6);

        t.enterMinionPhase(t.alice());

        // Brunhilde (200223): +1 bleed vs Methuselah controlling a ready Ventrue (bobVentrue) -> 2
        ActionView brunBleed1 = t.declareBleed(t.alice(), brunhilde);
        assertThat(brunBleed1.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Without ready Ventrue, Brunhilde bleeds for normal 1
        bobVentrue.moveTo(Region.TORPOR);
        brunhilde.set(Attributes.LOCKED, false);
        ActionView brunBleed2 = t.declareBleed(t.alice(), brunhilde);
        assertThat(brunBleed2.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        bobVentrue.moveTo(Region.READY);

        // Tobias Smith (201375): give another non-titled controlled Sabbat vampire (cap >= 6, Soldat) Title.BISHOP
        t.playAction(t.alice(), "201375:grant_bishop", tobias, tobias,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, soldat));
        t.resolveCurrentActionUnblocked();
        assertThat(soldat.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BISHOP);

        // Soldat (201304): burn The Edge to give any Black Hand vampire (Yazid) an optional maneuver
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        CombatView bhCombat = t.startCombatAtStep(yazid, bobVentrue, CombatStep.DETERMINE_RANGE, t.alice());
        assertThat(isProvidedUsable(t, soldat, "201304:edge_black_hand_maneuver", t.alice())).isTrue();
        t.playAction(t.alice(), "201304:edge_black_hand_maneuver", t.alice(), soldat,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, yazid));
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        t.maneuver(t.alice(), t.findCombatEffect("201304:maneuver_effect").id(), "201304:maneuver", CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(bhCombat.range()).isEqualTo(CombatRange.LONG);
        bhCombat.enterEndOfCombat();
        t.finishCombat();

        // Szechenyi Jolán, Mother of Horrors (201333): successful recruit action -> unlock during discard phase
        t.playFirstUsableAction(t.alice(), jolan, aliaCard);
        t.resolveCurrentActionUnblocked();
        assertThat(jolan.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.enterDiscardPhase(t.alice());
        assertThat(isProvidedUsable(t, jolan, "201333:discard_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "201333:discard_unlock", t.alice(), jolan);
        assertThat(jolan.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void torvusTylerValkyrieVelyaVenereAndVictorineWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torvus = t.spawnVampire(t.alice(), "201384", 9);
        CardView tyler = t.spawnVampire(t.alice(), "201397", 6);
        CardView valkyrie = t.spawnVampire(t.alice(), "201423", 4);
        CardView velya = t.spawnVampire(t.alice(), "201434", 9);
        CardView venere = t.spawnVampire(t.alice(), "201435", 3);
        venere.moveTo(Region.TORPOR);
        CardView victorine = t.spawnVampire(t.alice(), "201445", 8);

        CardView bobTorporVictim = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 0);
        bobTorporVictim.moveTo(Region.TORPOR);
        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView ausCard1 = t.spawnHandCard(t.alice(), CARD_TELEPATHIC);
        CardView ausCard2 = t.spawnHandCard(t.alice(), CARD_TELEPATHIC);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        // Venere Carboni (201435): in torpor during Alice's unlock phase, burn 1 blood to move to READY
        t.advanceToNextUnlock(t.alice());
        assertThat(isProvidedUsable(t, venere, "201435:unlock_leave_torpor", t.alice())).isTrue();
        t.playAction(t.alice(), "201435:unlock_leave_torpor", t.alice(), venere);
        assertThat(venere.region()).isEqualTo(Region.READY);
        assertThat(venere.blood()).isEqualTo(2);

        t.enterMinionPhase(t.alice());

        // Valkyrie (201423): with Brunhilde ready, Valkyrie CAN perform directed bleed action
        CardView brunhilde = t.spawnVampire(t.alice(), "200223", 8);
        t.game().reconcile();
        t.declareBleed(t.alice(), valkyrie);
        t.resolveCurrentActionUnblocked();
        assertThat(brunhilde.region()).isEqualTo(Region.READY);

        // Tyler (201397): diablerie unlocks Tyler & grants +1 blood
        int tylerBeforeDiab = tyler.blood();
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, tyler, tyler,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorporVictim));
        t.resolveCurrentActionUnblocked();
        // Close automatic Blood Hunt referendum (fails with 0 votes)
        if (t.game().view().currentReferendum().isPresent()) {
            t.passCancelWindow();
            t.advanceReferendumTo(ReferendumState.POLLING);
            t.passReferendumImpulse(t.alice());
            t.passReferendumImpulse(t.bob());
            t.passReferendumImpulse(t.alice());
            t.passReferendumImpulse(t.bob());
        }
        assertThat(tyler.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(tyler.blood()).isEqualTo(tylerBeforeDiab + 1);

        // Tyler (201397): once/turn burn 1 blood for +1 bleed (consumes once-per-turn shared with vote)
        ActionView tylerBleed = t.declareBleed(t.alice(), tyler);
        int tylerBeforeBleed = tyler.blood();
        assertThat(isProvidedUsable(t, tyler, "201397:burn_for_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "201397:burn_for_bleed", t.alice(), tyler);
        assertThat(tyler.blood()).isEqualTo(tylerBeforeBleed - 1);
        assertThat(tylerBleed.bleedAmount()).isEqualTo(2);
        assertThat(isProvidedUsable(t, tyler, "201397:burn_for_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Velya, The Flayer (201434): once/combat press step discard [aus] card for 1 press
        CombatView velyaCombat = t.startStandaloneCombat(velya, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(isProvidedUsable(t, velya, "201434:discard_aus_press", t.alice())).isTrue();
        t.playAction(t.alice(), "201434:discard_aus_press", t.alice(), velya,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ausCard1));
        assertThat(ausCard1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ausCard2.region()).isEqualTo(Region.HAND);
        // Once per combat: cannot use again in same combat even with another [aus] card in hand
        assertThat(isProvidedUsable(t, velya, "201434:discard_aus_press", t.alice())).isFalse();
        t.pressFromEffect(t.alice(), "201434:press_effect", "201434:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(velyaCombat.round()).isEqualTo(2);
        velyaCombat.enterEndOfCombat();
        t.finishCombat();

        // Victorine Lafourcade (201445): 1 optional press each combat
        bobSabbat.set(Attributes.BLOOD, 5);
        CombatView vicCombat = t.startStandaloneCombat(victorine, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.pressFromEffect(t.alice(), "201445:combat", "201445:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(vicCombat.round()).isEqualTo(2);
        vicCombat.enterEndOfCombat();
        t.finishCombat();

        // Advance to Bob's turn: Torvus Bloodbeard (201384) burns The Edge during Bob's minion phase to unlock;
        // Victorine Lafourcade (201445) burns The Edge to cause cap <= 4 vampire's bleed to fail;
        // Tyler (201397) burns 1 blood in polling step for +1 vote on a fresh turn!
        t.advanceToNextUnlock(t.bob());
        torvus.set(Attributes.LOCKED, true);
        t.enterMinionPhase(t.bob());

        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        assertThat(isProvidedUsable(t, torvus, "201384:edge_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "201384:edge_unlock", t.alice(), torvus);
        assertThat(torvus.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();

        // Victorine Lafourcade (201445): Bob's cap-3 vampire bleeds Alice -> Alice burns The Edge -> action fails!
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        int alicePoolBefore = t.alice().pool();
        t.declareBleed(t.bob(), bobSmall);
        assertThat(isProvidedUsable(t, victorine, "201445:edge_fail_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "201445:edge_fail_bleed", t.alice(), victorine);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);

        // Fresh Alice turn: Tyler burns 1 blood for +1 vote in polling step
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), tyler, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        int tylerVotesBefore = ref.totalVotesForMinion(tyler);
        int tylerBloodBefore = tyler.blood();
        assertThat(isProvidedUsable(t, tyler, "201397:burn_for_vote", t.alice())).isTrue();
        t.playAction(t.alice(), "201397:burn_for_vote", t.alice(), tyler);
        assertThat(tyler.blood()).isEqualTo(tylerBloodBefore - 1);
        assertThat(ref.totalVotesForMinion(tyler)).isEqualTo(tylerVotesBefore + 1);
        assertThat(isProvidedUsable(t, tyler, "201397:burn_for_vote", t.alice())).isFalse();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Valkyrie (201423): without Brunhilde ready, directed action is rejected (placed last since negative test throws)
        brunhilde.moveTo(Region.TORPOR);
        valkyrie.set(Attributes.LOCKED, false);
        t.game().reconcile();
        assertThatThrownBy(() -> t.declareBleed(t.alice(), valkyrie))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Brunhilde");
    }

    @Test
    void weirichWilliamXaviarYazidYitzakZayyatAndZharaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView weirich = t.spawnVampire(t.alice(), "201465", 8);
        CardView primogen = t.spawnVampire(t.alice(), "200248", 7); // Carna (Primogen)
        CardView william = t.spawnVampire(t.alice(), "201469", 9);
        CardView xaviar = t.spawnVampire(t.alice(), "201478", 10);
        CardView yazid = t.spawnVampire(t.alice(), "201486", 8);
        CardView yitzak = t.spawnVampire(t.alice(), "201487", 7);
        CardView zayyat = t.spawnVampire(t.alice(), "201502", 10);
        CardView aliceUncontrolled = t.spawnUncontrolled(t.alice(), VAMP_CAM_SMALL, 0);
        CardView zhara = t.spawnVampire(t.alice(), "201505", 1);
        zhara.moveTo(Region.TORPOR);

        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Weirich Waldburg (201465): while ready, controlled Primogen gets +1 stealth
        assertThat(weirich.region()).isEqualTo(Region.READY);
        ActionView primBleed = t.declareBleed(t.alice(), primogen);
        assertThat(primBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // William Biltmore (201469): once/action burn 1 blood for +1 stealth when blocked
        ActionView willBleed = t.declareBleed(t.alice(), william);
        int willBefore = william.blood();
        assertThat(isProvidedUsable(t, william, "201469:burn_for_stealth", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobSmall).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, william, "201469:burn_for_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "201469:burn_for_stealth", t.alice(), william);
        assertThat(william.blood()).isEqualTo(willBefore - 1);
        assertThat(willBleed.stealth()).isEqualTo(1);
        assertThat(isProvidedUsable(t, william, "201469:burn_for_stealth", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Xaviar (ADV) (201478): can unlock optionally during POST_REFERENDUM after a referendum called by him passes
        t.playFirstUsableAction(t.alice(), xaviar, ancilla);
        t.resolveCurrentActionUnblocked();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), xaviar, VoteSide.FOR, 3);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        // Referendum passed and entered POST_REFERENDUM window -> player decides whether to unlock Xaviar
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.REFERENDUM_POST);
        assertThat(xaviar.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, xaviar, "201478:post_ref_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "201478:post_ref_unlock", t.alice(), xaviar);
        assertThat(xaviar.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        // Outside POST_REFERENDUM, Xaviar's post-referendum unlock is no longer usable
        xaviar.set(Attributes.LOCKED, true);
        assertThat(isProvidedUsable(t, xaviar, "201478:post_ref_unlock", t.alice())).isFalse();

        // Yazid Tamari (ADV) (201486): +1 stealth during directed actions; MERGED Anarch (retaining base Seraph)
        ActionView yazidBleed = t.declareBleed(t.alice(), yazid);
        assertThat(yazidBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(yazid.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        CardView yazidBase = t.spawnVampire(t.alice(), "201485", 8);
        net.vekn.vtes.effects.standard.StandardMinionLifecycleActions.performVampireMerge(t.game(), yazid, yazidBase);
        assertThat(yazid.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(yazid.booleanValue(net.vekn.vtes.cards.Card.SERAPH, false).value()).isTrue();

        // Zayyat, The Sandstorm (201502): +1 stealth transfer up to 3 blood to younger uncontrolled + once/turn burn 2 for +2 stealth
        int zayyatBefore = zayyat.blood();
        bobSmall.set(Attributes.INTERCEPT, 1);
        t.playAction(t.alice(), "201502:transfer_uncontrolled", zayyat, zayyat,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceUncontrolled),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "3"));
        ActionView zayyatAct = t.currentAction();
        assertThat(zayyatAct.stealth()).isEqualTo(1);
        assertThat(isProvidedUsable(t, zayyat, "201502:burn_2_stealth_2", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobSmall).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, zayyat, "201502:burn_2_stealth_2", t.alice())).isTrue();
        t.playAction(t.alice(), "201502:burn_2_stealth_2", t.alice(), zayyat);
        assertThat(zayyatAct.stealth()).isEqualTo(3);
        assertThat(isProvidedUsable(t, zayyat, "201502:burn_2_stealth_2", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();
        bobSmall.set(Attributes.INTERCEPT, 0);
        assertThat(zayyat.blood()).isEqualTo(zayyatBefore - 5); // 2 burned + 3 moved
        assertThat(aliceUncontrolled.blood()).isEqualTo(3);

        // Zhara (201505): leave torpor costs 1 less blood (2 - 1 = 1)
        t.playAction(t.alice(), StandardGameActions.RESCUE_SELF, zhara, zhara);
        t.resolveCurrentActionUnblocked();
        assertThat(zhara.region()).isEqualTo(Region.READY);
        assertThat(zhara.blood()).isZero();

        // Yitzak (201487): D action locks younger vampire (bobSmall) and skips its next unlock
        t.playAction(t.alice(), "201487:lock_younger", yitzak, yitzak,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobSmall.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
        t.advanceToNextUnlock(t.bob());
        assertThat(bobSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
