package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ClientEntity;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for New Blood II (NB2) — Brujah (NB2:PB) cards:
 * Make the Misere (101147), Open War (101324), Stolen Police Cruiser (101872),
 * Brujah Debate (100260), Libertas (101100), New Carthage (101277),
 * and Neonate Breach (101271).
 */
class NewBlood2BrujahTest {

    // Atiena (G6): Brujah, Cap 6, Anarch Baron, obf pot pre CEL
    private static final String ATIENA = "201579";
    // Leumeah (G6): Brujah, Cap 6, Anarch Baron, cel for pot PRE
    private static final String LEUMEAH = "201526";
    // Rayne (G6): Brujah, Cap 2, Anarch (untitled), pot
    private static final String RAYNE = "201610";
    // Alexa Draper (G6): Ventrue, Cap 8, Camarilla Prince, for pot DOM PRE
    private static final String ALEXA = "201529";
    // Adri, The Seeker (G6): Ravnos, Cap 2, Independent
    private static final String ADRI = "200015";
    // Aggressive Corpse (Ally)
    private static final String ALLY = "102286";
    // The Barrens (Location)
    private static final String THE_BARRENS = "100135";
    // Unlicensed Taxicab (Vehicle)
    private static final String TAXICAB = "102078";
    // Deflection ([dom] reaction, 1 blood)
    private static final String DEFLECTION = "100518";
    // Majesty ([pre] combat, 0 blood)
    private static final String MAJESTY = "101144";
    // Govern the Unaligned ([dom] action, 1 blood)
    private static final String GOVERN = "100845";
    // Kine Resources Contested (Political Action)
    private static final String KINE_RESOURCES = "101056";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allBrujahBatch2CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of(
                "101147", "101324", "101872", "100260", "101100", "101277", "101271")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void makeTheMisereMultiDisciplineGrantsStealthManeuverAndStrength() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        alexa.set(Attributes.LOCKED, true);
        CardView misere = t.spawnHandCard(t.alice(), "101147");

        t.enterMinionPhase(t.alice());
        // Select cel + obf + pot via multi-discipline argument
        t.playCardAction(t.alice(), misere, 0, atiena,
                Arg.of(Attributes.EFFECT_DISCIPLINES, "cel,obf,pot"),
                Arg.of(Attributes.TARGET_MINION, alexa.id()));
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(1);

        t.resolveCurrentActionUnblocked();
        CombatView combat = t.currentCombat();
        assertThat(combat.isCombatant(atiena.id())).isTrue();
        assertThat(combat.isCombatant(alexa.id())).isTrue();
        assertThat(combat.effectiveStrength(atiena.id())).isEqualTo(2);

        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        List<CombatView.AvailableManeuver> maneuvers = combat.availableManeuverGrants(atiena.id());
        assertThat(maneuvers).anyMatch(m -> "101147:maneuver".equals(m.grant().grantId()));
        CombatView.AvailableManeuver grant = maneuvers.stream()
                .filter(m -> "101147:maneuver".equals(m.grant().grantId()))
                .findFirst().orElseThrow();
        combat.declareManeuver(t.alice().id(), grant.sourceId(), grant.grant().grantId(), CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
    }

    @Test
    void makeTheMisereFizzlesIfTargetUnlockedBeforeResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        alexa.set(Attributes.LOCKED, true);
        CardView misere = t.spawnHandCard(t.alice(), "101147");

        t.enterMinionPhase(t.alice());
        // Select cel via multi-discipline argument
        t.playCardAction(t.alice(), misere, 0, atiena,
                Arg.of(Attributes.EFFECT_DISCIPLINES, "cel"),
                Arg.of(Attributes.TARGET_MINION, alexa.id()));
        // Target becomes unlocked before unblocked resolution
        alexa.set(Attributes.LOCKED, false);

        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void openWarOncePerGameAndProvidesEnterCombatBurnLocationAndCounters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView rayne = t.spawnVampire(t.alice(), RAYNE, 2);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView barrens = t.spawnHandCard(t.bob(), THE_BARRENS);
        barrens.moveTo(Region.IN_PLAY);
        t.game().reconcile();

        CardView openWar1 = t.spawnHandCard(t.alice(), "101324");
        CardView openWar2 = t.spawnHandCard(t.alice(), "101324");

