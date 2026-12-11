package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * Integration tests for V5 Ravnos preconstructed deck cards:
 * Feral Hound, Pack Alpha, Treasured Samadji, Fortune Teller Shop, Club Illusion,
 * Visions of Gehenna, Night Terrors, Archon Investigation, Garibaldi-Meucci Museum,
 * Powerbase: Los Angeles, and Week of Nightmares.
 */
class V5RavnosTest {

    @Test
    void feralHoundEmploysAtInferiorAndSuperiorAndLocksForIntercept() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ravnosInf = t.spawnVampire(t.alice(), "201800", 4);
        ravnosInf.set(Attributes.CLAN, "Ravnos");
        ravnosInf.set(Disciplines.ANIMALISM, "INFERIOR");

        CardView ravnosSup = t.spawnVampire(t.alice(), "201801", 4);
        ravnosSup.set(Attributes.CLAN, "Ravnos");
        ravnosSup.set(Disciplines.ANIMALISM, "SUPERIOR");

        CardView opp = t.spawnVampire(t.carol(), "201803", 4);
        CardView hound1 = t.spawnHandCard(t.alice(), "102249");
        CardView hound2 = t.spawnHandCard(t.alice(), "102249");

        // [ani] employs Feral Hound; employer stays locked until discard phase
        t.playAction(t.alice(), "102249", ravnosInf, hound1).passAllActionImpulse();

        assertThat(hound1.isInPlay()).isTrue();
        assertThat(hound1.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(ravnosInf.attachedViews()).contains(hound1);
        assertThat(ravnosInf.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Entering DISCARD phase unlocks ravnosInf
        t.enterDiscardPhase(t.alice());
        assertThat(ravnosInf.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // [ANI] employs Feral Hound and immediately unlocks after action resolution
        t.enterMinionPhase(t.alice())
                .playAction(t.alice(), "102249_2", ravnosSup, hound2)
                .passAllActionImpulse();

        assertThat(hound2.isInPlay()).isTrue();
        assertThat(ravnosSup.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // When Carol bleeds Alice at +1 stealth and ravnosInf attempts to block, locking hound1 gives +1 intercept
        opp.set(Attributes.STEALTH, 1);
        t.enterMinionPhase(t.carol());
        ActionView bleedAction = t.declareBleed(t.carol(), opp);
        t.passActionImpulse(t.carol()).declareBlock(t.alice(), ravnosInf);

        int interceptBefore = bleedAction.optionalInteger(Attributes.INTERCEPT, 0);
        t.playAction(t.alice(), "102249:intercept", t.alice(), hound1);

        assertThat(hound1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleedAction.optionalInteger(Attributes.INTERCEPT, 0)).isEqualTo(interceptBefore + 1);
    }

    @Test
    void packAlphaEmploysAnimalRetainerBeforeRangeAndBurnsRetainerForStrength() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ravnos = t.spawnVampire(t.alice(), "201800", 6);
        ravnos.set(Attributes.CLAN, "Ravnos");
        ravnos.set(Disciplines.ANIMALISM, "SUPERIOR");
        ravnos.set(Attributes.STRENGTH, 1);

        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView houndInHand = t.spawnHandCard(t.alice(), "102249");
        CardView packAlpha1 = t.spawnHandCard(t.alice(), "101342");
        CardView packAlpha2 = t.spawnHandCard(t.alice(), "101342");
        CardView packAlpha3 = t.spawnHandCard(t.alice(), "101342");

        CombatView combat = t.bleedAndBlock(t.alice(), ravnos, t.bob(), opp);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // [ani] in BEFORE_RANGE employs Feral Hound from hand onto ravnos
        t.playAction(t.alice(), "101342", ravnos, packAlpha1, Arg.of(Attributes.TARGET_CARD, houndInHand));

        assertThat(houndInHand.isInPlay()).isTrue();
        assertThat(ravnos.attachedViews()).contains(houndInHand);
        assertThat(packAlpha1.region()).isEqualTo(Region.ASH_HEAP);

        // Second Pack Alpha in the same combat round is forbidden
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "101342_2", ravnos, packAlpha2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Advance combat to round 2; [ANI] burns attached Feral Hound and attaches Pack Alpha for +1 strength
        combat.set(Attributes.COMBAT_ROUND, combat.round() + 1);
        combat.setImpulsePlayer(t.alice().id());
        t.game().view().setWindow(combat.step().window());
        int strengthBefore = ravnos.integerValue(Attributes.STRENGTH, 0).value();

        t.playAction(t.alice(), "101342_2", ravnos, packAlpha2, Arg.of(Attributes.TARGET_CARD, houndInHand));

        assertThat(houndInHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(packAlpha2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ravnos.attachedViews()).contains(packAlpha2);
        assertThat(ravnos.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(strengthBefore + 1);

        // Cannot attach a second Pack Alpha even in another round
        combat.set(Attributes.COMBAT_ROUND, combat.round() + 1);
        combat.setImpulsePlayer(t.alice().id());
        t.game().view().setWindow(combat.step().window());
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "101342_2", ravnos, packAlpha3))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void treasuredSamadjiGrantsBleedAndOncePerCombatDodge() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ravnos = t.spawnVampire(t.alice(), "201800", 5);
        ravnos.set(Attributes.CLAN, "Ravnos");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        opp.set(Attributes.STRENGTH, 2);

        CardView samadji = t.spawnHandCard(t.alice(), "102015");
        int alicePoolBefore = t.alice().pool();

        t.playAction(t.alice(), "102015", ravnos, samadji).passAllActionImpulse();

        assertThat(samadji.isInPlay()).isTrue();
        assertThat(ravnos.attachedViews()).contains(samadji);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(ravnos.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        ravnos.set(Attributes.LOCKED, false);
        CombatView combat = t.bleedAndBlock(t.alice(), ravnos, t.bob(), opp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .playAction(t.alice(), "102015:dodge", ravnos, samadji);

        assertThat(combat.declaredStrike(ravnos.id())).isPresent();
        assertThat(combat.declaredStrike(ravnos.id()).get().kind()).isEqualTo(StrikeKind.DODGE);

        // Bob chooses hand strike (2 damage), which is dodged
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE).passCombatStep();
        assertThat(ravnos.blood()).isEqualTo(5);

        // Cannot use Treasured Samadji's dodge a second time in the same combat
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        combat.clearDeclaredStrikes();
        combat.setImpulsePlayer(t.alice().id());
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "102015:dodge", ravnos, samadji))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void fortuneTellerShopLocksToGiveRavnosPlusOneStealth() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ravnos = t.spawnVampire(t.alice(), "201800", 5);
        ravnos.set(Attributes.CLAN, "Ravnos");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView shop = t.spawnHandCard(t.alice(), "100777");

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), shop);

