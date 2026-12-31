package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 1 Event cards (12 passive, cost, vote, sect, and trait Events):
 * {@code 100163}, {@code 100198}, {@code 100248}, {@code 100695}, {@code 100696}, {@code 100781},
 * {@code 101265}, {@code 101807}, {@code 101994}, {@code 102079}, {@code 102085}, {@code 102194}.
 */
class EventCardsWave1Test {

    private static final String VAMP_CAM_PRINCE = "200107";     // Anson (Camarilla Prince, cap 8)
    private static final String VAMP_SABBAT_BH = "200124";      // Appius Claudius Corvus (Sabbat Black Hand Seraph, cap 10)
    private static final String VAMP_SABBAT_5 = "200027";       // Aimery Methuin (Sabbat, non-Black-Hand, cap 7)
    private static final String VAMP_SMALL_3 = "200080";        // Andre LeRoux (Camarilla cap 3)
    private static final String VAMP_SMALL_2 = "200003";        // Aaron Duggan (Sabbat cap 2)
    private static final String VAMP_DOM_PRE = "200848";        // Lodin (Camarilla Prince, DOM PRE, cap 8)
    private static final String VAMP_CAP_10 = "200070";         // Ambrosio Luis Moncada (cap 10, DOM)
    private static final String IMBUED_MAMAN = "200907";        // Maman Boumba (Imbued, cap 4)
    private static final String ALLY_WAR_GHOUL = "102144";      // War Ghoul (Ally)
    private static final String CARD_DEFLECTION = "100518";     // Deflection (bleed redirect, [dom] 1 blood)
    private static final String CARD_GOVERN = "100845";         // Govern the Unaligned ([dom]/[DOM] 1 blood)
    private static final String CARD_BLOOD_DOLL = "100199";     // Filler card

