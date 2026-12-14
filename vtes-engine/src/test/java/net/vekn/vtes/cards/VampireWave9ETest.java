package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsG;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 9E Group 5 crypt vampires (17 special-text Group 5 vampires:
 * {@code 200194}, {@code 200297}, {@code 200454}, {@code 200482}, {@code 200492}, {@code 200553},
 * {@code 200712}, {@code 200893}, {@code 200946}, {@code 200983}, {@code 201053}, {@code 201107},
 * {@code 201131}, {@code 201269}, {@code 200101}, {@code 201436}, {@code 201510}).
 */
class VampireWave9ETest {

    private static final String CARD_GEHENNA = "100011";         // Absimiliard's Army (Gehenna)
    private static final String CARD_IMMORTAL_GRAPPLE = "100959"; // Immortal Grapple (Grapple Combat)
    private static final String CARD_ORUN = "101331";            // Orun
    private static final String CARD_SECURE_HAVEN = "101711";    // Secure Haven (Haven)
    private static final String CARD_POTENCE = "101424";         // Potence (Master Discipline)
    private static final String CARD_XTC = "102198";             // XTC-Laced Blood
    private static final String VAMP_INNER_CIRCLE = "200049";    // Alexandra (Inner Circle, Toreador)
    private static final String VAMP_TOREADOR = "200080";        // Andre LeRoux (Toreador, cap 3)
    private static final String VAMP_TITLED = "200753";          // Karen Suadela (Prince, cap 7)
    private static final String VAMP_GIOVANNI = "200344";        // Diego Giovanni (Giovanni, cap 8)
    private static final String VAMP_TREMERE = "200489";         // Gabrielle di Righetti (Tremere)