        assertThat(shop.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), ravnos);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), opp).passActionImpulse(t.bob());

        int stealthBefore = action.stealth();
        t.playAction(t.alice(), "100777:use", ravnos, shop);

        assertThat(shop.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.stealth()).isEqualTo(stealthBefore + 1);

        assertThatThrownBy(() -> t.chooseAction(t.alice(), "100777:use", ravnos, shop))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void clubIllusionAllowsAnarchToBurnBloodOnceForPlusOneBleed() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView anarch = t.spawnVampire(t.alice(), "201800", 5);
        anarch.set(Attributes.SECT, Sect.ANARCH.name());
        CardView club = t.spawnHandCard(t.alice(), "100366");

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), club);

        assertThat(club.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), anarch);
        int bleedBefore = action.bleedAmount();

        t.playAction(t.alice(), "100366:bleed", anarch, club);

        assertThat(anarch.blood()).isEqualTo(4);
        assertThat(action.bleedAmount()).isEqualTo(bleedBefore + 1);

        // Once per bleed action
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "100366:bleed", anarch, club))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void visionsOfGehennaPreventsAllyBlocksAndAddsLimitedBleedAtSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ravnos = t.spawnVampire(t.alice(), "201800", 5);
        ravnos.set(Attributes.CLAN, "Ravnos");
        ravnos.set(Disciplines.PRESENCE, "SUPERIOR");

        CardView ally = t.spawnAlly(t.bob(), "102322", 1);
        CardView visions1 = t.spawnHandCard(t.alice(), "102264");
        CardView visions2 = t.spawnHandCard(t.alice(), "102264");

        ActionView action = t.declareBleed(t.alice(), ravnos);
        int bleedBefore = action.bleedAmount();

        t.playAction(t.alice(), "102264_2", ravnos, visions1);
        assertThat(action.bleedAmount()).isEqualTo(bleedBefore + 2);

        // Second limited bleed modifier cannot be played on this action
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "102264_2", ravnos, visions2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Pass acting impulse so Bob attempts to block -> ally cannot block
        t.passActionImpulse(t.alice());
        assertThatThrownBy(() -> t.declareBlock(t.bob(), ally))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void nightTerrorsReducesStealthToZeroAndGrantsRoundOneCombatEndsOnBlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), "201800", 5);
        CardView reactor = t.spawnVampire(t.bob(), "201803", 5);
        reactor.set(Attributes.CLAN, "Ravnos");
        reactor.set(Disciplines.OBFUSCATE, "SUPERIOR");
        reactor.set(Disciplines.PRESENCE, "SUPERIOR");
        CardView nightTerrors = t.spawnHandCard(t.bob(), "102254");

        ActionView action = t.declareBleed(t.alice(), actor);
        action.set(Attributes.STEALTH, 2);
        assertThat(action.stealth()).isEqualTo(2);

        t.passActionImpulse(t.alice())
                .playAction(t.bob(), "102254_2", reactor, nightTerrors);

        assertThat(reactor.blood()).isEqualTo(4);
        assertThat(action.stealth()).isEqualTo(0);

        // Reactor blocks -> combat begins with round-1 COMBAT_ENDS strike available
        t.declareBlock(t.bob(), reactor).passActionImpulse(t.bob()).passAllActionImpulse();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrikeDefinition(t.bob(), StrikeKind.COMBAT_ENDS, "102254:sce_strike")
                .finishCombat()
                .passAllActionImpulse();

        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void archonInvestigationBurnsActingMinionAndFailsBleedOfFourOrMore() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bleeder = t.spawnVampire(t.alice(), "201800", 5);
        CardView archon = t.spawnHandCard(t.bob(), "100085");

        ActionView action = t.declareBleed(t.alice(), bleeder);
        action.set(Attributes.BLEED_AMOUNT, 4);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);

        // Bob plays Archon Investigation (out-of-turn master, 3 pool)
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        int bobPoolBefore = t.bob().pool();
        t.game().view().set(Attributes.PRIORITY_PLAYER, t.bob().id());
        t.playMaster(t.bob(), archon);

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
        assertThat(bleeder.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void garibaldiMeucciMuseumExchangesAnarchCardAndEndsAnarchCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView anarch1 = t.spawnVampire(t.alice(), "201800", 5);
        anarch1.set(Attributes.SECT, Sect.ANARCH.name());
        CardView anarch2 = t.spawnVampire(t.bob(), "201803", 5);
        anarch2.set(Attributes.SECT, Sect.ANARCH.name());

        CardView museum = t.spawnHandCard(t.alice(), "100809");
        CardView handCard = t.spawnHandCard(t.alice(), "100366");
        CardView ashAnarchCard = t.spawnAshHeapCard(t.alice(), "100022"); // Adhocracy (requires Anarch)
        CardView ashNonAnarch = t.spawnAshHeapCard(t.alice(), "100051"); // Ananasi Vampirephile (not Anarch)
        CardView ashMakesAnarch = t.spawnAshHeapCard(t.alice(), "100798"); // Galaric's Legacy (makes Anarch, does not require one)
        assertThat(StandardGameActions.requiresAnarch(ashAnarchCard)).isTrue();
        assertThat(StandardGameActions.requiresAnarch(ashNonAnarch)).isFalse();
        assertThat(StandardGameActions.requiresAnarch(ashMakesAnarch)).isFalse();

        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), museum);
        assertThat(museum.isInPlay()).isTrue();

        // Unlock phase: lock museum & pay 1 pool to exchange handCard for ashAnarchCard
        int poolBefore = t.alice().pool();
        t.enterUnlockPhase(t.alice())
                .playAction(t.alice(), "100809:exchange", t.alice(), museum,
                        Arg.of(Attributes.SOURCE_CARD, handCard),
                        Arg.of(Attributes.TARGET_CARD, ashAnarchCard));

        assertThat(museum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(handCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashAnarchCard.region()).isEqualTo(Region.HAND);

        // Unlock museum and start combat between two Anarchs -> lock museum before range to end combat
        museum.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.alice()).bleedAndBlock(t.alice(), anarch1, t.bob(), anarch2);

        assertThat(t.game().view().currentCombat()).isPresent();
        t.playAction(t.alice(), "100809:end_combat", t.alice(), museum)
                .finishCombat()
                .passAllActionImpulse();

        assertThat(museum.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void powerbaseLosAngelesGrantsDiscardActionUnlocksAnarchAndCanBeStolen() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceAnarch = t.spawnVampire(t.alice(), "201800", 5);
        aliceAnarch.set(Attributes.SECT, Sect.ANARCH.name());
        aliceAnarch.set(Attributes.LOCKED, true);

        CardView bobAnarch = t.spawnVampire(t.bob(), "201803", 5);
        bobAnarch.set(Attributes.SECT, Sect.ANARCH.name());

        CardView pbla = t.spawnHandCard(t.alice(), "101435");
        CardView goAnarch = t.spawnHandCard(t.alice(), "100840"); // Go Anarch (makes a vampire Anarch)

        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), pbla);
        assertThat(pbla.isInPlay()).isTrue();

        // Discard phase: lock PBLA for +1 discard action, discard Go Anarch, then unlock aliceAnarch
        t.enterDiscardPhase(t.alice());
        t.alice().set(Attributes.DISCARD_ACTIONS, 0);
        t.playAction(t.alice(), "101435:discard_action", t.alice(), pbla);

        assertThat(pbla.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.alice().discardActions()).isEqualTo(1);

        t.playAction(t.alice(), StandardGameActions.DISCARD_CARD, t.alice(), null,
                Arg.of(Attributes.TARGET_CARD, goAnarch));
        assertThat(goAnarch.region()).isEqualTo(Region.ASH_HEAP);

        t.playAction(t.alice(), "101435:unlock_anarch", t.alice(), pbla,
                Arg.of(Attributes.TARGET_MINION, aliceAnarch));
        assertThat(aliceAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Bob's Anarch can steal PBLA as a directed action
        t.enterMinionPhase(t.bob())
                .playAction(t.bob(), "101435:steal", bobAnarch, pbla)
                .passAllActionImpulse();
        assertThat(pbla.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void weekOfNightmaresBuffsRavnosReplacesHuntAndBurnsOnZeroCounters() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ravnos1 = t.spawnVampire(t.alice(), "201800", 2);
        ravnos1.set(Attributes.CLAN, "Ravnos");
        ravnos1.set(Attributes.STRENGTH, 1);

        CardView ravnos2 = t.spawnVampire(t.bob(), "201803", 2);
        ravnos2.set(Attributes.CLAN, "Ravnos");

        CardView week1 = t.spawnHandCard(t.alice(), "102166");
        CardView week2 = t.spawnHandCard(t.alice(), "102166");

        t.enterMasterPhase(t.alice(), 2).playMaster(t.alice(), week1);
        assertThat(week1.isInPlay()).isTrue();
        assertThat(week1.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0)).isEqualTo(10);

        // Only one Week of Nightmares can be played in a game
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "102166", t.alice(), week2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Ravnos get +1 bleed, +1 strength, and cannot hunt normally
        assertThat(ravnos1.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(ravnos1.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(2);
        t.enterMinionPhase(t.alice());
        assertThatThrownBy(() -> t.chooseAction(t.alice(), StandardGameActions.HUNT, ravnos1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Instead, Ravnos can steal 1 blood from another Ravnos via 102166:hunt
        t.playAction(t.alice(), "102166:hunt", ravnos1, week1, Arg.of(Attributes.TARGET_MINION, ravnos2))
                .passAllActionImpulse();

        assertThat(ravnos1.blood()).isEqualTo(3);
        assertThat(ravnos2.blood()).isEqualTo(1);

        // When Week of Nightmares drops to 0 counters during unlock phase:
        // ravnos1 (3 blood, 2 counters) pays 2 blood; ravnos2 (1 blood, 2 counters) burns
        week1.set(Attributes.NIGHTMARE_COUNTERS, 1);
        ravnos1.set(Attributes.NIGHTMARE_COUNTERS, 2);
        ravnos2.set(Attributes.NIGHTMARE_COUNTERS, 1);

        t.enterUnlockPhase(t.alice())
                .playAction(t.alice(), "102166:move_counter", t.alice(), week1,
                        Arg.of(Attributes.TARGET_MINION, ravnos2));

        assertThat(week1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ravnos1.blood()).isEqualTo(1);
        assertThat(ravnos1.region()).isEqualTo(Region.READY);
        assertThat(ravnos2.region()).isEqualTo(Region.ASH_HEAP);
    }
}
