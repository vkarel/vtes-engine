package net.vekn.vtes.cards;

import net.vekn.vtes.cards.library.event.EventCardsWave2;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 2 Event cards (11 phase- and turn-trigger Events):
 * {@code 100074}, {@code 100148}, {@code 100215}, {@code 100409}, {@code 100581}, {@code 101279},
 * {@code 101285}, {@code 101566}, {@code 101974}, {@code 102057}, {@code 102136}.
 */
class EventCardsWave2Test {

    private static final String VAMP_CAM_PRINCE = "200107";     // Anson (Camarilla Prince, cap 8)
    private static final String VAMP_BRUJAH_7 = "201362";       // Theo Bell (Brujah, cap 7)
    private static final String VAMP_BRUJAH_2A = "200088";      // Angel (Brujah, cap 2)
    private static final String VAMP_BRUJAH_2B = "200887";      // Lupo (Brujah, cap 2)
    private static final String VAMP_BRUJAH_3 = "200387";       // Dre (Brujah, cap 3)
    private static final String ALLY_MORTAL = "101650";         // Rom Gypsy (Mortal Ally)
    private static final String ALLY_WAR_GHOUL = "102144";      // War Ghoul (Non-mortal Ally)
    private static final String CARD_BLOOD_DOLL = "100199";     // Master filler
    private static final String CARD_THE_RACK = "101536";       // Master location
    private static final String CARD_EARTH_MELD = "100601";     // Earth Meld ([pro]/[PRO])
    private static final String CARD_MAJOR_BOON = "101145";     // Master Out-of-turn Boon
    private static final String CARD_CONSANG_BOON = "100410";   // Political Action Boon
    private static final String CARD_GOVERN = "100845";         // Filler non-master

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
    void allWave2EventsAreImplemented() {
        Cards cards = CardTestHarness.sharedCards();
        for (String id : List.of(
                "100074", "100148", "100215", "100409", "100581", "101279",
                "101285", "101566", "101974", "102057", "102136")) {
            assertThat(cards.byId(id).isImplemented())
                    .as("Event %s (%s) should be implemented", id, cards.byId(id).name())
                    .isTrue();
        }
    }

    @Test
    void antheliosExchangesMasterInHandWithAshHeapOncePerMasterPhase() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView anthelios = t.spawnInPlayCard(t.bob(), "100074");
        CardView handMaster = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView ashMaster = t.spawnAshHeapCard(t.alice(), CARD_THE_RACK);
        t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnAshHeapCard(t.alice(), CARD_BLOOD_DOLL);
        t.enterMasterPhase(t.alice(), 2);