    @Test
    void bethanyFairuzaFreddyGaneshMaryAnneAndZubeidaBleedsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView toreador = t.spawnVampire(t.alice(), VAMP_TOREADOR, 3);
        CardView titled = t.spawnVampire(t.alice(), VAMP_TITLED, 7);
        CardView fairuza = t.spawnVampire(t.alice(), "200454", 4);
        CardView ganesh = t.spawnVampire(t.alice(), "200492", 6);
        CardView zubeida = t.spawnVampire(t.alice(), "201510", 8);
        CardView innerCircle = t.spawnVampire(t.alice(), VAMP_INNER_CIRCLE, 11);
        CardView maryAnne = t.spawnVampire(t.alice(), "200946", 10);
        CardView uncontrolledVamp = t.spawnCryptCard(t.alice(), VAMP_TOREADOR);
        uncontrolledVamp.moveTo(Region.UNCONTROLLED);
        uncontrolledVamp.set(Attributes.BLOOD, 0);
        CardView bethany = t.spawnVampire(t.bob(), "200194", 4);
        CardView freddy = t.spawnVampire(t.bob(), "200482", 1);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Bethany Ray: Toreador gets +1 bleed against Bob (1 -> 2)
        ActionView torBleed = t.declareBleed(t.alice(), toreador);
        assertThat(torBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Freddy Gage: Titled vampire gets +1 bleed against Bob (1 -> 2)
        ActionView titledBleed = t.declareBleed(t.alice(), titled);
        assertThat(titledBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Fairuza: -1 bleed against Bob (who controls ready minions: 1 - 1 = 0), and Ⓓ action burns 1 blood
        ActionView fairuzaBleed = t.declareBleed(t.alice(), fairuza);
        assertThat(fairuzaBleed.bleedAmount()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();
        fairuza.set(Attributes.LOCKED, false);
        int bethBloodBefore = bethany.blood();
        t.playAction(t.alice(), "200454:burn_prey_minion", fairuza, fairuza,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bethany));
        t.resolveCurrentActionUnblocked();
        assertThat(bethany.blood()).isEqualTo(bethBloodBefore - 1);

        // Zubeida: Bob has no ready vampire cap > 6 -> +1 bleed (1 -> 2)
        ActionView zubBleed = t.declareBleed(t.alice(), zubeida);
        assertThat(zubBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Ganesh: +1 bleed when Bob controls a ready Giovanni (1 -> 2)
        t.spawnVampire(t.bob(), VAMP_GIOVANNI, 8);
        ActionView ganeshBleed = t.declareBleed(t.alice(), ganesh);
        assertThat(ganeshBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Mary Anne Blaire: while ready, Inner Circle members get -2 bleed (Alexandra base 3 + Bethany 1 + Freddy 1 - 2 = 3)
        ActionView icBleed = t.declareBleed(t.alice(), innerCircle);
        assertThat(icBleed.bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Mary Anne Blaire: +1 stealth action adding 2 blood to uncontrolled vampire
        t.playAction(t.alice(), "200946:add_uncontrolled_blood", maryAnne, maryAnne,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncontrolledVamp));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(uncontrolledVamp.blood()).isEqualTo(2);
        assertThat(freddy.isInPlay()).isTrue();
    }

    @Test
    void countZaroffGwenBrandJohannAndLynnThompsonWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView zaroff = t.spawnVampire(t.alice(), "200297", 4);
        CardView gwen = t.spawnVampire(t.alice(), "200553", 3);
        CardView johann = t.spawnVampire(t.alice(), "200712", 4);
        CardView lynn = t.spawnVampire(t.alice(), "200893", 3);
        t.game().reconcile();

        // Count Zaroff: burn 1 pool to cancel a blood hunt called on Zaroff and move to uncontrolled
        StandardMinionLifecycleActions.startBloodHuntReferendum(t.game(), zaroff, t.alice().id());
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "200297:cancel_blood_hunt", t.alice(), zaroff);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(zaroff.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // Gwen Brand: mandatory unlock founder counter while opponent controls Gehenna; at 4+ gets ANI/AUS/CHI/FOR, +1 bleed, +1 cap
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA);
        gwen.set(CryptCardsG.GWEN_FOUNDER_COUNTERS, 3);
        assertThat(gwen.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.playAction(t.alice(), "200553:founder_counter", t.alice(), gwen);
        assertThat(gwen.optionalInteger(CryptCardsG.GWEN_FOUNDER_COUNTERS, 0)).isEqualTo(4);
        assertThat(gwen.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(gwen.integerValue(Attributes.CAPACITY, 3).value()).isEqualTo(4);
        assertThat(CardRequirements.vampireWithSuperior("ani").test(t.game(), gwen)).isTrue();
        assertThat(CardRequirements.vampireWithSuperior("for").test(t.game(), gwen)).isTrue();

        // Lynn Thompson: attached Haven is immediately burned on checkGameState
        CardView haven = t.attachInPlayCard(t.alice(), lynn, CARD_SECURE_HAVEN);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(haven.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Johann Matheson: XTC-Laced Blood cannot stay attached to him
        CardView xtc = t.attachInPlayCard(t.alice(), johann, CARD_XTC);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(xtc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void michaelaNgoziPedragAndPortiaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView michaela = t.spawnVampire(t.alice(), "200983", 7);
        CardView ngozi = t.spawnVampire(t.alice(), "201053", 9);
        CardView orun = t.attachInPlayCard(t.alice(), ngozi, CARD_ORUN);
        CardView pedrag = t.spawnVampire(t.alice(), "201107", 7);
        CardView portia = t.spawnVampire(t.alice(), "201131", 2);
        CardView bobPotVamp = t.spawnVampire(t.bob(), VAMP_GIOVANNI, 8);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_TOREADOR, 0);
        CardView grappleCard = t.spawnHandCard(t.bob(), CARD_IMMORTAL_GRAPPLE);
        t.game().reconcile();

        // Portia: +1 stealth when hunting (base 1 + 1 = 2); blocked hunt deals 1 environmental dmg on combat start
        t.enterMinionPhase(t.alice());
        int portiaBloodBefore = portia.blood();
        t.playAction(t.alice(), StandardGameActions.HUNT, portia, null);
        ActionView portiaHunt = t.game().view().currentAction().orElseThrow();
        assertThat(portiaHunt.stealth()).isEqualTo(2);
        bobPotVamp.set(Attributes.INTERCEPT, 2); // enough intercept to block Portia's +2 stealth hunt
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobPotVamp);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isPresent();
        // [ANK 20170930]: 1 environmental damage before range (preventable; resolves as combat exits BEFORE_RANGE)
        assertThat(portia.blood()).isEqualTo(portiaBloodBefore);
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(portia.blood()).isEqualTo(portiaBloodBefore - 1);
        t.resolveHandStrikeCombat();
        bobPotVamp.set(Attributes.REGION, Region.READY);
        bobPotVamp.set(Attributes.BLOOD, 8);

        // Michaela: burn 1 blood in CANCEL_WINDOW to cancel opposing Immortal Grapple
        int michBloodBefore = michaela.blood();
        t.startCombatAtStep(michaela, bobPotVamp, CombatStep.BEFORE_STRIKES, t.bob());
        t.chooseAction(t.bob(), grappleCard.card().gameActionIds().getFirst(), bobPotVamp, grappleCard);
        t.playAction(t.alice(), "200983:cancel_grapple_or_aim", t.alice(), michaela);
        t.passCancelWindow();
        assertThat(michaela.blood()).isEqualTo(michBloodBefore - 1);
        assertThat(grappleCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        t.resolveHandStrikeCombat();
        bobPotVamp.set(Attributes.REGION, Region.READY);
        bobPotVamp.set(Attributes.BLOOD, 8);

        // Ngozi Ekwensu: lock attached Orun for aggravated hand strikes this round
        CombatView ngoziCombat = t.startCombatAtStep(ngozi, bobPotVamp, CombatStep.BEFORE_STRIKES, t.alice());
        t.playAction(t.alice(), "201053:lock_orun_agg", ngozi, ngozi);
        assertThat(orun.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ngoziCombat.handStrikeDamageType(ngozi.id())).isEqualTo(DamageType.AGGRAVATED);
        t.resolveHandStrikeCombat();

        // Pedrag Hasek: cannot commit diablerie
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.DIABLERIE, pedrag, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorpor)))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void seterpenreTheAnkouAndVerbruchWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView seterpenre = t.spawnVampire(t.alice(), "201269", 10);
        CardView ankou = t.spawnVampire(t.alice(), "200101", 10);
        CardView verbruch = t.spawnVampire(t.alice(), "201436", 5);
        CardView potHand = t.spawnHandCard(t.alice(), CARD_POTENCE);
        CardView cryptTremere = t.spawnCryptCard(t.alice(), VAMP_TREMERE);
        CardView bobHunter = t.spawnVampire(t.bob(), VAMP_TOREADOR, 1);
        t.game().reconcile();

        // Trigger enter-play state checks for Seterpenre and Verbruch
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();

        // Seterpenre: attach master Discipline card from hand; capacity stays 10 (not 11)
        t.playAction(t.alice(), "201269:enter_play_disciplines", t.alice(), seterpenre,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, potHand.id().toString()));
        assertThat(potHand.optionalId(Attributes.ATTACHED_TO)).contains(seterpenre.id());
        assertThat(seterpenre.integerValue(Attributes.CAPACITY, 10).value()).isEqualTo(10);

        // Verbruch (has Flight): search crypt for a Tremere and move to uncontrolled region
        assertThat(CardRequirements.vampireWith("fli").test(t.game(), verbruch)).isTrue();
        t.playAction(t.alice(), "201436:search_tremere_crypt", t.alice(), verbruch,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, cryptTremere));
        assertThat(cryptTremere.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // The Ankou: after bobHunter successfully hunts (even on Bob's turn), Ankou can burn bobHunter!
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.HUNT, bobHunter, null);
        t.resolveCurrentActionUnblocked();
        t.playAction(t.alice(), "200101:burn_hunter", ankou, ankou,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobHunter));
        t.resolveCurrentActionUnblocked();
        assertThat(bobHunter.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }
}
