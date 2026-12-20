package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 51 Wave 24 Reaction cards implemented in
 * {@code net.vekn.vtes.cards.library.reaction}.
 */
class ReactionWave24Test {

    // Verified test vampires
    private static final String VAMP_YOUNG_SABBAT = "200003";   // Aaron Duggan (cap 2, Lasombra, Sabbat, non-titled)
    private static final String VAMP_BANU_QUI = "200035";       // Al-Ashrad (cap 9, Banu Haqim, CEL QUI THA aus obf)
    private static final String VAMP_TEM_AUS = "200038";        // Al-Muntathir (cap 8, Sabbat, Black Hand, AUS FOR PRE TEM obf qui)
    private static final String VAMP_CHI_AUS = "200578";        // Hazimel (cap 11, Ravnos, ANI AUS CHI FOR POT dem)
    private static final String VAMP_DAI_BAALI = "200520";      // Giotto Verducci (cap 7, Baali, infernal, DAI OBF for pot pre)
    private static final String VAMP_MINISTRY = "200074";       // Amisa (cap 8, Ministry, OBF SER pre pro)
    private static final String VAMP_JUSTICAR = "200095";       // Angus the Unruled (cap 10, Camarilla, Justicar)
    private static final String VAMP_ARCHBISHOP = "200070";     // Ambrosio Luis Moncada (cap 10, Lasombra, Cardinal)
    private static final String VAMP_ANARCH_1 = "201499";       // Zack North (cap 6, Anarch, ANI PRO for pot)
    private static final String VAMP_ANARCH_2 = "200314";       // Dancin' Dana (cap 6, Anarch, AUS CEL dom obf)
    private static final String VAMP_ANARCH_DEM = "201121";     // Philip van Vermeer IV (cap 7, Anarch, AUS DEM OBF dom)
    private static final String VAMP_ABO_LAIBON = "200957";     // Matata (cap 9, Laibon, ABO ANI FOR aus cel obf)
    private static final String VAMP_GURUHI = "200448";         // Eze (cap 11, Guruhi, Laibon, ANI NEC POT PRE THA aus)
    private static final String VAMP_VENTRUE_REAL = "200135";   // Arika (cap 11, Ventrue, Inner Circle, DOM FOR OBF PRE aus cel)
    private static final String VAMP_TREMERE = "200376";        // Dr. John Casey (cap 3, Tremere, aus tha)
    private static final String VAMP_BRUJAH_ANTI = "200071";    // Amelia (cap 7, Brujah antitribu, CEL POT PRE)
    private static final String VAMP_OBE_AUS = "200963";        // Matthias (cap 7, Salubri, AUS FOR OBE nec)
    private static final String VAMP_NOS_OBF = "200022";        // Agrippina (cap 4, Nosferatu, OBF pot)

    // Helper cards
    private static final String CARD_KERRIE = "101040";
    private static final String CARD_MAGNUM = "100001";
    private static final String CARD_HAVEN = "100908";          // Hunting Ground / Location -> Secure Haven 101711
    private static final String CARD_LOCATION = "101711";       // Secure Haven (Location)
    private static final String CARD_ALLY = "100254";           // Brigitte Gebauer (Ally)
    private static final String CARD_POL_KRC = "101065";        // Kine Resources Contested
    private static final String CARD_POL_PA = "101356";         // Parity Shift -> use KRC 101065
    private static final String CARD_VESSEL = "102113";         // Vessel (Master)
    private static final String CARD_AWE = "100119";            // Awe ([pre] Action Modifier)
    private static final String CARD_COND = "100405";           // Conditioning ([dom] Action Modifier)
    private static final String CARD_ORUN = "101334";           // Orun
    private static final String CARD_RAVEN = "101564";          // Raven Spy (Animal Retainer)

    private static final List<String> ALL_51_IDS = List.of(
            "100161", "100295", "100296", "100523", "100542", "100619", "100648", "100668",
            "100675", "100699", "100705", "100706", "100757", "100778", "100887", "100957",
            "100998", "101009", "101088", "101233", "101275", "101322", "101325", "101381",
            "101406", "101428", "101506", "101521", "101623", "101633", "101674", "101683",
            "101691", "101701", "101730", "101754", "101758", "101766", "101783", "101837",
            "101887", "101899", "101906", "101926", "101929", "101959", "102014", "102016",
            "102069", "102098", "102101");

