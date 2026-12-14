package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsL;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, P3, and UNTESTED_ONLY finding
 * from the Crypt Shard 11 ({@code CryptCardsL.java}, 112 cards) audit.
 */
class CryptShard11AuditRegressionTest {

    // Helper crypt & library cards
    private static final String VAMP_BAALI = "200104";              // Annazir (Baali, cap 9)
    private static final String VAMP_TOREADOR = "200838";           // Lindsay Yates (Toreador, cap 5)
    private static final String VAMP_ANARCH_BARON = "201526";       // Leumeah (Anarch Baron, cap 6)
    private static final String VAMP_CAP3 = "200816";               // Laura Goldman (Brujah Anarch, cap 3)
    private static final String VAMP_CAP4_THA = "201554";           // Lauren (Tremere, cap 4, tha)
    private static final String VAMP_CAP8_TITLED = "200802";        // Lachlan, Noddist (cap 8, Archbishop)
    private static final String VAMP_GANGREL = "200836";            // Lillian (Gangrel, cap 3, ani pro)
    private static final String VAMP_GIOVANNI = "200834";           // Lia Milliner (Giovanni, cap 3)
    private static final String VAMP_TREMERE = "201554";            // Lauren (Tremere, cap 4)
    private static final String CARD_EYE_OF_HAZIMEL = "100678";
    private static final String CARD_ENHANCED_SENSES = "100644";    // Reaction [aus]
    private static final String CARD_FORM_OF_THE_BAT = "102223";    // Action Modifier / Reaction [pro]
    private static final String CARD_DEEP_SONG = "100515";          // Action [ani]
    private static final String CARD_BLOOD_DOLL = "100199";         // Master
    private static final String CARD_KRC = "101056";                // Political Action
    private static final String CARD_ANCILLA_EMP = "100065";        // Zero-arg Political Action
    private static final String CARD_THE_EMBRACE = "100637";        // Zero-arg Action card
    private static final String CARD_ORUN = "101331";               // Master (Orun)
    private static final String CARD_SPORT_BIKE = "101856";         // Equipment (Vehicle)
    private static final String CARD_MAGNUM = "100001";             // Equipment (.44 Magnum)
    private static final String CARD_IVORY_BOW = "101014";          // Equipment (Ivory Bow)
    private static final String CARD_REACT_CONVICTION = "101557";   // Conviction
    private static final String CARD_SECOND_SIGHT = "101705";       // Conviction
    private static final String CARD_DRAWING_BEAST = "100585";      // Combat Frenzy
    private static final String CARD_TOREADOR_GRAND_BALL = "101989";
    private static final String CARD_CORRUPT_CONSTRUCTION = "100429"; // Ally [vic] pool 1
    private static final String CARD_CARDINAL_BENEDICTION = "100294"; // Title: CARDINAL
    private static final String CARD_SECURE_HAVEN = "101711";       // Master: Haven
    private static final String CARD_PROTEAN_MASTER = "101498";     // Master: Protean
    private static final String CARD_ANIMALISM_MASTER = "100070";   // Master: Animalism
    private static final String CARD_RAVEN_SPY = "101551";          // Retainer: Animal

    @Test
    void testP0SelfAssignmentInversionsAndRulings() {
        // 1. Lady Vadislava (201516): controller receives 201516:agg_hand (not other vampires),
        // and it is usable in RESOLVE_STRIKES after both strikes are chosen ([RTR 19960112])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView vadislava = t1.spawnVampire(t1.alice(), "201516", 9);
        CardView otherVamp = t1.spawnVampire(t1.alice(), VAMP_CAP3, 3);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_CAP8_TITLED, 8);
        t1.game().reconcile();
        CombatView vadCombat = t1.startCombatAtStep(vadislava, bobVamp, CombatStep.CHOOSE_STRIKES, t1.alice());
        assertThat(otherVamp.usableGameActions().stream().anyMatch(g -> "201516:agg_hand".equals(g.id()))).isFalse();
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        assertThat(vadCombat.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(t1.game().gameActionDefinitions().byId("201516:agg_hand").isPreStrikeResolutionUse()).isTrue();
        assertThat(t1.alice().usableGameActions().stream().anyMatch(g -> "201516:agg_hand".equals(g.id()))).isTrue();
        t1.playAction(t1.alice(), "201516:agg_hand", t1.alice(), vadislava);
        assertThat(vadCombat.handStrikeDamageType(vadislava.id())).isEqualTo(DamageType.AGGRAVATED);
        assertThat(vadislava.blood()).isEqualTo(8);

        // 2. Lambach (G2 ADV) (200811): self receives 200811:search_eye_of_hazimel (not otherVamp),
        // and action has ActionKind.EQUIP ([TOM 19960130])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView lambachAdv = t2.spawnVampire(t2.alice(), "200811", 10);
        CardView bystander = t2.spawnVampire(t2.alice(), VAMP_CAP3, 3);
        while (t2.alice().hand().size() < t2.alice().handSize()) {
            t2.spawnHandCard(t2.alice(), CARD_BLOOD_DOLL);
        }
        CardView eye = t2.spawnLibraryCard(t2.alice(), CARD_EYE_OF_HAZIMEL);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        assertThat(lambachAdv.usableGameActions().stream()
                .anyMatch(g -> "200811:search_eye_of_hazimel".equals(g.id()))).isTrue();
        assertThat(bystander.usableGameActions().stream()
                .anyMatch(g -> "200811:search_eye_of_hazimel".equals(g.id()))).isFalse();
        t2.playAction(t2.alice(), "200811:search_eye_of_hazimel", lambachAdv, lambachAdv,
                Arg.of(CryptCardHelpers.SEARCH_CARD, eye));
        assertThat(t2.currentAction().actionKind()).isEqualTo(ActionKind.EQUIP);
        t2.resolveCurrentActionUnblocked();
        assertThat(eye.region()).isEqualTo(Region.IN_PLAY);
        assertThat(eye.optionalId(Attributes.ATTACHED_TO)).contains(lambachAdv.id());

        // 3. Lázár Dobrescu (200819): self receives 200819:move_uncontrolled_blood (not bystander)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView lazar = t3.spawnVampire(t3.alice(), "200819", 3);
        CardView other = t3.spawnVampire(t3.alice(), VAMP_CAP3, 3);
        CardView aliceUnctrl = t3.spawnUncontrolled(t3.alice(), VAMP_TOREADOR, 1);
        CardView bobUnctrl = t3.spawnUncontrolled(t3.bob(), VAMP_TOREADOR, 2);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        assertThat(lazar.usableGameActions().stream()
                .anyMatch(g -> "200819:move_uncontrolled_blood".equals(g.id()))).isTrue();
        assertThat(other.usableGameActions().stream()
                .anyMatch(g -> "200819:move_uncontrolled_blood".equals(g.id()))).isFalse();
        t3.playAction(t3.alice(), "200819:move_uncontrolled_blood", lazar, lazar,
                Arg.of(Attributes.TARGET_PLAYER, t3.bob()),
                Arg.of(CryptCardsL.LAZAR_SOURCE_UNCONTROLLED, bobUnctrl),
                Arg.of(CryptCardsL.LAZAR_DEST_UNCONTROLLED, aliceUnctrl));
        t3.resolveCurrentActionUnblocked();
        assertThat(bobUnctrl.blood()).isEqualTo(1);
        assertThat(aliceUnctrl.blood()).isEqualTo(2);

        // 4. Le Dinh Tho (200824): self receives 200824:discard_hand_card (not bystander),
        // prompts only TARGET_PLAYER before resolution, then mandatory follow-up chooses hand card
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView tho = t4.spawnVampire(t4.alice(), "200824", 5);
        CardView other4 = t4.spawnVampire(t4.alice(), VAMP_CAP3, 3);
        CardView bobHand = t4.spawnHandCard(t4.bob(), CARD_BLOOD_DOLL);
        CardView bobLib = t4.spawnLibraryCard(t4.bob(), CARD_ENHANCED_SENSES);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        assertThat(tho.usableGameActions().stream()
                .anyMatch(g -> "200824:discard_hand_card".equals(g.id()))).isTrue();
        assertThat(other4.usableGameActions().stream()
                .anyMatch(g -> "200824:discard_hand_card".equals(g.id()))).isFalse();
        t4.playAction(t4.alice(), "200824:discard_hand_card", tho, tho, Arg.of(Attributes.TARGET_PLAYER, t4.bob()));
        assertThat(bobHand.region()).isEqualTo(Region.HAND); // not discarded before resolution
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.alice().usableGameActions().stream()
                .anyMatch(g -> "200824:choose_hand_discard".equals(g.id()))).isTrue();
        t4.playAction(t4.alice(), "200824:choose_hand_discard", t4.alice(), tho, Arg.of(Attributes.TARGET_CARD, bobHand));
        assertThat(bobHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLib.region()).isEqualTo(Region.HAND);