        assertThat(t.isProvidedUsable(anthelios, "100074:exchange", t.alice())).isTrue();
        t.chooseAction(t.alice(), "100074:exchange", t.alice(), anthelios);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, handMaster);
        t.provideArg(t.alice(), Attributes.TARGET_CARD_2, ashMaster);

        assertThat(handMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashMaster.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().masterActions()).isEqualTo(1);
        // Once each master phase
        assertThat(t.isProvidedUsable(anthelios, "100074:exchange", t.alice())).isFalse();
    }

    @Test
    void becomingOfEnnoiaRequiresOthersGehennaDealsUnlockDamageAndTaxesEarthMeld() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_BRUJAH_7, 4);
        CardView ennoia = t.spawnHandCard(t.alice(), "100148");
        t.spawnInPlayCard(t.alice(), "100215"); // Alice's own Gehenna does NOT count
        t.spawnInPlayCard(t.bob(), "100248");   // 1 controlled by other
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(ennoia, t.alice())).isEmpty();

        // 2nd Gehenna controlled by another Methuselah -> playable
        t.spawnInPlayCard(t.carol(), "100581");
        assertThat(t.usableActions(ennoia, t.alice())).isNotEmpty();
        t.chooseAction(t.alice(), "100148", t.alice(), ennoia);
        t.passCancelWindow();
        assertThat(ennoia.isInPlay()).isTrue();

        // Earth Meld costs +2 blood
        GameActionDefinition emDef = t.game().gameActionDefinitions().byId(
                t.game().cards().byId(CARD_EARTH_MELD).gameActionIds().getFirst());
        assertThat(computeCost(t, CARD_EARTH_MELD, GameActionType.COMBAT, vamp, t.alice(),
                Attributes.EFFECT_LEVEL_INFERIOR, emDef).bloodCost()).isEqualTo(2);

        // Mandatory unlock-phase damage to chosen ready vampire
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        assertThat(t.isProvidedUsable(ennoia, "100148:unlock_damage", t.alice())).isTrue();

        t.chooseAction(t.alice(), "100148:unlock_damage", t.alice(), ennoia);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, vamp);
        assertThat(vamp.blood()).isEqualTo(3);
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
    }

    @Test
    void bloodTradeBurnsBoonsBlocksInPlayBoonsAllowsConsanguineousBoonAndMovesBlood() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_BRUJAH_7, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_PRINCE, 3);
        CardView existingBoon = t.spawnInPlayCard(t.bob(), CARD_MAJOR_BOON);
        CardView bloodTrade = t.spawnHandCard(t.alice(), "100215");

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "100215", t.alice(), bloodTrade);
        t.passCancelWindow();

        // Burned existing in-play boon
        assertThat(existingBoon.region()).isEqualTo(Region.ASH_HEAP);

        // Blocks in-play Master boon (Major Boon) while allowing Consanguineous Boon [LSJ 20040531-2]
        CardView majorInHand = t.spawnHandCard(t.bob(), CARD_MAJOR_BOON);
        CardView consangInHand = t.spawnHandCard(t.alice(), CARD_CONSANG_BOON);
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(majorInHand, t.bob())).isEmpty();
        assertThat(t.usableActions(consangInHand, aliceVamp)).isNotEmpty();

        // Unlock phase optional blood move to another Methuselah's vampire
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
        assertThat(t.isProvidedUsable(bloodTrade, "100215:move_blood", t.alice())).isTrue();
        t.chooseAction(t.alice(), "100215:move_blood", t.alice(), bloodTrade);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, aliceVamp);
        t.provideArg(t.alice(), Attributes.TARGET_MINION_2, bobVamp);

        assertThat(aliceVamp.blood()).isEqualTo(3);
        assertThat(bobVamp.blood()).isEqualTo(4);
        assertThat(t.isProvidedUsable(bloodTrade, "100215:move_blood", t.alice())).isFalse();
    }

    @Test
    void conquestOfHumanityForcesPreyToBurn2PoolOrBurnLocation() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView rack1 = t.spawnInPlayCard(t.bob(), CARD_THE_RACK);
        CardView rack2 = t.spawnInPlayCard(t.bob(), "102252"); // Meditative Grove (location)
        CardView conquest = t.spawnHandCard(t.alice(), "100409");
        t.spawnInPlayCard(t.carol(), "100215");
        t.enterDiscardPhase(t.alice());
        assertThat(t.usableActions(conquest, t.alice())).isEmpty();

        t.spawnInPlayCard(t.carol(), "100248");
        t.chooseAction(t.alice(), "100409", t.alice(), conquest);
        t.passCancelWindow();
        assertThat(conquest.isInPlay()).isTrue();

        // Turn 1: Alice targets Bob's Rack; Bob pays 2 pool to keep it
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.alice());
        t.chooseAction(t.alice(), "100409:target_location", t.alice(), conquest);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, rack1);

        GameActionView prompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(prompt.definition().id()).isEqualTo(EventCardsWave2.CONQUEST_PREY_DECISION);
        assertThat(prompt.controllerId()).isEqualTo(t.bob().id());
        t.provideArg(t.bob(), Attributes.OPTION, "PAY_2_POOL");

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(rack1.isInPlay()).isTrue();

        // Turn 2: Alice targets Bob's second location; Bob chooses to burn it
        t.advanceToNextUnlock(t.alice());
        t.chooseAction(t.alice(), "100409:target_location", t.alice(), conquest);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, rack2);
        t.provideArg(t.bob(), Attributes.OPTION, "BURN_LOCATION");

        assertThat(rack2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void dragonboundForcesDiscardPhasePoolBurnPerTorporVampireAndDelaysReplacementWhileInPlay() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.spawnTorporVampire(t.alice(), VAMP_BRUJAH_2A, 0);
        t.spawnTorporVampire(t.alice(), VAMP_BRUJAH_2B, 0);
        CardView dragonbound = t.spawnHandCard(t.alice(), "100581");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        int poolBefore = t.alice().pool();
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "100581", t.alice(), dragonbound);
        t.passCancelWindow();

        // Delayed replacement while in play
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(6);

        // Mandatory discard-phase action blocks ending discard phase until resolved
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.chooseAction(t.alice(), "100581:discard_burn", t.alice(), dragonbound);

        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
    }

    @Test
    void theNewInquisitionDamagesPreyVampireCanBeBurnedByTitledReferendumAndReplacesOnTitledTorpor() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_CAM_PRINCE, 5);
        CardView untitled = t.spawnVampire(t.alice(), VAMP_BRUJAH_2A, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BRUJAH_7, 4);
        CardView inquisition = t.spawnHandCard(t.alice(), "101279");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnInPlayCard(t.carol(), "100215");
        t.game().reconcile();

        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "101279", t.alice(), inquisition);
        t.passCancelWindow();

        // Not replaced until a titled vampire goes to torpor
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Unlock phase: Alice chooses prey's ready vampire for 1 unpreventable environmental damage
        t.advanceToNextUnlock(t.alice());
        t.chooseAction(t.alice(), "101279:unlock_damage", t.alice(), inquisition);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobVamp);
        assertThat(bobVamp.blood()).isEqualTo(3);

        // Minion phase: titled vampire can call +1 stealth referendum to burn The New Inquisition, untitled cannot
        t.enterMinionPhase(t.alice());
        assertThat(t.isProvidedUsable(inquisition, "101279:burn", untitled)).isFalse();
        assertThat(t.isProvidedUsable(inquisition, "101279:burn", prince)).isTrue();

        t.playAction(t.alice(), "101279:burn", prince, inquisition);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), prince);
        assertThat(inquisition.region()).isEqualTo(Region.ASH_HEAP);

        // [LSJ 20080805]: STILL not replaced even though The New Inquisition was burned!
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Untitled vampire going to torpor does NOT trigger replacement
        t.pushAndHandle(Events.changeMinionRegion(
                untitled.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Titled vampire going to torpor immediately triggers replacement [LSJ 20100527]
        t.pushAndHandle(Events.changeMinionRegion(
                prince.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(libCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void nightmaresUponNightmaresLocksOrDelaysDiscardUntilMasterAndIgnoresMortalAlliesAndHighCapVampires() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView nightmares = t.spawnInPlayCard(t.bob(), "101285"); // 1 Gehenna in play
        t.spawnInPlayCard(t.carol(), "100215");                     // 2 Gehenna in play -> cap <= 2 affected

        CardView smallVamp = t.spawnVampire(t.alice(), VAMP_BRUJAH_2A, 2); // cap 2 <= 2 -> affected
        CardView bigVamp = t.spawnVampire(t.alice(), VAMP_BRUJAH_7, 5);    // cap 7 > 2 -> ignored
        CardView mortalAlly = t.spawnAlly(t.alice(), ALLY_MORTAL, 2);      // mortal ally -> ignored
        CardView warGhoul = t.spawnAlly(t.alice(), ALLY_WAR_GHOUL, 5);     // non-mortal ally -> affected
        CardView handCard = t.spawnHandCard(t.alice(), CARD_GOVERN);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "101285:unlock_resolve", t.alice(), nightmares);

        // Two affected minions (smallVamp and warGhoul): discard for first, lock second
        GameActionView firstPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(firstPrompt.definition().id()).isEqualTo(EventCardsWave2.NIGHTMARES_MINION_DECISION);
        UUID firstMinionId = firstPrompt.optionalId(Attributes.TARGET_MINION).orElseThrow();
        t.provideArg(t.alice(), Attributes.OPTION, "DISCARD");

        GameActionView discardPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(discardPrompt.definition().id()).isEqualTo(EventCardsWave2.NIGHTMARES_DISCARD_CARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, handCard);

        // Second minion prompt -> choose LOCK
        GameActionView secondPrompt = t.game().view().currentGameAction().orElseThrow();
        assertThat(secondPrompt.definition().id()).isEqualTo(EventCardsWave2.NIGHTMARES_MINION_DECISION);
        UUID secondMinionId = secondPrompt.optionalId(Attributes.TARGET_MINION).orElseThrow();
        t.provideArg(t.alice(), Attributes.OPTION, "LOCK");

        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(t.game().getView(firstMinionId).optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().getView(secondMinionId).optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bigVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(mortalAlly.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(List.of(firstMinionId, secondMinionId))
                .containsExactlyInAnyOrder(smallVamp.id(), warGhoul.id());

        // Discarded card is NOT replaced until the master phase
        assertThat(handCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Entering Master phase releases the delayed replacement draw!
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());
        assertThat(t.game().view().phase()).isEqualTo(Phase.MASTER);
        assertThat(libCard.region()).isEqualTo(Region.HAND);
    }

    @Test
    void recalledToTheFounderBurnsSameClanVampireAndGrantsPermanentImmunityForCap6Plus() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView recalled = t.spawnInPlayCard(t.bob(), "101566");
        CardView b1 = t.spawnVampire(t.alice(), VAMP_BRUJAH_2A, 2);
        CardView b2 = t.spawnVampire(t.alice(), VAMP_BRUJAH_2B, 2);
        CardView b3 = t.spawnVampire(t.alice(), VAMP_BRUJAH_3, 3);
        CardView b4 = t.spawnVampire(t.alice(), VAMP_BRUJAH_7, 7);

        // Turn 1: Alice burns cap 2 Brujah -> NOT immune
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "101566:burn_vampire", t.alice(), recalled);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, b1);
        assertThat(b1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().optionalBoolean(Attributes.RECALLED_TO_FOUNDER_IMMUNE, false)).isFalse();

        // Turn 2: Still controls 3 Brujah (b2, b3, b4) -> burns cap 7 Theo Bell -> permanently immune!
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "101566:burn_vampire", t.alice(), recalled);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, b4);
        assertThat(b4.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().optionalBoolean(Attributes.RECALLED_TO_FOUNDER_IMMUNE, false)).isTrue();

        // Even if Alice gets 3+ Brujah again on Turn 3, Alice ignores Recalled to the Founder
        t.spawnVampire(t.alice(), VAMP_BRUJAH_2A, 2);
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
        assertThat(t.isProvidedUsable(recalled, "101566:burn_vampire", t.alice())).isFalse();
        assertThat(b2.isInReadyRegion()).isTrue();
        assertThat(b3.isInReadyRegion()).isTrue();
    }

    @Test
    void thirstBurnsBloodAfterMinionPhaseFromLowCapNonHuntersAndRespectsAttemptedHunt() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.spawnInPlayCard(t.bob(), "101974"); // Thirst (Gehenna #1)
        t.spawnInPlayCard(t.bob(), "100215"); // Gehenna #2
        t.spawnInPlayCard(t.bob(), "100248"); // Gehenna #3 -> cap < 3 affected!

        CardView hunter = t.spawnVampire(t.alice(), VAMP_BRUJAH_2A, 1);     // cap 2 < 3, will hunt (1 -> 2)
        CardView lazy = t.spawnVampire(t.alice(), VAMP_BRUJAH_2B, 2);       // cap 2 < 3, won't hunt
        CardView cap3Vamp = t.spawnVampire(t.alice(), VAMP_BRUJAH_3, 3);    // cap 3 NOT < 3

        t.enterMinionPhase(t.alice());
        // hunter declares a hunt (even if blocked, per [LSJ 20050727] avoids Thirst!)
        t.chooseAction(t.alice(), StandardGameActions.HUNT, hunter, hunter);
        t.resolveCurrentActionUnblocked();

        // End Alice's minion phase -> Thirst fires
        t.chooseAction(t.alice(), StandardGameActions.END_PHASE, t.alice());
        assertThat(t.game().view().phase()).isEqualTo(Phase.INFLUENCE);

        assertThat(hunter.blood()).isEqualTo(2);     // hunted (1 -> 2) -> spared
        assertThat(lazy.blood()).isEqualTo(1);       // cap 2 < 3 and did not hunt -> burned 1 blood
        assertThat(cap3Vamp.blood()).isEqualTo(3);   // cap 3 not < 3 -> spared
    }

    @Test
    void theUncoilingBurnsRandomEventInControllerDiscardAndOtherPlayerCanPayXPoolToBurnIt() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView uncoiling = t.spawnInPlayCard(t.alice(), "102057");
        CardView otherEvent = t.spawnInPlayCard(t.bob(), "100215");

        // Controller's discard phase: mandatory burn another event at random
        t.enterDiscardPhase(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "102057:burn_random_event", t.alice(), uncoiling);
        assertThat(otherEvent.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(uncoiling.isInPlay()).isTrue();

        // Spawn 2 other events in play -> Bob can spend 1 discard action + 2 pool to burn The Uncoiling
        t.spawnInPlayCard(t.carol(), "100248");
        t.spawnInPlayCard(t.carol(), "100581");
        t.advanceToNextUnlock(t.bob());
        t.enterDiscardPhase(t.bob());
        int bobPoolBefore = t.bob().pool();
        assertThat(t.isProvidedUsable(uncoiling, "102057:burn_uncoiling", t.bob())).isTrue();

        t.chooseAction(t.bob(), "102057:burn_uncoiling", t.bob(), uncoiling);
        assertThat(uncoiling.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(t.bob().discardActions()).isEqualTo(0);
    }

    @Test
    void waitingGameDecrementsOnNonAnarchActionsBurnsAtZeroAndForcesAnarchAndAllyUnlockEffects() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView waitingGame = t.spawnHandCard(t.alice(), "102136");
        CardView nonAnarch = t.spawnVampire(t.alice(), VAMP_BRUJAH_7, 5);
        CardView anarch1 = t.spawnVampire(t.bob(), VAMP_BRUJAH_2A, 2);
        anarch1.set(Attributes.SECT, Sect.ANARCH.name());
        CardView anarch2 = t.spawnVampire(t.carol(), VAMP_BRUJAH_2B, 2);
        anarch2.set(Attributes.SECT, Sect.ANARCH.name());
        CardView ally = t.spawnAlly(t.bob(), ALLY_WAR_GHOUL, 2);

        // Play Waiting Game -> enters with 10 counters
        t.enterDiscardPhase(t.alice());
        t.chooseAction(t.alice(), "102136", t.alice(), waitingGame);
        t.passCancelWindow();
        assertThat(waitingGame.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(10);

        // Controller's unlock phase: ally burns 1 life, anarch1 burns 1 blood, anarch2 becomes Camarilla
        t.advanceToNextUnlock(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.chooseAction(t.alice(), "102136:unlock_effect", t.alice(), waitingGame);
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        for (int i = 0; i < 2; i++) {
            GameActionView prompt = t.game().view().currentGameAction().orElseThrow();
            assertThat(prompt.definition().id()).isEqualTo(EventCardsWave2.WAITING_GAME_ANARCH_DECISION);
            UUID targetVamp = prompt.optionalId(Attributes.TARGET_MINION).orElseThrow();
            if (targetVamp.equals(anarch1.id())) {
                t.provideArg(t.bob(), Attributes.OPTION, "BURN_BLOOD");
            } else {
                t.provideArg(t.carol(), Attributes.OPTION, "BECOME_CAMARILLA");
            }
        }
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(anarch1.blood()).isEqualTo(1);
        assertThat(anarch1.optionalString(Attributes.SECT).orElse("")).isEqualTo(Sect.ANARCH.name());
        assertThat(anarch2.blood()).isEqualTo(2);
        assertThat(anarch2.optionalString(Attributes.SECT).orElse("")).isEqualTo(Sect.CAMARILLA.name());

        // Non-Anarch vampire takes an action -> decrements counter; Anarch taking an action does NOT
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), anarch1);
        t.resolveCurrentActionUnblocked();
        assertThat(waitingGame.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(10);

        waitingGame.set(Attributes.COUNTERS, 1);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), nonAnarch);
        assertThat(waitingGame.region()).isEqualTo(Region.ASH_HEAP);
    }
}