        // Baron Atiena plays Open War at +1 stealth
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), openWar1, 0, atiena);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(openWar1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.game().view().optionalBoolean(Attributes.OPEN_WAR_PLAYED, false)).isTrue();

        // Second Open War cannot be played in the same game
        atiena.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(openWar2, atiena)).isEmpty();

        // Anarch Rayne uses Open War: Enter Combat against Alexa
        t.playAction(t.alice(), "101324:enter_combat", rayne, openWar1,
                Arg.of(Attributes.TARGET_MINION, alexa.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.resolveHandStrikeCombat();

        // Anarch Atiena uses Open War: Burn Location targeting Bob's The Barrens (costs 2 pool)
        int alicePoolBeforeBurn = t.alice().pool();
        t.playAction(t.alice(), "101324:burn_location", atiena, openWar1,
                Arg.of(Attributes.TARGET_CARD, barrens.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(barrens.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeBurn - 2);

        // Master phase: move 4 pool counters onto Open War -> burns and grants 4 pool
        t.enterMasterPhase(t.alice(), 4);
        int poolStart = t.alice().pool();
        for (int i = 1; i <= 3; i++) {
            t.playAction(t.alice(), "101324:add_counter", t.alice(), openWar1);
            assertThat(openWar1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(i);
            assertThat(openWar1.region()).isEqualTo(Region.IN_PLAY);
        }
        assertThat(t.alice().pool()).isEqualTo(poolStart - 3);
        t.playAction(t.alice(), "101324:add_counter", t.alice(), openWar1);
        assertThat(openWar1.region()).isEqualTo(Region.ASH_HEAP);
        // Paid 4 total across 4 actions, then gained 4 back -> net 0
        assertThat(t.alice().pool()).isEqualTo(poolStart);
    }

    @Test
    void stolenPoliceCruiserBleedInterceptMaxOneVehicleAndBurnSkipsNextUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView rayne = t.spawnVampire(t.bob(), RAYNE, 2);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView ally = t.spawnAlly(t.bob(), ALLY, 2);
        rayne.set(Attributes.INTERCEPT, 1);
        alexa.set(Attributes.INTERCEPT, 1);
        ally.set(Attributes.INTERCEPT, 1);

        CardView cruiser = t.spawnHandCard(t.alice(), "101872");
        CardView taxicab = t.spawnHandCard(t.alice(), TAXICAB);

        // Equip Stolen Police Cruiser on Anarch Atiena
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), cruiser, 0, atiena);
        t.resolveCurrentActionUnblocked();
        assertThat(cruiser.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cruiser.attachedToId()).contains(atiena.id());

        // Minion can have only 1 vehicle
        atiena.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(taxicab, atiena)).isEmpty();

        // +1 bleed for Anarch host, -1 intercept for allies & younger vampires, 0 penalty for older vampires
        t.declareBleed(t.alice(), atiena);
        ActionView bleed = t.currentAction();
        assertThat(bleed.bleedAmount()).isEqualTo(2);

        // Ally tries to block -> intercept 1 - 1 = 0
        t.passActionImpulse(t.alice());
        bleed.declareBlock(t.bob().id(), ally.id());
        assertThat(bleed.intercept()).isEqualTo(0);
        // Give Atiena +1 stealth so 0 intercept fails to block, returning to SELECT_BLOCKERS
        bleed.set(Attributes.STEALTH, 1);
        t.ceaseBlock(t.bob()); // ally fails block (0 < 1)

        // Younger vampire Rayne (Cap 2 < Cap 6) tries to block -> intercept 1 - 1 = 0
        t.passActionImpulseTo(t.bob());
        bleed.declareBlock(t.bob().id(), rayne.id());
        assertThat(bleed.intercept()).isEqualTo(0);
        t.ceaseBlock(t.bob()); // Rayne fails block (0 < 1)

        // Older vampire Alexa (Cap 8 > Cap 6) tries to block -> keeps intercept 1
        t.passActionImpulseTo(t.bob());
        bleed.declareBlock(t.bob().id(), alexa.id());
        assertThat(bleed.intercept()).isEqualTo(1);
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice()); // Alexa blocks (1 >= 1)
        t.passActionImpulse(t.bob());
        t.resolveHandStrikeCombat();

        // Bob's vampire burns Stolen Police Cruiser (1 pool) -> Atiena locked & skips next unlock phase
        atiena.set(Attributes.LOCKED, false);
        alexa.set(Attributes.LOCKED, false);
        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101872:burn", alexa, cruiser);
        t.resolveCurrentActionUnblocked();
        assertThat(cruiser.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(atiena.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(atiena.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // Next unlock phase: Atiena does NOT unlock (skip-next-unlock flag consumed)
        t.advanceToNextUnlock(t.alice());
        assertThat(atiena.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(atiena.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isFalse();

        // Following unlock phase: Atiena unlocks normally
        t.advanceToNextUnlock(t.alice());
        assertThat(atiena.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void brujahDebateMandatoryLockOldestStrengthManeuverAndNonVentrueBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView leumeah = t.spawnVampire(t.alice(), LEUMEAH, 6);
        CardView rayne = t.spawnVampire(t.alice(), RAYNE, 2);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView adri = t.spawnVampire(t.bob(), ADRI, 2);
        CardView debate = t.spawnHandCard(t.alice(), "100260");

        // Play Brujah Debate (1 pool)
        int alicePoolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), debate);
        assertThat(debate.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Mandatory lock of one of the oldest Brujah (Atiena or Leumeah, both Cap 6; NOT Rayne Cap 2)
        assertThat(t.alice().hasMandatoryGameActions()).isTrue();
        // Can lock an already-locked oldest Brujah per ruling [LSJ 20010508]
        leumeah.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "100260:lock_brujah", t.alice(), debate,
                Arg.of(Attributes.TARGET_MINION, leumeah.id()));
        assertThat(t.alice().hasMandatoryGameActions()).isFalse();
        assertThat(atiena.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(rayne.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Outside combat: Brujah gets +1 strength with explanation; non-Brujah does not
        Value<Integer> atienaStr = atiena.integerValue(Attributes.STRENGTH, 1);
        assertThat(atienaStr.value()).isEqualTo(2);
        assertThat(atienaStr.descriptions()).contains("+1 strength from Brujah Debate");
        assertThat(alexa.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // Combat: Brujah gets +1 strength (no double counting) and 1 optional maneuver; non-Brujah does not
        t.enterMinionPhase(t.alice());
        t.startStandaloneCombat(atiena, alexa);
        CombatView combat = t.currentCombat();
        assertThat(combat.effectiveStrength(atiena.id())).isEqualTo(2);
        assertThat(combat.effectiveStrength(alexa.id())).isEqualTo(1);

        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        List<CombatView.AvailableManeuver> atienaManeuvers = combat.availableManeuverGrants(atiena.id());
        assertThat(atienaManeuvers).anyMatch(m -> "100260:maneuver".equals(m.grant().grantId()));
        assertThat(combat.availableManeuverGrants(alexa.id())).isEmpty();
        combat.declareManeuver(t.alice().id(), debate.id(), "100260:maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();

        // Ventrue cannot burn Brujah Debate; non-Ventrue minion (Adri) can
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("100260:burn").isAssignable(t.game(), alexa)).isFalse();
        assertThat(isUsable(t, "100260:burn", adri, debate)).isTrue();
        t.playAction(t.bob(), "100260:burn", adri, debate);
        t.resolveCurrentActionUnblocked();
        assertThat(debate.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(atiena.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
    }

    @Test
    void libertasForbidsAllyBlocksAndAddsDomPreBloodSurcharge() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView ally = t.spawnAlly(t.bob(), ALLY, 2);
        CardView libertas = t.spawnHandCard(t.alice(), "101100");
        CardView deflection = t.spawnHandCard(t.bob(), DEFLECTION);
        CardView majesty = t.spawnHandCard(t.bob(), MAJESTY);
        CardView atienaMajesty = t.spawnHandCard(t.alice(), MAJESTY);
        CardView govern = t.spawnHandCard(t.bob(), GOVERN);

        // Attach Libertas to Anarch Atiena (1 pool)
        int alicePool = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), libertas, Arg.of(Attributes.TARGET_MINION, atiena.id()));
        assertThat(libertas.region()).isEqualTo(Region.IN_PLAY);
        assertThat(libertas.attachedToId()).contains(atiena.id());
        assertThat(t.alice().pool()).isEqualTo(alicePool - 1);

        // When Atiena acts: Ally cannot block, and Deflection ([dom]) costs Alexa +1 blood (2 total)
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), atiena);
        ActionView bleed = t.currentAction();
        assertThat(bleed.isBlockingForbidden(ally)).isTrue();
        assertThat(bleed.isBlockingForbidden(alexa)).isFalse();

        CostContext deflectionCtx = new CostContext(
                t.game(), deflection.card(), deflection, GameActionType.REACTION,
                alexa, t.bob(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(deflectionCtx).bloodCost()).isEqualTo(2);
        // Host Anarch Atiena pays NO surcharge on her own [pre] cards
        CostContext hostMajestyCtx = new CostContext(
                t.game(), atienaMajesty.card(), atienaMajesty, GameActionType.COMBAT,
                atiena, t.alice(), null, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(hostMajestyCtx).bloodCost()).isEqualTo(0);

        // Alexa blocks -> combat begins -> Alexa plays Majesty ([pre], printed 1 blood) and pays 2 blood (1 + 1)
        t.passActionImpulse(t.alice());
        bleed.declareBlock(t.bob().id(), alexa.id());
        t.passAllActionImpulse();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        int alexaBloodBeforeMajesty = alexa.optionalInteger(Attributes.BLOOD, 0);
        t.playCardAction(t.bob(), majesty, 0, alexa);
        assertThat(alexa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(alexaBloodBeforeMajesty - 2);
        t.finishCombat();

        // Ruling [LSJ 20080818]: surcharge applies while Atiena is attempting to block,
        // NOT after Atiena fails to block (so Govern the Unaligned costs its printed 1 blood)
        atiena.set(Attributes.LOCKED, false);
        alexa.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.playCardAction(t.bob(), govern, 0, alexa);
        ActionView governAction = t.currentAction();
        governAction.set(Attributes.STEALTH, 1);
        t.passActionImpulse(t.bob());
        governAction.declareBlock(t.alice().id(), atiena.id());

        CostContext governWhileBlocking = new CostContext(
                t.game(), govern.card(), govern, GameActionType.ACTION,
                alexa, t.bob(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(governWhileBlocking).bloodCost()).isEqualTo(2);

        int alexaBloodBeforeResolve = alexa.optionalInteger(Attributes.BLOOD, 0);
        t.passAllActionImpulse(); // Atiena fails to block (0 < 1)
        t.resolveCurrentActionUnblocked();
        // Paid only printed 1 blood, NOT 2
        assertThat(alexa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(alexaBloodBeforeResolve - 1);
    }

    @Test
    void newCarthageGivesTitledBrujahBleedAndVoteAndVentrueMinusVote() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        CardView rayne = t.spawnVampire(t.alice(), RAYNE, 2);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView newCarthage = t.spawnHandCard(t.alice(), "101277");
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        // Play New Carthage (3 pool, unique location)
        int alicePool = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), newCarthage);
        assertThat(newCarthage.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(alicePool - 3);

        // Card inspector / evaluatedAttributes reflect +1 bleed for titled Brujah even outside an action
        assertThat(atiena.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(atiena.integerValue(Attributes.BLEED_AMOUNT, 1).descriptions())
                .contains("+1 from New Carthage");
        assertThat(rayne.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        ClientGameUpdate update = ClientStateSerializer.builder().build()
                .project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        ClientEntity atienaDto = update.entities().stream()
                .filter(e -> atiena.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        ClientEntity rayneDto = update.entities().stream()
                .filter(e -> rayne.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(atienaDto.evaluatedAttributes().get(Attributes.BLEED_AMOUNT).value()).isEqualTo("2");
        assertThat(atienaDto.evaluatedAttributes().get(Attributes.BLEED_AMOUNT).explanations())
                .contains("+1 from New Carthage");
        assertThat(rayneDto.evaluatedAttributes().get(Attributes.BLEED_AMOUNT).value()).isEqualTo("1");

        // Titled Brujah (Atiena) gets +1 bleed (no double-count); untitled Brujah (Rayne) does not
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), atiena);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        assertThat(t.currentAction().bleedAmountExplanations()).contains("+1 from New Carthage");
        t.resolveCurrentActionUnblocked();

        t.declareBleed(t.alice(), rayne);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Referendum: Atiena (Baron 2 + 1 = 3 votes), Alexa (Ventrue Prince 2 - 1 = 1 vote)
        atiena.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), krc, 0, atiena);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + ":1," + t.bob().id() + ":3");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(atiena)).isEqualTo(3);
        assertThat(ref.totalVotesForMinion(rayne)).isEqualTo(0);
        assertThat(ref.totalVotesForMinion(alexa)).isEqualTo(1);
        t.resolveReferendumFor(t.alice(), atiena);
    }

    @Test
    void neonateBreachBurnsOneOrFourPoolBasedOnCapFourOrLessVampires() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView atiena = t.spawnVampire(t.alice(), ATIENA, 6);
        t.spawnVampire(t.bob(), RAYNE, 2); // Cap 2 <= 4
        t.spawnVampire(t.bob(), ALEXA, 8);
        t.spawnVampire(t.carol(), ALEXA, 8); // Only Cap 8 (> 4)
        CardView neonateBreach = t.spawnHandCard(t.alice(), "101271");

        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        int carolPoolBefore = t.carol().pool();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), neonateBreach, 0, atiena);
        t.resolveCurrentActionUnblocked();

        // Declare terms: choose Bob and Carol
        String chosen = t.bob().id() + "," + t.carol().id();
        t.provideArg(t.alice(), Attributes.TARGET_PLAYERS, chosen);
        t.resolveReferendumFor(t.alice(), atiena);

        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 4);
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 1);
    }
}