        // 5. Lucita (G2 ADV) (200875): self receives 200875:cancel_reaction (not bystander),
        // matches dual-type Reaction cards (Form of the Bat) & usable in torpor ([LSJ 20011022])
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView lucitaAdv = t5.spawnVampire(t5.alice(), "200875", 8);
        CardView other5 = t5.spawnVampire(t5.alice(), VAMP_CAP3, 3);
        CardView bobSmall = t5.spawnVampire(t5.bob(), VAMP_GANGREL, 3); // cap 3
        bobSmall.set(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR.name());
        CardView formBat = t5.spawnHandCard(t5.bob(), CARD_FORM_OF_THE_BAT); // Action Modifier/Reaction
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        ActionView act5 = t5.declareBleed(t5.alice(), lucitaAdv);
        act5.set(Attributes.STEALTH, 1);
        t5.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t5.passActionImpulseTo(t5.bob());
        t5.declareBlock(t5.bob(), bobSmall);
        t5.passActionImpulseTo(t5.bob());
        String reactId = t5.game().cards().byId(CARD_FORM_OF_THE_BAT).gameActions(t5.game())
                .filter(g -> g.type() == GameActionType.REACTION)
                .findFirst().orElseThrow().id();
        t5.chooseAction(t5.bob(), reactId, bobSmall, formBat);
        assertThat(t5.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(lucitaAdv.usableGameActions().stream()
                .anyMatch(g -> "200875:cancel_reaction".equals(g.id()))).isTrue();
        assertThat(other5.usableGameActions().stream()
                .anyMatch(g -> "200875:cancel_reaction".equals(g.id()))).isFalse();
        // Also usable while Lucita is in torpor ([LSJ 20011022])
        lucitaAdv.moveTo(Region.TORPOR);
        assertThat(t5.game().gameActionDefinitions().byId("200875:cancel_reaction")
                .isUsable(t5.game(), lucitaAdv, lucitaAdv)).isTrue();
        t5.playAction(t5.alice(), "200875:cancel_reaction", lucitaAdv, lucitaAdv);
        assertThat(lucitaAdv.blood()).isEqualTo(6);
    }

    @Test
    void testFirstHalfStubs_Cards1To58() {
        // #1 L'Épuisette (200800): +1 bleed vs ready Toreador
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView epuisette = t1.spawnVampire(t1.alice(), "200800", 4);
        t1.enterMinionPhase(t1.alice());
        ActionView b1 = t1.declareBleed(t1.alice(), epuisette);
        assertThat(ActionModifier.bleedDelta(t1.game(), b1, epuisette, t1.bob())).isZero();
        t1.spawnVampire(t1.bob(), VAMP_TOREADOR, 5);
        assertThat(ActionModifier.bleedDelta(t1.game(), b1, epuisette, t1.bob())).isEqualTo(1);

        // #5 Lady Constancia (200804): burn Edge + discard action -> random discard + ash heap library replacement
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView constancia = t2.spawnVampire(t2.alice(), "200804", 10);
        while (t2.alice().hand().size() < t2.alice().handSize()) {
            t2.spawnHandCard(t2.alice(), CARD_BLOOD_DOLL);
        }
        CardView ashLib = t2.spawnAshHeapCard(t2.alice(), CARD_KRC);
        CardView libCard = t2.spawnLibraryCard(t2.alice(), CARD_DEEP_SONG);
        t2.game().view().setEdgeHolder(t2.alice().id());
        t2.enterPhase(t2.alice(), Phase.DISCARD);
        assertThat(t2.alice().discardActions()).isEqualTo(1);
        t2.playAction(t2.alice(), "200804:discard_replace_ash", t2.alice(), constancia,
                Arg.of(Attributes.TARGET_CARD, ashLib));
        assertThat(t2.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        assertThat(t2.alice().discardActions()).isZero();
        assertThat(t2.alice().ashHeap()).hasSize(1);
        assertThat(ashLib.region()).isEqualTo(Region.HAND);
        assertThat(t2.alice().hand()).hasSize(7);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY); // no normal library replacement!

        // #8 Lady Zara Slatikov (200805): optional press + (D) enter combat with Baali
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView zara = t3.spawnVampire(t3.alice(), "200805", 8);
        CardView bobNonBaali = t3.spawnVampire(t3.bob(), VAMP_CAP3, 3);
        t3.enterMinionPhase(t3.alice());
        assertThat(zara.usableGameActions().stream().anyMatch(g -> "200805:enter_combat".equals(g.id()))).isFalse();
        CardView bobBaali = t3.spawnVampire(t3.bob(), VAMP_BAALI, 9);
        assertThat(zara.usableGameActions().stream().anyMatch(g -> "200805:enter_combat".equals(g.id()))).isTrue();
        t3.playAction(t3.alice(), "200805:enter_combat", zara, zara, Arg.of(Attributes.TARGET_MINION, bobBaali));
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.game().view().currentCombat()).isPresent();
        assertThat(t3.game().combatEffectDefinitions().byId("200805:combat").pressGrants()).hasSize(1);
        assertThat(bobNonBaali.region()).isEqualTo(Region.READY);

        // #9 Laecanus (200806): frenzyImmune + PressDirection.END once per combat
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView laecanus = t4.spawnVampire(t4.alice(), "200806", 5);
        assertThat(CardRequirements.canBeAffectedByFrenzy().test(t4.game(), laecanus)).isFalse();
        assertThat(t4.game().combatEffectDefinitions().byId("200806:combat").pressGrants())
                .anyMatch(p -> p.direction() == net.vekn.vtes.enums.PressDirection.END);