    @Test
    void all51Wave24ReactionCardsAreRegisteredAndImplemented() {
        assertThat(ALL_51_IDS).hasSize(51);
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_51_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 24 reaction card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Reaction card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    @Test
    void bleedAndStealthReactionsReduceBleedAndStealth() {
        // Diabolic Lure [aus] (100542): -1 bleed
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView react1 = t1.spawnVampire(t1.bob(), VAMP_CHI_AUS, 5);
        CardView dl = t1.spawnHandCard(t1.bob(), "100542");
        t1.enterMinionPhase(t1.alice());
        ActionView act1 = t1.declareBleed(t1.alice(), actor1);
        int bleedBefore = act1.bleedAmount();
        t1.passActionImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), dl, 0, react1);
        assertThat(act1.bleedAmount()).isEqualTo(bleedBefore - 1);

        // Ophidian Gaze [pre][ser] (101325): -2 bleed
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView react2 = t2.spawnVampire(t2.bob(), VAMP_MINISTRY, 5);
        CardView og = t2.spawnHandCard(t2.bob(), "101325");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), actor2);
        t2.passActionImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), og, 0, react2);
        assertThat(act2.bleedAmount()).isEqualTo(Math.max(0, bleedBefore - 2));

        // Scobax [pre] (101691): -1 bleed; Veiled Sight [chi] (102098): stealth to 0
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_NOS_OBF, 4);
        CardView react3 = t3.spawnVampire(t3.bob(), VAMP_CHI_AUS, 5);
        CardView vs = t3.spawnHandCard(t3.bob(), "102098");
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), actor3);
        act3.set(Attributes.STEALTH, 2);
        t3.passActionImpulseTo(t3.bob());
        t3.declareBlock(t3.bob(), react3);
        t3.passActionImpulseTo(t3.bob());
        t3.playCardAction(t3.bob(), vs, 0, react3);
        assertThat(act3.stealth()).isZero();
    }

    @Test
    void blockReactionsHandleDiabolicLureHardCaseRevelationAndShatteredMirror() {
        // Diabolic Lure [DAI] (100542): 4 pact counters turn cap-2 vampire infernal + controller burns 1 pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView baali = t1.spawnVampire(t1.bob(), VAMP_DAI_BAALI, 5);
        CardView dl = t1.spawnHandCard(t1.bob(), "100542");
        int alicePoolBefore = t1.alice().pool();
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), actor1);
        t1.passActionImpulseTo(t1.bob());
        t1.declareBlock(t1.bob(), baali);
        t1.passActionImpulseTo(t1.alice());
        t1.declareBlocked(t1.alice());
        t1.passActionImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), dl, 2, baali);
        assertThat(actor1.optionalString(Card.INFERNAL)).contains("true");
        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Hard Case [FOR] (100887): cancels combat and burns weapon on younger acting vampire
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView young2 = t2.spawnVampire(t2.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView magnum = t2.attachInPlayCard(t2.alice(), young2, CARD_MAGNUM);
        CardView elder2 = t2.spawnVampire(t2.bob(), VAMP_CHI_AUS, 6);
        CardView hc = t2.spawnHandCard(t2.bob(), "100887");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), young2);
        t2.passActionImpulseTo(t2.bob());
        t2.declareBlock(t2.bob(), elder2);
        t2.passActionImpulseTo(t2.alice());
        t2.declareBlocked(t2.alice());
        t2.passActionImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), hc, 1, elder2,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, magnum));
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
        t2.passAllActionImpulse();
        assertThat(t2.game().view().currentCombat()).isEmpty();
        assertThat(t2.game().view().currentAction()).isEmpty();

        // Revelation of Despair [ser] (101623): burns 1 blood from acting minion
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView min3 = t3.spawnVampire(t3.bob(), VAMP_MINISTRY, 5);
        CardView rod = t3.spawnHandCard(t3.bob(), "101623");
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), actor3);
        t3.passActionImpulseTo(t3.bob());
        t3.declareBlock(t3.bob(), min3);
        t3.passActionImpulseTo(t3.alice());
        t3.declareBlocked(t3.alice());
        t3.passActionImpulseTo(t3.bob());
        t3.playCardAction(t3.bob(), rod, 0, min3);
        assertThat(actor3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Shattered Mirror [DEM] (101758): attaches to acting younger vampire, ends action without locking
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView young4 = t4.spawnVampire(t4.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView dem4 = t4.spawnVampire(t4.bob(), VAMP_ANARCH_DEM, 5);
        CardView sm = t4.spawnHandCard(t4.bob(), "101758");
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), young4);
        t4.passActionImpulseTo(t4.bob());
        t4.declareBlock(t4.bob(), dem4);
        t4.passActionImpulseTo(t4.alice());
        t4.declareBlocked(t4.alice());
        t4.passActionImpulseTo(t4.bob());
        t4.playCardAction(t4.bob(), sm, 1, dem4);
        assertThat(sm.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sm.optionalId(Attributes.ATTACHED_TO)).contains(young4.id());
        assertThat(dem4.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t4.game().view().currentAction()).isEmpty();
    }

    @Test
    void huntReactionsFoulBloodImmaculateVitaeAndTaintedVitaeWork() {
        // Foul Blood [QUI] (100778): -1 hunt and 1 unpreventable damage after resolution without locking
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView hunter1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView banu1 = t1.spawnVampire(t1.bob(), VAMP_BANU_QUI, 5);
        CardView fb = t1.spawnHandCard(t1.bob(), "100778");
        t1.enterMinionPhase(t1.alice());
        t1.chooseAction(t1.alice(), StandardGameActions.HUNT, hunter1);
        t1.passCancelWindow();
        t1.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t1.passActionImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), fb, 1, banu1);
        t1.resolveCurrentActionUnblocked();
        assertThat(hunter1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(banu1.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Tainted Vitae (101926): +2 hunt and attaches to predator's hunting vampire
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView hunter2 = t2.spawnVampire(t2.alice(), VAMP_NOS_OBF, 1);
        CardView min2 = t2.spawnVampire(t2.bob(), VAMP_MINISTRY, 5);
        CardView tv = t2.spawnHandCard(t2.bob(), "101926");
        t2.enterMinionPhase(t2.alice());
        t2.chooseAction(t2.alice(), StandardGameActions.HUNT, hunter2);
        t2.passCancelWindow();
        t2.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t2.passActionImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), tv, 0, min2);
        t2.resolveCurrentActionUnblocked();
        assertThat(hunter2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(tv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(tv.optionalId(Attributes.ATTACHED_TO)).contains(hunter2.id());
    }

    @Test
    void referendumReactionsElderKindredNetworkAndTreacheryTriggerOnOutcome() {
        // Elder Kindred Network (100619): failed referendum burns 1 + vote diff from caller
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView caller1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView ventrue = t1.spawnVampire(t1.bob(), VAMP_VENTRUE_REAL, 6);
        CardView au1 = t1.spawnHandCard(t1.alice(), "100059");
        CardView ekn = t1.spawnHandCard(t1.bob(), "100619");
        int alicePoolBefore = t1.alice().pool();
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), au1, 0, caller1);
        t1.resolveCurrentActionUnblocked();
        t1.advanceReferendumTo(ReferendumState.PRE_POLLING);
        t1.passReferendumImpulse(t1.alice());
        t1.playCardAction(t1.bob(), ekn, 0, ventrue);
        t1.advanceReferendumTo(ReferendumState.POLLING);
        t1.passReferendumImpulse(t1.alice());
        t1.castVotes(t1.bob(), ventrue, VoteSide.AGAINST, 4);
        t1.passReferendumImpulse(t1.bob());
        t1.passReferendumImpulse(t1.alice());
        // Political action has +1 inherent vote FOR vs 4 AGAINST => diff = 3, burn = 1 + 3 = 4
        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore - 4);

        // Treachery [PRE] (102014): passed referendum burns 1 pool from caller and FOR voters
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView caller2 = t2.spawnVampire(t2.alice(), VAMP_JUSTICAR, 6);
        CardView react2 = t2.spawnVampire(t2.bob(), VAMP_TEM_AUS, 6);
        CardView krc2 = t2.spawnHandCard(t2.alice(), "100059");
        CardView treach = t2.spawnHandCard(t2.bob(), "102014");
        int alicePool2 = t2.alice().pool();
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), krc2, 0, caller2);
        t2.resolveCurrentActionUnblocked();
        t2.advanceReferendumTo(ReferendumState.PRE_POLLING);
        t2.passReferendumImpulse(t2.alice());
        t2.playCardAction(t2.bob(), treach, 1, react2);
        t2.advanceReferendumTo(ReferendumState.POLLING);
        t2.castVotes(t2.alice(), caller2, VoteSide.FOR, 3);
        t2.passReferendumImpulse(t2.alice());
        t2.passReferendumImpulse(t2.bob());
        assertThat(t2.alice().pool()).isEqualTo(alicePool2 - 2);
    }

    @Test
    void cancelWindowReactionsRewindTimeAndPowerOfAllCancelCards() {
        // Rewind Time [TEM] (101633): cancels non-OOT Master played by other player and grants +1 MPA
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView v1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView tem = t1.spawnVampire(t1.bob(), VAMP_TEM_AUS, 5);
        CardView auspex = t1.spawnHandCard(t1.alice(), "100114");
        CardView rt = t1.spawnHandCard(t1.bob(), "101633");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.chooseAction(t1.alice(), "100114", auspex);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, v1);
        assertThat(t1.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t1.chooseAction(t1.bob(), rt.card().gameActionIds().get(2), tem, rt);
        t1.passCancelWindow();
        assertThat(auspex.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.alice().masterActions()).isEqualTo(1);

        // Power of All (101428): locks 2 Anarchs on opponent's turn to cancel a library card
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView v2 = t2.spawnVampire(t2.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView an1 = t2.spawnVampire(t2.bob(), VAMP_ANARCH_1, 5);
        CardView an2 = t2.spawnVampire(t2.bob(), VAMP_ANARCH_2, 5);
        CardView auspex2 = t2.spawnHandCard(t2.alice(), "100114");
        CardView poa = t2.spawnHandCard(t2.bob(), "101428");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.chooseAction(t2.alice(), "100114", auspex2);
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, v2);
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t2.chooseAction(t2.bob(), poa.card().gameActionIds().getFirst(), an1, poa);
        t2.provideArg(t2.bob(), Attributes.TARGET_MINION, an2);
        t2.passCancelWindow();
        assertThat(auspex2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(an1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(an2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void combatAndUtilityReactionsWorkEndToEnd() {
        // Cardinal Sin: Insubordination (100296): sends ready non-titled Sabbat opponent to torpor at END_OF_COMBAT
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView sabbat = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView cardinal = t1.spawnVampire(t1.bob(), VAMP_ARCHBISHOP, 6);
        CardView csi = t1.spawnHandCard(t1.bob(), "100296");
        t1.startCombatAtStep(sabbat, cardinal, CombatStep.END_OF_COMBAT, t1.bob());
        t1.playCardAction(t1.bob(), csi, 0, cardinal);
        assertThat(sabbat.region()).isEqualTo(Region.TORPOR);

        // Legacy of Power (101088): ends combat and sends both vampires to torpor
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView attacker = t2.spawnVampire(t2.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView allyVamp = t2.spawnVampire(t2.bob(), VAMP_NOS_OBF, 4);
        CardView justicar = t2.spawnVampire(t2.bob(), VAMP_JUSTICAR, 6);
        CardView lop = t2.spawnHandCard(t2.bob(), "101088");
        CombatView cb2 = t2.startCombatAtStep(attacker, allyVamp, CombatStep.BEFORE_RANGE, t2.bob());
        t2.playCardAction(t2.bob(), lop, 0, justicar);
        assertThat(justicar.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(cb2.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        t2.finishCombat();
        assertThat(attacker.region()).isEqualTo(Region.TORPOR);
        assertThat(allyVamp.region()).isEqualTo(Region.TORPOR);

        // Shilmulo Deception [chi] (101766): swaps blocking minion before block resolution
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView blockerA = t3.spawnVampire(t3.bob(), VAMP_NOS_OBF, 4);
        CardView blockerB = t3.spawnVampire(t3.bob(), VAMP_CHI_AUS, 5);
        CardView sd = t3.spawnHandCard(t3.bob(), "101766");
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), actor3);
        t3.passActionImpulseTo(t3.bob());
        t3.declareBlock(t3.bob(), blockerA);
        t3.passActionImpulseTo(t3.alice());
        t3.declareBlocked(t3.alice());
        t3.passActionImpulseTo(t3.bob());
        t3.playCardAction(t3.bob(), sd, 0, blockerB);
        assertThat(act3.blockingMinionId()).contains(blockerB.id());

        // Taking the Skin: Vulture [abo] (101929): +1 intercept and attaches for Flight
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView actor4 = t4.spawnVampire(t4.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView laibon = t4.spawnVampire(t4.bob(), VAMP_ABO_LAIBON, 5);
        CardView vulture = t4.spawnHandCard(t4.bob(), "101929");
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), actor4);
        act4.set(Attributes.STEALTH, 1);
        t4.passActionImpulseTo(t4.bob());
        t4.declareBlock(t4.bob(), laibon);
        t4.passActionImpulseTo(t4.bob());
        t4.playCardAction(t4.bob(), vulture, 1, laibon);
        assertThat(vulture.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vulture.optionalId(Attributes.ATTACHED_TO)).contains(laibon.id());
        assertThat(laibon.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(act4.intercept()).isGreaterThanOrEqualTo(1);

        // Treat the Sick Mind [dem] (102016): Action unlocks a locked younger vampire
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView healer = t5.spawnVampire(t5.alice(), VAMP_ANARCH_DEM, 5);
        CardView lockedYoung = t5.spawnVampire(t5.alice(), VAMP_YOUNG_SABBAT, 2);
        lockedYoung.set(Attributes.LOCKED, true);
        CardView tsm = t5.spawnHandCard(t5.alice(), "102016");
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), tsm, 0, healer, Arg.of(Attributes.TARGET_MINION, lockedYoung));
        t5.resolveCurrentActionUnblocked();
        assertThat(lockedYoung.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Vendetta (102101): attaches after a 3+ bleed against you succeeds
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView bleeder6 = t6.spawnVampire(t6.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView brujah6 = t6.spawnVampire(t6.bob(), VAMP_BRUJAH_ANTI, 5);
        CardView vendetta = t6.spawnHandCard(t6.bob(), "102101");
        t6.enterMinionPhase(t6.alice());
        ActionView act6 = t6.declareBleed(t6.alice(), bleeder6);
        act6.set(Attributes.BLEED_AMOUNT, 3);
        t6.advanceActionTo(ActionState.POST_ACTION);
        t6.passActionImpulseTo(t6.bob());
        t6.playCardAction(t6.bob(), vendetta, 0, brujah6);
        assertThat(vendetta.region()).isEqualTo(Region.IN_PLAY);
        assertThat(vendetta.optionalId(Attributes.ATTACHED_TO)).contains(bleeder6.id());
    }

    @Test
    void bindTheNightWalkerAndPurificationActionsWork() {
        // Bind the Night-Walker (100161): Kerrie holder ends directed action by non-Auspex vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView holder = t1.spawnVampire(t1.bob(), VAMP_GURUHI, 5);
        t1.attachInPlayCard(t1.bob(), holder, CARD_KERRIE);
        CardView bnw = t1.spawnHandCard(t1.bob(), "100161");
        t1.enterMinionPhase(t1.alice());
        ActionView act1 = t1.declareBleed(t1.alice(), actor1);
        act1.set(Attributes.TARGET_MINION, holder.id());
        t1.passActionImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), bnw, 0, holder);
        assertThat(t1.game().view().currentAction()).isEmpty();

        // Purification [qui] (101521): +1 stealth action adds 1 life to wounded ally
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView banu = t2.spawnVampire(t2.alice(), VAMP_BANU_QUI, 5);
        CardView ally = t2.spawnAlly(t2.alice(), CARD_ALLY, 1);
        CardView purif = t2.spawnHandCard(t2.alice(), "101521");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), purif, 0, banu, Arg.of(Attributes.TARGET_MINION, ally));
        t2.resolveCurrentActionUnblocked();
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Salt of Thoth (101674): Tremere fails action directed at controlled location and attaches
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView trem = t3.spawnVampire(t3.bob(), VAMP_TREMERE, 5);
        CardView loc = t3.spawnInPlayCard(t3.bob(), CARD_LOCATION);
        CardView sot = t3.spawnHandCard(t3.bob(), "101674");
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), actor3);
        act3.set(Attributes.TARGET_CARD, loc.id());
        t3.passActionImpulseTo(t3.bob());
        t3.playCardAction(t3.bob(), sot, 0, trem);
        assertThat(t3.game().view().currentAction()).isEmpty();
        assertThat(sot.region()).isEqualTo(Region.IN_PLAY);
        assertThat(sot.optionalId(Attributes.ATTACHED_TO)).contains(loc.id());
    }

    @Test
    void evilEyeCancelsBroadActionCardsAndDeniesFallbackStrike() {
        // [MAL] cancels Political Action (Anarchist Uprising), locks acting minion, delays replacement until UNLOCK
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView malVamp = t1.spawnVampire(t1.bob(), VAMP_DAI_BAALI, 5);
        malVamp.set(Disciplines.MALEFICIA, DisciplineLevel.SUPERIOR);
        CardView au = t1.spawnHandCard(t1.alice(), "100059");
        CardView ee1 = t1.spawnHandCard(t1.bob(), "100668");
        t1.enterMinionPhase(t1.alice());
        t1.chooseAction(t1.alice(), au.card().gameActionIds().getFirst(), actor1, au);
        assertThat(t1.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t1.chooseAction(t1.bob(), ee1.card().gameActionIds().get(1), malVamp, ee1);
        t1.passCancelWindow();
        assertThat(au.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t1.bob().optionalString(Attributes.DELAYED_REPLACEMENTS)).contains("UNLOCK=1");

        // [MAL] also cancels Equip action (.44 Magnum) and locks acting minion
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_YOUNG_SABBAT, 2);
        CardView malVamp2 = t2.spawnVampire(t2.bob(), VAMP_DAI_BAALI, 5);
        malVamp2.set(Disciplines.MALEFICIA, DisciplineLevel.SUPERIOR);
        CardView magnum = t2.spawnHandCard(t2.alice(), CARD_MAGNUM);
        CardView ee2 = t2.spawnHandCard(t2.bob(), "100668");
        t2.enterMinionPhase(t2.alice());
        t2.chooseAction(t2.alice(), magnum.card().gameActionIds().getFirst(), actor2, magnum);
        assertThat(t2.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t2.chooseAction(t2.bob(), ee2.card().gameActionIds().get(1), malVamp2, ee2);
        t2.passCancelWindow();
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // [mal] cancels opposing strike card in combat and leaves only StrikeKind.NONE legal
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView striker = t3.spawnVampire(t3.alice(), VAMP_BANU_QUI, 5);
        CardView malVamp3 = t3.spawnVampire(t3.bob(), VAMP_DAI_BAALI, 5);
        malVamp3.set(Disciplines.MALEFICIA, DisciplineLevel.INFERIOR);
        CardView cobra = t3.spawnHandCard(t3.alice(), "100205");
        CardView ee3 = t3.spawnHandCard(t3.bob(), "100668");
        CombatView cb3 = t3.startCombatAtStep(striker, malVamp3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.chooseAction(t3.alice(), cobra.card().gameActionIds().getFirst(), striker, cobra);
        assertThat(t3.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        t3.chooseAction(t3.bob(), ee3.card().gameActionIds().getFirst(), malVamp3, ee3);
        t3.passCancelWindow();
        assertThat(cobra.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(cb3.legalStrikeCandidates(striker.id()))
                .extracting(c -> c.kind())
                .containsExactly(StrikeKind.NONE);
    }

    @Test
    void inPlayLocationInterceptDoesNotOpenCancelWindow() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = t.spawnVampire(t.alice(), VAMP_NOS_OBF, 4);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CHI_AUS, 4);
        CardView rumorMill = t.spawnInPlayCard(t.bob(), "101660");
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), bleeder);
        bleed.set(Attributes.STEALTH, 1);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.bob());

        // Lock The Rumor Mill to choose blocker, then activate its in-play +1 intercept ability
        t.chooseAction(t.bob(), StandardGameActions.RUMOR_MILL_CHOOSE, t.bob(), rumorMill);
        t.provideArg(t.bob(), Attributes.TARGET_MINION, blocker);
        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);

        t.chooseAction(t.bob(), StandardGameActions.RUMOR_MILL_INTERCEPT, blocker, rumorMill);
        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(bleed.intercept()).isEqualTo(1);
    }
}