    private static CardCostCalculator.EffectiveCost computeCost(
            CardTestHarness t,
            String cardId,
            GameActionType actionType,
            CardView minion,
            PlayerView player,
            String effectLevel,
            GameActionDefinition def) {
        Card card = t.game().cards().byId(cardId);
        return CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(),
                card,
                null,
                actionType,
                minion,
                player,
                effectLevel,
                CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST),
                CardCostCalculator.parsePrintedCost(card, Card.POOL_COST),
                0,
                0,
                0,
                0,
                def));
    }

    @Test
    void allWave1EventsAreImplemented() {
        Cards cards = CardTestHarness.sharedCards();
        for (String id : List.of(
                "100163", "100198", "100248", "100695", "100696", "100781",
                "101265", "101807", "101994", "102079", "102085", "102194")) {
            assertThat(cards.byId(id).isImplemented())
                    .as("Event %s (%s) should be implemented", id, cards.byId(id).name())
                    .isTrue();
        }
    }

    @Test
    void bitterAndSweetStoryGrantsHandSizePerVictoryPoint() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bitter = t.spawnHandCard(t.alice(), "100163");
        t.alice().set(Attributes.VICTORY_POINTS, 2);
        t.bob().set(Attributes.VICTORY_POINTS, 1);

        assertThat(t.alice().handSize()).isEqualTo(7);
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "100163", t.alice(), bitter);
        t.passCancelWindow();

        assertThat(bitter.isInPlay()).isTrue();
        assertThat(t.alice().handSize()).isEqualTo(11); // 7 + 2*2
        assertThat(t.bob().handSize()).isEqualTo(9);    // 7 + 2*1
        assertThat(t.carol().handSize()).isEqualTo(7);  // 7 + 0
        assertThat(t.alice().effectiveHandSizeExplanations())
                .contains("+4 from The Bitter and Sweet Story");
    }

    @Test
    void fallOfCamarillaAndSabbatOverrideSectSuppressTitlesAndDelayReplacementWhileInPlay() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_CAM_PRINCE, 8);
        CardView sabbatVamp = t.spawnVampire(t.bob(), VAMP_SABBAT_5, 5);
        CardView blackHand = t.spawnVampire(t.bob(), VAMP_SABBAT_BH, 10);

        CardView fallCam = t.spawnHandCard(t.alice(), "100695");
        CardView fallSab = t.spawnHandCard(t.bob(), "100696");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Only 2 Gehenna events in play -> Fall of the Camarilla requires 3
        t.spawnInPlayCard(t.carol(), "100215");
        t.spawnInPlayCard(t.carol(), "100248");
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(fallCam, t.alice())).isEmpty();

        // 3rd Gehenna event in play -> usable
        t.spawnInPlayCard(t.carol(), "100581");
        assertThat(t.usableActions(fallCam, t.alice())).isNotEmpty();
        t.chooseAction(t.alice(), "100695", t.alice(), fallCam);
        t.passCancelWindow();

        assertThat(fallCam.isInPlay()).isTrue();
        // Do not replace as long as Fall of the Camarilla is in play
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(6);
        assertThat(t.alice().effectiveHandSizeExplanations())
                .anyMatch(s -> s.contains("Fall of the Camarilla") && s.contains("while in play"));

        // Camarilla vampire becomes Independent and loses Camarilla title
        assertThat(prince.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value())
                .isEqualTo(Sect.INDEPENDENT);
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // Burning Fall of the Camarilla restores sect/title and immediately releases delayed replacement
        fallCam.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(prince.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value())
                .isEqualTo(Sect.CAMARILLA);
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value())
                .isEqualTo(Title.PRINCE);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        assertThat(libCard.region()).isEqualTo(Region.HAND);

        // Fall of the Sabbat: not usable while ready Black Hand vampire is in play
        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        assertThat(t.usableActions(fallSab, t.bob())).isEmpty();

        // Once Black Hand vampire is sent to torpor, Fall of the Sabbat becomes usable
        blackHand.moveTo(Region.TORPOR);
        assertThat(t.usableActions(fallSab, t.bob())).isNotEmpty();
        t.chooseAction(t.bob(), "100696", t.bob(), fallSab);
        t.passCancelWindow();
        assertThat(sabbatVamp.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value())
                .isEqualTo(Sect.INDEPENDENT);
    }

    @Test
    void narrowMindsAndSlowWitheringAndTorpidBloodAdjustCostsAndReleaseConditionalDelays() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView elder = t.spawnVampire(t.alice(), VAMP_DOM_PRE, 9);
        CardView youngTorpor = t.spawnVampire(t.alice(), VAMP_SMALL_3, 3);
        youngTorpor.moveTo(Region.TORPOR);
        CardView olderTorpor = t.spawnVampire(t.bob(), VAMP_CAM_PRINCE, 8);
        olderTorpor.moveTo(Region.TORPOR);
        CardView rescuer = t.spawnVampire(t.bob(), VAMP_SABBAT_5, 5);

        // 1. Narrow Minds (101265): +1 blood to Deflection, delayed until next unlock
        CardView narrow = t.spawnHandCard(t.alice(), "101265");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView lib1 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101265", t.alice(), narrow);
        t.passCancelWindow();
        assertThat(lib1.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(6);

        GameActionDefinition deflDef = t.game().cards().byId(CARD_DEFLECTION).gameActions(t.game()).findFirst().orElseThrow();
        CardCostCalculator.EffectiveCost deflCost = computeCost(
                t, CARD_DEFLECTION, GameActionType.REACTION, elder, t.alice(),
                Attributes.EFFECT_LEVEL_INFERIOR, deflDef);
        assertThat(deflCost.bloodCost()).isEqualTo(2); // printed 1 + 1 Narrow Minds

        // Entering Alice's next unlock releases Narrow Minds replacement
        t.advanceToNextUnlock(t.alice());
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);

        // 2. The Slow Withering (101807): req 1 Gehenna, +1 blood to superior discipline cards,
        //    diablerist ignores until another Gehenna event is played, replacement waits for diablerie
        t.spawnInPlayCard(t.bob(), "100215"); // 1 Gehenna event
        t.alice().hand().getFirst().moveTo(Region.ASH_HEAP); // keep hand at 6 + slowWithering = 7
        t.alice().reconcile();
        CardView slowWithering = t.spawnHandCard(t.alice(), "101807");
        CardView lib2 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101807", t.alice(), slowWithering);
        t.passCancelWindow();
        assertThat(lib2.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().effectiveHandSizeExplanations())
                .anyMatch(s -> s.contains("The Slow Withering") && s.contains("commits diablerie"));

        List<GameActionDefinition> govDefs = t.game().cards().byId(CARD_GOVERN).gameActions(t.game()).toList();
        CardCostCalculator.EffectiveCost govInf = computeCost(
                t, CARD_GOVERN, GameActionType.ACTION, elder, t.alice(),
                Attributes.EFFECT_LEVEL_INFERIOR, govDefs.get(0));
        CardCostCalculator.EffectiveCost govSup = computeCost(
                t, CARD_GOVERN, GameActionType.ACTION, elder, t.alice(),
                Attributes.EFFECT_LEVEL_SUPERIOR, govDefs.get(1));
        assertThat(govInf.bloodCost()).isEqualTo(1);
        assertThat(govSup.bloodCost()).isEqualTo(2); // printed 1 + 1 Slow Withering

        // Elder commits diablerie -> releases Slow Withering delayed replacement AND grants elder immunity
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        CardView victim = t.spawnVampire(t.bob(), VAMP_SMALL_2, 0);
        victim.moveTo(Region.TORPOR);
        t.game().reconcile();
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, elder, elder,
                Arg.of(Attributes.TARGET_MINION, victim));
        t.resolveCurrentActionUnblocked();
        // Resolve the mandatory Blood Hunt referendum against elder (nobody votes FOR -> fails)
        if (t.game().view().currentReferendum().isPresent()) {
            t.passReferendumImpulse(t.alice());
            t.passReferendumImpulse(t.bob());
        }
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(elder.optionalBoolean(Attributes.DIABLERIE_GEHENNA_IMMUNE, false)).isTrue();
        CardCostCalculator.EffectiveCost govSupImmune = computeCost(
                t, CARD_GOVERN, GameActionType.ACTION, elder, t.alice(),
                Attributes.EFFECT_LEVEL_SUPERIOR, govDefs.get(1));
        assertThat(govSupImmune.bloodCost()).isEqualTo(1); // immune!

        // 3. Torpid Blood (101994): playing another Gehenna clears elder's diablerie immunity,
        //    adds +1 rescue cost for torpor self-rescue and rescuing older vampire,
        //    and releases replacement when a vampire moves torpor -> ready
        t.alice().hand().getFirst().moveTo(Region.ASH_HEAP); // keep hand at 6 + torpidBlood = 7
        t.alice().reconcile();
        CardView torpidBlood = t.spawnHandCard(t.alice(), "101994");
        CardView lib3 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.advanceToNextUnlock(t.alice());
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101994", t.alice(), torpidBlood);
        t.passCancelWindow();

        assertThat(elder.optionalBoolean(Attributes.DIABLERIE_GEHENNA_IMMUNE, false)).isFalse();
        assertThat(lib3.region()).isEqualTo(Region.LIBRARY);
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), youngTorpor, youngTorpor))
                .isEqualTo(3); // 2 + 1 torpor actor
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), rescuer, olderTorpor))
                .isEqualTo(3); // 2 + 1 rescuing older vampire
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), elder, youngTorpor))
                .isEqualTo(2); // rescuing younger vampire unaffected

        // Moving vampire from torpor -> ready releases Torpid Blood delayed replacement
        youngTorpor.moveTo(Region.READY);
        t.game().handleAllEvents();
        assertThat(lib3.region()).isEqualTo(Region.HAND);
    }

    @Test
    void unmaskingUrbanJungleWormwoodBreakTheCodeBcanAndFourthCycleWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bigVamp = t.spawnVampire(t.alice(), VAMP_CAP_10, 10);
        CardView smallVamp = t.spawnVampire(t.alice(), VAMP_SMALL_3, 3);
        CardView aliceAlly = t.spawnAlly(t.alice(), ALLY_WAR_GHOUL, 3);
        CardView bobImbued = t.spawnVampire(t.bob(), IMBUED_MAMAN, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_SABBAT_5, 5);
        t.game().reconcile();

        // 1. The Unmasking (102079): allies get +1 intercept vs vampires (not vs allies)
        t.spawnInPlayCard(t.alice(), "102079");
        t.enterMinionPhase(t.bob());
        ActionView bobVampBleed = t.declareBleed(t.bob(), bobVamp);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), bobVampBleed, bobVamp, aliceAlly)).isEqualTo(1);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), bobVampBleed, aliceAlly, aliceAlly)).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // 2. Urban Jungle (102085): +2 votes AGAINST blood hunt referendums
        t.spawnInPlayCard(t.alice(), "102085");
        ReferendumView bloodHuntRef = ReferendumView.builder(t.game())
                .callingPlayerId(t.alice().id())
                .callingMinionId(bigVamp.id())
                .referendumDefinitionId(StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .build();
        bloodHuntRef.setBloodHunt(true);
        assertThat(ReferendumModifier.referendumVoteDelta(t.game(), bloodHuntRef, VoteSide.AGAINST)).isEqualTo(2);
        assertThat(bloodHuntRef.effectiveVotesAgainst()).isEqualTo(2);
        assertThat(bloodHuntRef.effectiveVotesFor()).isEqualTo(0);

        // 3. Wormwood (102194): enters with 10 counters, -1 per Gehenna played, caps vampire capacity
        CardView wormwood = t.spawnHandCard(t.alice(), "102194");
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "102194", t.alice(), wormwood);
        t.passCancelWindow();
        assertThat(wormwood.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(10);

        // Playing Break the Code (Gehenna) decrements Wormwood to 9 and caps cap-10 vampire to 9 & drains blood to 9
        CardView breakCode = t.spawnHandCard(t.bob(), "100248");
        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        t.chooseAction(t.bob(), "100248", t.bob(), breakCode);
        t.passCancelWindow();
        assertThat(wormwood.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(9);
        assertThat(bigVamp.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(9);
        assertThat(bigVamp.blood()).isEqualTo(9);
        assertThat(smallVamp.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(3);

        // Break the Code: imbued gets -1 intercept vs monster (offsetting +1 from The Unmasking
        // since Imbued are allies -> net 0 while both are in play), and monster can rush imbued
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        assertThat(bigVamp.usableGameActions().stream()
                .anyMatch(g -> "100248:enter_combat".equals(g.id()))).isTrue();
        t.playAction(t.alice(), "100248:enter_combat", bigVamp, breakCode,
                Arg.of(Attributes.TARGET_MINION, bobImbued));
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), bigVamp, bobImbued))
                .isEqualTo(0);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 4. Blood Cult Awareness Network (100198): requires ready imbued; -1 stealth & +1 blood on Govern [DOM]
        CardView bcan = t.spawnHandCard(t.bob(), "100198");
        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        assertThat(t.usableActions(bcan, t.bob())).isNotEmpty();
        t.chooseAction(t.bob(), "100198", t.bob(), bcan);
        t.passCancelWindow();

        List<GameActionDefinition> govDefs = t.game().cards().byId(CARD_GOVERN).gameActions(t.game()).toList();
        CardCostCalculator.EffectiveCost govCostWithBcan = computeCost(
                t, CARD_GOVERN, GameActionType.ACTION, bigVamp, t.alice(),
                Attributes.EFFECT_LEVEL_SUPERIOR, govDefs.get(1));
        assertThat(govCostWithBcan.bloodCost()).isEqualTo(2); // 1 printed + 1 BCAN

        // 5. The Fourth Cycle (100781): burns all Gehenna events, sends cap <= 3 vampires to torpor,
        //    and forbids playing further Gehenna events
        CardView fourthCycle = t.spawnHandCard(t.alice(), "100781");
        CardView anotherGehenna = t.spawnHandCard(t.bob(), "100215");
        t.advanceToNextUnlock(t.alice());
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(fourthCycle, t.alice())).isNotEmpty();
        t.chooseAction(t.alice(), "100781", t.alice(), fourthCycle);
        t.passCancelWindow();

        assertThat(wormwood.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(breakCode.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bcan.isInPlay()).isTrue(); // Inquisition (non-Gehenna) survives
        assertThat(smallVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(bigVamp.region()).isEqualTo(Region.READY);

        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        assertThat(t.usableActions(anotherGehenna, t.bob())).isEmpty();
    }
}