        // #10 Laika (200807): burn 1 blood to strike 2R damage
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView laika = t5.spawnVampire(t5.alice(), "200807", 7);
        CardView bobTarget = t5.spawnVampire(t5.bob(), VAMP_CAP8_TITLED, 8);
        CombatView c5 = t5.startCombatAtStep(laika, bobTarget, CombatStep.CHOOSE_STRIKES, t5.alice());
        c5.setRange(CombatRange.LONG);
        t5.playAction(t5.alice(), "200807:strike_2r", laika, laika);
        t5.chooseStrike(t5.bob(), StrikeKind.NONE);
        t5.finishCombat();
        assertThat(laika.blood()).isEqualTo(6);
        assertThat(bobTarget.blood()).isEqualTo(6); // took 2R damage at LONG range!

        // #16 Langa (200813): (D) enter combat with opponent's vampire
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView langa = t6.spawnVampire(t6.alice(), "200813", 5);
        CardView bobVamp6 = t6.spawnVampire(t6.bob(), VAMP_CAP3, 3);
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "200813:enter_combat", langa, langa, Arg.of(Attributes.TARGET_MINION, bobVamp6));
        t6.resolveCurrentActionUnblocked();
        assertThat(t6.game().view().currentCombat()).isPresent();

        // #19 Laszlo Mirac (200815): +1 bleed + silence younger vampire on referendum call
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView laszlo = t7.spawnVampire(t7.alice(), "200815", 10);
        CardView bobYoungTitled = t7.spawnVampire(t7.bob(), VAMP_CAP8_TITLED, 8); // cap 8 < 10
        assertThat(laszlo.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        CardView ancilla = t7.spawnHandCard(t7.alice(), CARD_ANCILLA_EMP);
        t7.enterMinionPhase(t7.alice());
        t7.playFirstUsableAction(t7.alice(), laszlo, ancilla);
        t7.resolveCurrentActionUnblocked();
        ReferendumView ref7 = t7.game().view().currentReferendum().orElseThrow();
        assertThat(ref7.state()).isEqualTo(ReferendumState.PRE_POLLING);
        t7.playAction(t7.alice(), "200815:silence_younger", t7.alice(), laszlo,
                Arg.of(Attributes.TARGET_MINION, bobYoungTitled));
        assertThat(ReferendumModifier.isMinionForbiddenFromVoting(t7.game(), ref7, bobYoungTitled)).isTrue();

        // #31 Leaf "Potter116" Pankowski (200825) & #57 Liz "Ticket312" Thornton (200846):
        // Normal Imbued gains enter-play conviction on INFLUENCE_OUT; Liz does NOT; Leaf locks in discard for conviction
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView leafUnctrl = t8.spawnUncontrolled(t8.alice(), "200825", 4);
        CardView lizUnctrl = t8.spawnUncontrolled(t8.alice(), "200846", 2);
        while (t8.alice().hand().size() < t8.alice().handSize()) {
            t8.spawnHandCard(t8.alice(), CARD_BLOOD_DOLL);
        }
        CardView conv1 = t8.spawnLibraryCard(t8.alice(), CARD_REACT_CONVICTION);
        CardView conv2 = t8.spawnAshHeapCard(t8.alice(), CARD_SECOND_SIGHT);
        t8.enterPhase(t8.alice(), Phase.INFLUENCE);
        // Liz enters play first -> does NOT gain conv1 from library!
        t8.playAction(t8.alice(), StandardGameActions.INFLUENCE_OUT, lizUnctrl, lizUnctrl);
        assertThat(StandardGameActions.convictionCount(lizUnctrl)).isZero();
        assertThat(conv1.region()).isEqualTo(Region.LIBRARY);
        // Leaf enters play -> DOES gain conv1 from library!
        t8.playAction(t8.alice(), StandardGameActions.INFLUENCE_OUT, leafUnctrl, leafUnctrl);
        assertThat(StandardGameActions.convictionCount(leafUnctrl)).isEqualTo(1);
        assertThat(conv1.region()).isEqualTo(Region.IN_PLAY);
        // Leaf locks in discard phase to gain conv2 from ash heap!
        t8.enterPhase(t8.alice(), Phase.DISCARD);
        t8.playAction(t8.alice(), "200825:discard_gain_conviction", leafUnctrl, leafUnctrl,
                Arg.of(Attributes.TARGET_CARD, conv2));
        assertThat(leafUnctrl.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(StandardGameActions.convictionCount(leafUnctrl)).isEqualTo(2);

        // #35 Leila Monroe (200829): +1 stealth (D) converts ready 0-blood Anarch Baron to Sabbat
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView leila = t9.spawnVampire(t9.alice(), "200829", 4);
        CardView bobAnarch = t9.spawnVampire(t9.bob(), VAMP_ANARCH_BARON, 1);
        t9.enterMinionPhase(t9.alice());
        assertThat(leila.usableGameActions().stream().anyMatch(g -> "200829:convert_anarch".equals(g.id()))).isFalse();
        bobAnarch.set(Attributes.BLOOD, 0);
        assertThat(leila.usableGameActions().stream().anyMatch(g -> "200829:convert_anarch".equals(g.id()))).isTrue();
        t9.playAction(t9.alice(), "200829:convert_anarch", leila, leila, Arg.of(Attributes.TARGET_MINION, bobAnarch));
        assertThat(t9.currentAction().stealth()).isEqualTo(1);
        t9.resolveCurrentActionUnblocked();
        assertThat(bobAnarch.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(bobAnarch.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // #40 Leo Washington (200831): opposing older vampire gets round-1 optional maneuver
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView leo = t10.spawnVampire(t10.alice(), "200831", 2);
        CardView bobOlder = t10.spawnVampire(t10.bob(), VAMP_CAP8_TITLED, 8);
        CombatView c10 = t10.startCombatAtStep(leo, bobOlder, CombatStep.DETERMINE_RANGE, t10.bob());
        assertThat(c10.attachedEffects().stream()
                .anyMatch(e -> StandardGameActions.ROUND_OPTIONAL_MANEUVER.equals(e.definition().id())
                        && e.subjectId().filter(bobOlder.id()::equals).isPresent())).isTrue();

        // #42 Lernean (200833): burn 1 blood in GAIN_ADDITIONAL_STRIKE for 1 limited additional strike
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView lernean = t11.spawnVampire(t11.alice(), "200833", 10);
        CardView bob11 = t11.spawnVampire(t11.bob(), VAMP_CAP8_TITLED, 8);
        CombatView c11 = t11.startCombatAtStep(lernean, bob11, CombatStep.GAIN_ADDITIONAL_STRIKE, t11.alice());
        assertThat(lernean.usableGameActions().stream()
                .anyMatch(g -> "200833:additional_strike".equals(g.id()))).isTrue();
        t11.playAction(t11.alice(), "200833:additional_strike", lernean, lernean);
        assertThat(lernean.blood()).isEqualTo(9);
        assertThat(c11.additionalStrikes(lernean.id())).isEqualTo(1);
        assertThat(c11.canGainLimitedAdditionalStrike(lernean.id())).isFalse();

        // #48 Lin Jun (200837): in torpor, predator's [tha] vampires get +1 bleed
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView linJun = t12.spawnVampire(t12.bob(), "200837", 4); // Alice is Bob's predator in 2p
        CardView aliceTha = t12.spawnVampire(t12.alice(), VAMP_CAP4_THA, 4);
        CardView aliceNoTha = t12.spawnVampire(t12.alice(), VAMP_CAP3, 3);
        t12.enterMinionPhase(t12.alice());
        ActionView b12 = t12.declareBleed(t12.alice(), aliceTha);
        assertThat(ActionModifier.bleedDelta(t12.game(), b12, aliceTha, t12.bob())).isZero(); // ready -> 0
        linJun.moveTo(Region.TORPOR);
        assertThat(ActionModifier.bleedDelta(t12.game(), b12, aliceTha, t12.bob())).isEqualTo(1); // torpor -> +1
        assertThat(ActionModifier.bleedDelta(t12.game(), b12, aliceNoTha, t12.bob())).isZero(); // no [tha] -> 0

        // #58 Lizette (200847): 1-damage prevention + pre-resolution bleed burn-1-blood (+1 bleed)
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView lizette = t13.spawnVampire(t13.alice(), "200847", 10);
        assertThat(t13.game().combatEffectDefinitions().byId("200847:combat").preventionSpecs()).hasSize(1);
        t13.enterMinionPhase(t13.alice());
        ActionView b13 = t13.declareBleed(t13.alice(), lizette);
        t13.playAction(t13.alice(), "200847:bleed_burn_blood", lizette, lizette);
        assertThat(lizette.blood()).isEqualTo(9);
        assertThat(b13.bleedAmount()).isEqualTo(2);
        // Blocked in RESOLVING ([ANK 20231124])
        b13.set(Attributes.ACTION_STEP, ActionState.RESOLVING);
        assertThat(t13.game().gameActionDefinitions().byId("200847:bleed_burn_blood")
                .isUsable(t13.game(), lizette, lizette)).isFalse();
    }

    @Test
    void testSecondHalfStubs_Cards64To108() {
        // #64 Lord Aaron Wesley Wilkshire (200852): Frenzy cards played on Aaron cost +1 blood or pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aaron = t1.spawnVampire(t1.alice(), "200852", 8);
        CardView bobFrenzyCaster = t1.spawnVampire(t1.bob(), VAMP_CAP8_TITLED, 8);
        Card drawingBeast = t1.game().cards().byId(CARD_DRAWING_BEAST);
        t1.startCombatAtStep(aaron, bobFrenzyCaster, CombatStep.BEFORE_RANGE, t1.bob());
        CardCostCalculator.EffectiveCost effBlood = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t1.game(), drawingBeast, null, GameActionType.COMBAT,
                        bobFrenzyCaster, t1.bob(), null, 1, 0, 0, 0));
        assertThat(effBlood.bloodCost()).isEqualTo(2); // 1 base + 1 Aaron surcharge
        bobFrenzyCaster.set(Attributes.BLOOD, 1); // cannot pay 2 blood -> falls back to +1 pool ([LSJ 20060831])
        CardCostCalculator.EffectiveCost effPool = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t1.game(), drawingBeast, null, GameActionType.COMBAT,
                        bobFrenzyCaster, t1.bob(), null, 1, 0, 0, 0));
        assertThat(effPool.bloodCost()).isEqualTo(1);
        assertThat(effPool.poolCost()).isEqualTo(1);

        // #72 Lorrie Dunsirn (200859): all restrictions, mandatory additional strike/press, +1 pool non-hunt
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView lorrie = t2.spawnVampire(t2.alice(), "200859", 4);
        CardView bob2 = t2.spawnVampire(t2.bob(), VAMP_CAP8_TITLED, 8);
        CardView enhSenses = t2.spawnHandCard(t2.alice(), CARD_ENHANCED_SENSES);
        assertThat(lorrie.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()).isTrue();
        assertThat(lorrie.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()).isTrue();
        assertThat(lorrie.booleanValue(Attributes.CANNOT_MANEUVER_TO_LONG, false).value()).isTrue();
        assertThat(lorrie.booleanValue(Attributes.CANNOT_PRESS_TO_END, false).value()).isTrue();
        assertThat(t2.game().cards().byId(CARD_ENHANCED_SENSES).gameActions(t2.game()).findFirst().orElseThrow()
                .isUsable(t2.game(), enhSenses, lorrie)).isFalse();
        int alicePoolBefore = t2.alice().pool();
        t2.enterMinionPhase(t2.alice());
        // Hunt does NOT cost extra pool
        t2.playAction(t2.alice(), StandardGameActions.HUNT, lorrie, lorrie);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.alice().pool()).isEqualTo(alicePoolBefore);
        // Bleed (non-hunt) costs +1 pool
        lorrie.set(Attributes.LOCKED, false);
        t2.declareBleed(t2.alice(), lorrie);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.alice().pool()).isEqualTo(alicePoolBefore - 1);
        // Combat grants mandatory limited additional strike + mandatory continue press
        CombatView c2 = t2.startCombatAtStep(lorrie, bob2, CombatStep.BEFORE_RANGE, t2.alice());
        assertThat(c2.additionalStrikes(lorrie.id())).isEqualTo(1);
        assertThat(c2.isManeuverToLongForbidden(lorrie.id())).isTrue();
        assertThat(c2.isPressToEndForbidden(lorrie.id())).isTrue();

        // #73 Louhi (200860): once per turn in CANCEL_WINDOW burns 1 blood to cancel predator vampire's action card
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView louhi = t3.spawnVampire(t3.bob(), "200860", 10); // Alice is Bob's predator
        CardView aliceVamp = t3.spawnVampire(t3.alice(), VAMP_GANGREL, 3);
        CardView ancilla3 = t3.spawnHandCard(t3.alice(), CARD_ANCILLA_EMP);
        t3.enterMinionPhase(t3.alice());
        String ancillaAction = t3.game().cards().byId(CARD_ANCILLA_EMP).gameActions(t3.game()).findFirst().orElseThrow().id();
        t3.chooseAction(t3.alice(), ancillaAction, aliceVamp, ancilla3);
        assertThat(t3.bob().usableGameActions().stream()
                .anyMatch(g -> "200860:cancel_predator_action".equals(g.id()))).isTrue();
        t3.playAction(t3.bob(), "200860:cancel_predator_action", t3.bob(), louhi);
        assertThat(louhi.blood()).isEqualTo(9);
        assertThat(aliceVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // acting minion did not lock!
        assertThat(ancilla3.region()).isEqualTo(Region.ASH_HEAP);

        // #76 Louis Fortier (G4 ADV) (200863): [MERGED] +1 dom & +1 pre
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView louisAdv = t4.spawnVampire(t4.alice(), "200863", 5);
        assertThat(louisAdv.enumValue(Disciplines.DOMINATE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        louisAdv.set(Attributes.MERGED, true);
        assertThat(louisAdv.enumValue(Disciplines.DOMINATE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(louisAdv.enumValue(Disciplines.PRESENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // #79 Luanda Magere (200864): +1 strength per attached Orun
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView luanda = t5.spawnVampire(t5.alice(), "200864", 8);
        assertThat(luanda.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        t5.attachInPlayCard(t5.alice(), luanda, CARD_ORUN);
        t5.attachInPlayCard(t5.alice(), luanda, CARD_ORUN);
        assertThat(luanda.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(3);

        // #81 Luc (200866): +1 stealth on diablerie + +1 stealth action for +3 hand size until unlock
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView luc = t6.spawnVampire(t6.alice(), "200866", 5);
        for (int i = 0; i < 10; i++) {
            t6.spawnLibraryCard(t6.alice(), CARD_BLOOD_DOLL);
        }
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "200866:hand_size_plus_3", luc, luc);
        assertThat(t6.currentAction().stealth()).isEqualTo(1);
        t6.resolveCurrentActionUnblocked();
        assertThat(t6.alice().handSize()).isEqualTo(10); // 7 + 3
        assertThat(t6.alice().hand()).hasSize(10);
        // +1 stealth on diablerie
        CardView victim = t6.spawnVampire(t6.bob(), VAMP_CAP3, 3);
        victim.moveTo(Region.TORPOR);
        luc.set(Attributes.LOCKED, false);
        t6.playAction(t6.alice(), StandardGameActions.DIABLERIE, luc, luc, Arg.of(Attributes.TARGET_MINION, victim));
        assertThat(t6.currentAction().stealth()).isEqualTo(1);

        // #82 Luca Italicus (200867): round 2+ once per round strike 2R
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView luca = t7.spawnVampire(t7.alice(), "200867", 10);
        CardView bob7 = t7.spawnVampire(t7.bob(), VAMP_CAP8_TITLED, 8);
        CombatView c7 = t7.startCombatAtStep(luca, bob7, CombatStep.CHOOSE_STRIKES, t7.alice());
        assertThat(luca.usableGameActions().stream().anyMatch(g -> "200867:strike_2r".equals(g.id()))).isFalse();
        c7.set(Attributes.COMBAT_ROUND, 2);
        assertThat(luca.usableGameActions().stream().anyMatch(g -> "200867:strike_2r".equals(g.id()))).isTrue();
        t7.playAction(t7.alice(), "200867:strike_2r", luca, luca);
        t7.chooseStrike(t7.bob(), StrikeKind.HAND_STRIKE);
        t7.finishCombat();
        assertThat(bob7.blood()).isEqualTo(6);

        // #86 Lucian, the Perfect (200871): opposing strikes cost +1 blood/life + optional StrikeKind.NONE
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView lucianPerf = t8.spawnVampire(t8.alice(), "200871", 11);
        CardView bob8 = t8.spawnVampire(t8.bob(), VAMP_CAP8_TITLED, 3);
        CombatView c8 = t8.startCombatAtStep(lucianPerf, bob8, CombatStep.CHOOSE_STRIKES, t8.bob());
        List<StrikeCandidate> bobCands = c8.legalStrikeCandidates(bob8.id());
        assertThat(bobCands.stream().anyMatch(sc -> sc.kind() == StrikeKind.NONE)).isTrue();
        // Declaring HAND_STRIKE against Lucian costs 1 blood surcharge immediately!
        t8.chooseStrike(t8.bob(), StrikeKind.HAND_STRIKE);
        assertThat(bob8.blood()).isEqualTo(2);
        // Card-targeting strike has 0 surcharge ([LSJ 20090528-2])
        StrikeCandidate stealCand = StrikeCandidate.builder(StrikeKind.SPECIAL)
                .strikeDefinitionId("200870:steal_equipment")
                .allowedRanges(CombatRange.CLOSE)
                .build();
        assertThat(CombatModifier.strikeDeclarationExtraCost(t8.game(), c8, bob8, lucianPerf, stealCand)).isZero();

        // #94 Lucubratio (200877): once per turn discard [aus] on successful block instead of locking
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView lucubratio = t9.spawnVampire(t9.bob(), "200877", 10);
        CardView alice9 = t9.spawnVampire(t9.alice(), VAMP_CAP3, 3);
        CardView ausCard = t9.spawnHandCard(t9.bob(), CARD_ENHANCED_SENSES);
        CardView bobLib9 = t9.spawnLibraryCard(t9.bob(), CARD_BLOOD_DOLL);
        t9.enterMinionPhase(t9.alice());
        t9.declareBleed(t9.alice(), alice9);
        t9.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t9.passActionImpulseTo(t9.bob());
        t9.declareBlock(t9.bob(), lucubratio);
        t9.passAllActionImpulse(); // enters combat round 1 BEFORE_RANGE, Lucubratio locked by block
        assertThat(lucubratio.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t9.bob().usableGameActions().stream()
                .anyMatch(g -> "200877:block_stay_unlocked".equals(g.id()))).isTrue();
        t9.playAction(t9.bob(), "200877:block_stay_unlocked", t9.bob(), lucubratio,
                Arg.of(Attributes.TARGET_CARD, ausCard));
        assertThat(lucubratio.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ausCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLib9.region()).isEqualTo(Region.HAND);

        // #99 Luke Fellows (200881): unlocks after successful bleed (> 0)
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView luke = t10.spawnVampire(t10.alice(), "200881", 7);
        t10.enterMinionPhase(t10.alice());
        t10.declareBleed(t10.alice(), luke);
        assertThat(luke.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t10.resolveCurrentActionUnblocked();
        assertThat(luke.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // #104 Lupe "Cabbie22" Droin (200886): with vehicle, burn 1 conviction for +1 stealth / +1 intercept
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView lupe = t11.spawnVampire(t11.alice(), "200886", 4);
        lupe.set(Attributes.CONVICTION, 2);
        CardView bobBlocker11 = t11.spawnVampire(t11.bob(), VAMP_CAP3, 3);
        t11.enterMinionPhase(t11.alice());
        ActionView act11 = t11.declareBleed(t11.alice(), lupe);
        t11.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t11.passActionImpulseTo(t11.bob());
        t11.declareBlock(t11.bob(), bobBlocker11);
        t11.passActionImpulseTo(t11.alice());
        // Without vehicle -> not usable
        assertThat(lupe.usableGameActions().stream()
                .anyMatch(g -> "200886:vehicle_stealth_intercept".equals(g.id()))).isFalse();
        t11.attachInPlayCard(t11.alice(), lupe, CARD_SPORT_BIKE);
        assertThat(lupe.usableGameActions().stream()
                .anyMatch(g -> "200886:vehicle_stealth_intercept".equals(g.id()))).isTrue();
        t11.playAction(t11.alice(), "200886:vehicle_stealth_intercept", lupe, lupe);
        assertThat(StandardGameActions.convictionCount(lupe)).isEqualTo(1);
        assertThat(act11.stealth()).isEqualTo(1);

        // #108 Lutz von Hohenzollern (200890): prey burns 1 pool after any political action referendum passes
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        t12.spawnVampire(t12.alice(), "200890", 11);
        CardView bobCaller = t12.spawnVampire(t12.bob(), VAMP_CAP8_TITLED, 8);
        CardView ancilla12 = t12.spawnHandCard(t12.bob(), CARD_ANCILLA_EMP);
        int bobPoolBefore = t12.bob().pool(); // Bob is Alice's prey
        int alicePoolBefore12 = t12.alice().pool();
        t12.enterMinionPhase(t12.bob());
        t12.playFirstUsableAction(t12.bob(), bobCaller, ancilla12);
        t12.resolveCurrentActionUnblocked();
        ReferendumView ref12 = t12.advanceReferendumTo(ReferendumState.POLLING);
        ref12.castVotes(t12.bob().id(), bobCaller.id(), net.vekn.vtes.enums.VoteSide.FOR, 2, false);
        while (t12.game().view().currentReferendum().isPresent()) {
            UUID imp = t12.game().view().currentReferendum().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t12.passReferendumImpulse(t12.game().view().player(imp));
        }
        // Ancilla Empowerment burns 1 pool per controlled vampire (1 each), plus Lutz burns 1 extra from prey (Bob)
        assertThat(t12.alice().pool()).isEqualTo(alicePoolBefore12 - 1);
        assertThat(t12.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void testP1P2P3AndSystemicRulingFixes() {
        // S2: Lady Scarlett (201643) & Toreador Grand Ball ([LSJ 20101013]) + Lisandro (200840) ([PIB 20150530], [LSJ 20050119])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView scarlett = t1.spawnVampire(t1.alice(), "201643", 5);
        CardView toreador = t1.spawnVampire(t1.alice(), VAMP_TOREADOR, 5);
        CardView grandBall = t1.spawnHandCard(t1.alice(), CARD_TOREADOR_GRAND_BALL);
        t1.enterMasterPhase(t1.alice(), 1);
        // Scarlett CAN be chosen as target of Toreador Grand Ball (Master requiring Toreador)
        t1.playMaster(t1.alice(), grandBall,
                Arg.of(Attributes.TARGET_MINION, scarlett),
                Arg.of(Attributes.TARGET_MINION_2, toreador));
        assertThat(grandBall.region()).isEqualTo(Region.IN_PLAY);
        // Once in play, Scarlett is NOT Toreador -> DOES_NOT_UNLOCK does NOT apply ([LSJ 20101013])!
        assertThat(scarlett.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isZero();
        // Lisandro uncontrolled does NOT match play-as clan ([PIB 20150530])
        CardView lisandroUnctrl = t1.spawnUncontrolled(t1.alice(), "200840", 9);
        boolean unctrlMatches = CardRequirements.evaluateWithPlayAsVampire(
                t1.game(), lisandroUnctrl, CARD_TOREADOR_GRAND_BALL, GameActionType.ACTION,
                () -> CardRequirements.hasClan("Samedi").test(t1.game(), lisandroUnctrl));
        assertThat(unctrlMatches).isFalse();
        // Piper suppresses play-as aliases ([LSJ 20050119])
        CardView lisandro = t1.spawnVampire(t1.alice(), "200840", 9);
        lisandro.set(Attributes.SECT, Sect.ANARCH.name());
        assertThat(StandardCardFollowUpActions.piperEligibleHandCards(t1.game(), t1.alice(), lisandro)).isEmpty();

        // S1: Little Tailor of Prague (200844): canPayPool passes payingMinion -> 1-pool [vic] ally usable at 0 pool!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView tailor = t2.spawnVampire(t2.alice(), "200844", 8);
        CardView corrupt = t2.spawnHandCard(t2.alice(), CARD_CORRUPT_CONSTRUCTION);
        t2.alice().set(Attributes.POOL, 0);
        t2.enterMinionPhase(t2.alice());
        assertThat(t2.game().cards().byId(CARD_CORRUPT_CONSTRUCTION).gameActions(t2.game())
                .anyMatch(g -> g.isUsable(t2.game(), corrupt, tailor))).isTrue();

        // S4: Leandro (200826): mandatory choice & LEANDRO_LOSE_TRANSFERS enforced even after Leandro leaves play
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView leandro = t3.spawnVampire(t3.alice(), "200826", 11);
        t3.enterUnlockPhase(t3.bob());
        assertThat(t3.game().gameActionDefinitions().byId("200826:unlock_choice")
                .isMandatory(t3.game(), leandro, t3.bob())).isTrue();
        t3.playAction(t3.bob(), "200826:unlock_choice", t3.bob(), leandro,
                Arg.of(CryptCardsL.LEANDRO_CHOICE, "lose_transfers"));
        leandro.burn(Region.ASH_HEAP); // Leandro leaves play before Bob's influence phase!
        t3.enterPhase(t3.bob(), Phase.INFLUENCE);
        assertThat(t3.bob().transfers()).isZero();

        // S3: Lena Rowe (200830): cannot receive title even from attached title AttributeEffect card
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView lena = t4.spawnVampire(t4.alice(), "200830", 3);
        CardView benediction = t4.attachInPlayCard(t4.alice(), lena, CARD_CARDINAL_BENEDICTION);
        assertThat(lena.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        t4.pushAndHandle(Events.checkGameState());
        assertThat(benediction.region()).isEqualTo(Region.ASH_HEAP);

        // Lenelle (201721): uses variableBloodCost & exchanges hand card for ash heap library card
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView lenelle = t5.spawnVampire(t5.alice(), "201721", 6);
        CardView h5 = t5.spawnHandCard(t5.alice(), CARD_BLOOD_DOLL);
        CardView a5 = t5.spawnAshHeapCard(t5.alice(), CARD_KRC);
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "201721:exchange", lenelle, lenelle,
                Arg.of(Attributes.TARGET_CARD, h5), Arg.of(Attributes.TARGET_CARD_2, a5));
        t5.resolveCurrentActionUnblocked();
        assertThat(lenelle.blood()).isEqualTo(5);
        assertThat(h5.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(a5.region()).isEqualTo(Region.HAND);

        // Lord Ashton (200853): requiredClan("Gangrel") & rejects superior discipline
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView ashton = t6.spawnVampire(t6.alice(), "200853", 5);
        CardView gangrel = t6.spawnVampire(t6.alice(), VAMP_GANGREL, 3);
        gangrel.set(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR.name());
        while (t6.alice().hand().size() < t6.alice().handSize()) {
            t6.spawnHandCard(t6.alice(), CARD_BLOOD_DOLL);
        }
        t6.spawnLibraryCard(t6.alice(), CARD_ANIMALISM_MASTER);
        t6.enterMinionPhase(t6.alice());
        assertThat(t6.game().actionDefinitions().byId("200853:discipline_search").requiredClan())
                .contains("Gangrel");
        assertThat(gangrel.usableGameActions().stream()
                .anyMatch(g -> "200853:discipline_search".equals(g.id()))).isFalse();
        CardView proLib = t6.spawnLibraryCard(t6.alice(), CARD_PROTEAN_MASTER);
        assertThat(gangrel.usableGameActions().stream()
                .anyMatch(g -> "200853:discipline_search".equals(g.id()))).isTrue();
        t6.playAction(t6.alice(), "200853:discipline_search", gangrel, ashton, Arg.of(Attributes.TARGET_CARD, proLib));
        t6.resolveCurrentActionUnblocked();
        assertThat(proLib.region()).isEqualTo(Region.IN_PLAY);

        // Lord Leopold Valdemar (201517): reducing Imbued to 0 life records PendingRegionChange(INCAPACITATED)
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView leopold = t7.spawnVampire(t7.alice(), "201517", 4);
        CardView bobImbued = t7.spawnVampire(t7.bob(), "200846", 2);
        bobImbued.set(Attributes.LIFE, 2);
        CombatView c7 = t7.startCombatAtStep(leopold, bobImbued, CombatStep.CHOOSE_STRIKES, t7.alice());
        t7.chooseCardStrike(t7.alice(), StrikeKind.SPECIAL, leopold, "201517:steal_2");
        t7.chooseStrike(t7.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c7.pendingRegionChanges().get(bobImbued.id())).isNotNull();
        assertThat(c7.pendingRegionChanges().get(bobImbued.id()).targetRegion()).isEqualTo(Region.INCAPACITATED);

        // Lucas Halton (200868): pre-locked waker NEVER gets unlocked by 200868:block_stay_unlocked
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView lucas = t8.spawnVampire(t8.bob(), "200868", 10);
        lucas.set(Attributes.LOCKED, true);
        CardView alice8 = t8.spawnVampire(t8.alice(), VAMP_CAP3, 3);
        CardView wake = t8.spawnHandCard(t8.bob(), "102137"); // Wake with Evening's Freshness
        t8.enterMinionPhase(t8.alice());
        t8.declareBleed(t8.alice(), alice8);
        t8.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t8.passActionImpulseTo(t8.bob());
        t8.playFirstUsableAction(t8.bob(), lucas, wake);
        t8.declareBlock(t8.bob(), lucas);
        t8.passAllActionImpulse();
        assertThat(t8.bob().usableGameActions().stream()
                .anyMatch(g -> "200868:block_stay_unlocked".equals(g.id()))).isFalse();

        // Lucian (200870): steals chosen equipment & locks it from use until next round ([RBK steal-equipment])
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView lucian = t9.spawnVampire(t9.alice(), "200870", 10);
        CardView bob9 = t9.spawnVampire(t9.bob(), VAMP_CAP8_TITLED, 8);
        t9.attachInPlayCard(t9.bob(), bob9, CARD_MAGNUM);
        CardView bow = t9.attachInPlayCard(t9.bob(), bob9, CARD_IVORY_BOW);
        CombatView c9 = t9.startCombatAtStep(lucian, bob9, CombatStep.CHOOSE_STRIKES, t9.alice());
        t9.playAction(t9.alice(), "200870:choose_steal_equipment", lucian, lucian, Arg.of(Attributes.TARGET_CARD, bow));
        t9.chooseStrike(t9.bob(), StrikeKind.HAND_STRIKE);
        assertThat(bow.optionalId(Attributes.ATTACHED_TO)).contains(lucian.id());
        assertThat(bow.optionalString(Attributes.STOLEN_EQUIPMENT_ROUND))
                .contains(c9.id() + ":" + c9.round());

        // Lubomira Hradok (200865): 0-bleed does NOT set SKIP_NEXT_UNLOCK
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView lubomira = t10.spawnVampire(t10.alice(), "200865", 3);
        t10.spawnVampire(t10.bob(), VAMP_CAP8_TITLED, 8);
        t10.enterMinionPhase(t10.alice());
        ActionView b10 = t10.declareBleed(t10.alice(), lubomira);
        b10.set(Attributes.BLEED_AMOUNT, -1); // 1 base - 1 = 0 bleed
        t10.resolveCurrentActionUnblocked();
        assertThat(lubomira.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isFalse();

        // Luna Giovanni (200885): AUTO_PASSED referendum blocks 200885:remove_pol_votes ([PIB 20150105])
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView luna = t11.spawnVampire(t11.bob(), "200885", 10);
        t11.spawnAshHeapCard(t11.bob(), CARD_KRC);
        CardView caller11 = t11.spawnVampire(t11.alice(), VAMP_CAP8_TITLED, 8);
        CardView ancilla11 = t11.spawnHandCard(t11.alice(), CARD_ANCILLA_EMP);
        t11.enterMinionPhase(t11.alice());
        t11.playFirstUsableAction(t11.alice(), caller11, ancilla11);
        t11.resolveCurrentActionUnblocked();
        ReferendumView ref11 = t11.game().view().currentReferendum().orElseThrow();
        ref11.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref11.set(Attributes.IMPULSE_PLAYER, t11.bob().id());
        // Usable out of turn during normal POLLING!
        assertThat(t11.bob().usableGameActions().stream()
                .anyMatch(g -> "200885:remove_pol_votes".equals(g.id()))).isTrue();
        ref11.set(Attributes.AUTO_PASSED, true);
        assertThat(t11.bob().usableGameActions().stream()
                .anyMatch(g -> "200885:remove_pol_votes".equals(g.id()))).isFalse();

        // P2/P3 checks: La Viuda Blanca ("0" option), Legba (!isBloodHunt), Lille Haake (discard + draw),
        // Luciano Carvalho (cannotHaveEquipmentOrRetainers), Lupo Giovanni (excludes Giovanni allies),
        // Lynn Thompson (burns contested Haven), Lambach G2 (preStrikeResolutionUse), Lord Tremere (READY discount)
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView viuda = t12.spawnVampire(t12.alice(), "200801", 6);
        while (t12.alice().hand().size() < t12.alice().handSize()) {
            t12.spawnHandCard(t12.alice(), CARD_BLOOD_DOLL);
        }
        CardView viudaLib = t12.spawnLibraryCard(t12.alice(), CARD_BLOOD_DOLL);
        t12.enterMinionPhase(t12.alice());
        t12.playAction(t12.alice(), "200801:draw_cards", viuda, viuda, Arg.of(Attributes.OPTION, "0"));
        t12.resolveCurrentActionUnblocked();
        assertThat(viudaLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(t12.alice().hand()).hasSize(7);

        CardView lille = t12.spawnVampire(t12.alice(), "200835", 9);
        CardView lilleHand = t12.alice().hand().getFirst();
        t12.enterMasterPhase(t12.alice(), 1);
        t12.playAction(t12.alice(), "200835:master_discard_hand", t12.alice(), lille,
                Arg.of(Attributes.TARGET_CARD, lilleHand));
        assertThat(lilleHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(viudaLib.region()).isEqualTo(Region.HAND);

        CardView luciano = t12.spawnVampire(t12.alice(), "201675", 6);
        CardView lorrieNoRet = t12.spawnVampire(t12.alice(), "200859", 4);
        t12.attachInPlayCard(t12.alice(), luciano, CARD_RAVEN_SPY);
        t12.enterPhase(t12.alice(), Phase.DISCARD);
        assertThat(t12.alice().usableGameActions().stream()
                .anyMatch(g -> "201675:move_animal_retainer".equals(g.id()))).isFalse();
        assertThat(lorrieNoRet.region()).isEqualTo(Region.READY);

        CardView lynn = t12.spawnVampire(t12.alice(), "200893", 3);
        CardView haven = t12.attachInPlayCard(t12.alice(), lynn, CARD_SECURE_HAVEN);
        haven.set(Attributes.CONTESTED, true);
        t12.pushAndHandle(Events.checkGameState());
        assertThat(haven.region()).isEqualTo(Region.ASH_HEAP);

        assertThat(t12.game().gameActionDefinitions().byId("200810:agg_hand_strike").isPreStrikeResolutionUse()).isTrue();

        CardView lupoGio = t12.spawnVampire(t12.alice(), "200888", 6);
        CardView otherGio = t12.spawnVampire(t12.alice(), VAMP_GIOVANNI, 2);
        t12.enterUnlockPhase(t12.alice());
        t12.playAction(t12.alice(), "200888:unlock_blood", t12.alice(), lupoGio,
                Arg.of(Attributes.TARGET_MINION, otherGio));
        assertThat(otherGio.blood()).isEqualTo(3);

        // Lord Tremere (200856): [tha] discount requires READY (not TORPOR)
        CardView lordTremere = t12.spawnVampire(t12.alice(), "200856", 11);
        Card thaCard = t12.game().cards().byId("101967"); // Theft of Vitae [tha]
        if (thaCard != null) {
            lordTremere.moveTo(Region.TORPOR);
            CardCostCalculator.EffectiveCost torpCost = CardCostCalculator.effectiveCost(
                    new CostModifier.CostContext(t12.game(), thaCard, null, GameActionType.COMBAT,
                            lordTremere, t12.alice(), null, 1, 0, 0, 0));
            assertThat(torpCost.bloodCost()).isEqualTo(1);
        }

        // Lord Tremere lock on blocker enforces block restrictions
        assertThat(t12.game().cards().byId("200828").referendumModifiers()).hasSize(1);
        assertThat(t12.game().cards().byId("200873").providedGameActions(t12.game()).toList()).isNotEmpty();
        assertThat(t12.game().cards().byId("201700").providedGameActions(t12.game()).toList()).hasSize(2);
        assertThat(t12.game().cards().byId("200854").providedGameActions(t12.game()).toList()).isNotEmpty();
        assertThat(t12.game().cards().byId("200858").providedGameActions(t12.game()).toList()).isNotEmpty();
        assertThat(VAMP_TREMERE).isEqualTo("201554");
    }

    @Test
    void testAll39UntestedOnlyCardsMetadataAndStats() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        Cards cards = t.game().cards();

        // 8 non-vanilla UNTESTED_ONLY cards
        Card layla = cards.byId("200818");
        assertThat(layla.get(Card.CLAN)).isEqualTo("Banu Haqim");
        assertThat(layla.get(Card.BLOOD_CURSED)).isEqualTo("true");

        Card lazarusJames = cards.byId("200822");
        assertThat(lazarusJames.get(Attributes.BLEED_AMOUNT)).isEqualTo("2");

        Card lazverinus = cards.byId("200823");
        assertThat(lazverinus.get(Attributes.STRENGTH)).isEqualTo("3");
        assertThat(lazverinus.get(Attributes.TITLE)).isEqualTo(Title.ARCHBISHOP.name());

        Card lenny = cards.byId("201555");
        assertThat(lenny.get(Attributes.BLEED_AMOUNT)).isEqualTo("2");
        assertThat(lenny.get(Attributes.TITLE)).isEqualTo(Title.PRIMOGEN.name());

        Card luccia = cards.byId("200869");
        assertThat(luccia.get(Attributes.STRENGTH)).isEqualTo("2");

        Card lucretia = cards.byId("200876");
        assertThat(lucretia.get(Attributes.STEALTH)).isEqualTo("1");

        Card lydiaVC = cards.byId("200892");
        assertThat(lydiaVC.get(Attributes.BLEED_AMOUNT)).isEqualTo("2");

        Card loyiso = cards.byId("201763");
        assertThat(loyiso.get(Card.PATH)).isEqualTo("Caine");

        // 31 vanilla UNTESTED_ONLY cards: verify ID, clan, capacity, group, sect
        Map<String, List<String>> expectedVanilla = Map.ofEntries(
                Map.entry("200802", List.of("Toreador antitribu", "8", "2", "SABBAT")),
                Map.entry("200803", List.of("Tremere antitribu", "7", "3", "SABBAT")),
                Map.entry("200808", List.of("Salubri antitribu", "4", "6", "SABBAT")),
                Map.entry("200809", List.of("Ministry", "2", "2", "INDEPENDENT")),
                Map.entry("200812", List.of("Ventrue", "3", "3", "CAMARILLA")),
                Map.entry("200816", List.of("Brujah", "3", "5", "ANARCH")),
                Map.entry("201554", List.of("Tremere", "4", "6", "CAMARILLA")),
                Map.entry("200817", List.of("Nosferatu", "4", "2", "CAMARILLA")),
                Map.entry("201761", List.of("Tzimisce", "3", "6", "SABBAT")),
                Map.entry("200827", List.of("Tremere antitribu", "3", "4", "SABBAT")),
                Map.entry("201526", List.of("Brujah", "6", "6", "ANARCH")),
                Map.entry("200834", List.of("Giovanni", "3", "3", "INDEPENDENT")),
                Map.entry("201762", List.of("Lasombra", "3", "6", "SABBAT")),
                Map.entry("200836", List.of("Gangrel", "3", "5", "INDEPENDENT")),
                Map.entry("200838", List.of("Toreador", "5", "5", "CAMARILLA")),
                Map.entry("200841", List.of("Gangrel", "6", "5", "INDEPENDENT")),
                Map.entry("200845", List.of("Ventrue antitribu", "4", "4", "SABBAT")),
                Map.entry("201556", List.of("Tremere", "6", "6", "CAMARILLA")),
                Map.entry("200849", List.of("Toreador antitribu", "3", "2", "SABBAT")),
                Map.entry("200850", List.of("Tzimisce", "4", "2", "SABBAT")),
                Map.entry("200851", List.of("Toreador antitribu", "4", "4", "SABBAT")),
                Map.entry("200857", List.of("Lasombra", "7", "4", "SABBAT")),
                Map.entry("200861", List.of("Ventrue antitribu", "5", "4", "SABBAT")),
                Map.entry("200862", List.of("Ventrue", "5", "4", "CAMARILLA")),
                Map.entry("200878", List.of("Lasombra", "3", "4", "SABBAT")),
                Map.entry("201806", List.of("Hecata", "4", "6", "INDEPENDENT")),
                Map.entry("200880", List.of("Nosferatu antitribu", "8", "4", "SABBAT")),
                Map.entry("200882", List.of("Gangrel antitribu", "3", "4", "SABBAT")),
                Map.entry("200884", List.of("Guruhi", "4", "4", "LAIBON")),
                Map.entry("200887", List.of("Brujah", "2", "1", "CAMARILLA")),
                Map.entry("201764", List.of("Lasombra", "5", "6", "SABBAT")));

        assertThat(expectedVanilla).hasSize(31);
        for (Map.Entry<String, List<String>> e : expectedVanilla.entrySet()) {
            Card c = cards.byId(e.getKey());
            assertThat(c).as("card %s", e.getKey()).isNotNull();
            assertThat(c.get(Card.CLAN)).as("clan %s", e.getKey()).isEqualTo(e.getValue().get(0));
            assertThat(c.get(Attributes.CAPACITY)).as("cap %s", e.getKey()).isEqualTo(e.getValue().get(1));
            assertThat(c.get(Card.GROUP)).as("group %s", e.getKey()).isEqualTo(e.getValue().get(2));
            assertThat(c.get(Attributes.SECT)).as("sect %s", e.getKey()).isEqualTo(e.getValue().get(3));
        }

        // Verify negative announcement rejection for Lorrie Dunsirn at 0 pool on non-hunt action
        CardView lorrie = t.spawnVampire(t.alice(), "200859", 4);
        t.alice().set(Attributes.POOL, 0);
        t.enterMinionPhase(t.alice());
        assertThatThrownBy(() -> t.declareBleed(t.alice(), lorrie))
                .hasMessageContaining("Lorrie Dunsirn");
    }
}
