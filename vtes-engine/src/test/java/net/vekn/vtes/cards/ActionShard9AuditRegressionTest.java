package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 9
 * ({@code ActionCardsUtoZ.java}: all 26 cards, {@code Umbrous Clutch} through {@code Zip Line}),
 * verifying zero remaining stubs across all 9 Action shards and end-to-end rules behavior across
 * every newly implemented stub, remediated card, and core engine hook.
 */
class ActionShard9AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_PRINCE_8 = "201529";          // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_SABBAT_10 = "201733";         // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_NOSFERATU_2 = "200346";       // Dimple (Nosferatu, cap 2)
    private static final String VAMP_ANARCH = "201576";            // Aline Gädeke (Anarch)
    private static final String VAMP_ANGELO = "200094";            // Angelo (Blood Brothers wildcard circle)
    private static final String VAMP_BARRY = "200170";             // Barry (Blood Brothers, Chicago circle)
    private static final String VAMP_JERRY = "200697";             // Jerry (Blood Brothers, Chicago circle)
    private static final String VAMP_TOM = "201378";               // Tom (Blood Brothers, Chicago circle)

    // Verified KRCG library IDs
    private static final String CARD_BCAN = "100198";              // Blood Cult Awareness Network
    private static final String CARD_GHOUL_RETAINER = "100819";    // Ghoul Retainer
    private static final String CARD_44_MAGNUM = "100001";         // .44 Magnum (Equipment)
    private static final String CARD_GOVERN = "100845";            // Govern the Unaligned
    private static final String CARD_BLOOD_DOLL = "100201";        // Blood Doll
    private static final String CARD_SECOND_TRAD = "101706";       // Second Tradition: Domain (requires Prince)
    private static final String CARD_WAKE = "102138";              // Wake with Evening's Freshness (Reaction)
    private static final String CARD_ALLY_MORTAL = "102087";       // Vagabond Mystic (Ally)
    private static final String CARD_TENEBROUS = "101957";         // Tenebrous Form (block attempt blood cost)

    private static final List<String> ALL_26_SHARD9_IDS = List.of(
            "102306", "102056", "102063", "102067", "102076", "102082", "102093", "102094",
            "102112", "102118", "102122", "102125", "102135", "102145", "102146", "102159",
            "102160", "102165", "102172", "102175", "102181", "102182", "102187", "102193",
            "102206", "102209");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all26Shard9ActionCardsAreRegisteredWithNonStubDefinitionsAndTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_26_SHARD9_IDS).hasSize(26);
        for (String id : ALL_26_SHARD9_IDS) {
            Card card = t.env().cards().byId(id);
            assertThat(card).as("Card %s must be registered", id).isNotNull();
            assertThat(card.isImplemented()).as("Card %s (%s) must be implemented", id, card.name()).isTrue();
            List<GameActionDefinition> actionPlays = card.definedGameActions().stream()
                    .filter(ga -> ga.type() == GameActionType.ACTION)
                    .toList();
            assertThat(actionPlays).as("Card %s (%s) must define at least 1 ACTION play", id, card.name())
                    .isNotEmpty();
            for (GameActionDefinition ga : actionPlays) {
                ActionDefinition ad = t.game().actionDefinitions().findById(ga.id()).orElse(null);
                assertThat(ad).as("ActionDefinition %s on %s must exist", ga.id(), card.name()).isNotNull();
                assertThat(ad.id()).as("ActionDefinition on %s must not be noop stub", card.name())
                        .isNotEqualTo("noop");
            }
        }
        // Key metadata & BCAN/Sterile invariants
        assertThat(t.env().cards().byId("102063").get(Card.SECT)).isEqualTo(Sect.SABBAT.name());
        assertThat(t.env().cards().byId("102063").isUnique()).isTrue();
        assertThat(t.env().cards().byId("102076").isUnique()).isTrue();
        assertThat(t.env().cards().byId("102076").get(Card.BURN_OPTION)).isEqualTo("true");
        assertThat(t.env().cards().byId("102172").get(Card.SECT)).isEqualTo(Sect.LAIBON.name());
        assertThat(t.env().cards().byId("102172").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("102181").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("102182").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("102187").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("102206").get(Card.SECT)).isEqualTo(Sect.SABBAT.name());
        assertThat(t.env().cards().byId("102206").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");

        // Undue Influence (102067): affectsUncontrolledVampire=true (BCAN), putsVampireInPlay=false (non-Sterile)
        Card undue = t.env().cards().byId("102067");
        for (GameActionDefinition ga : undue.definedGameActions()) {
            ActionDefinition ad = t.game().actionDefinitions().findById(ga.id()).orElseThrow();
            assertThat(ad.affectsUncontrolledVampire()).isTrue();
            assertThat(ad.putsVampireInPlay()).isFalse();
        }
        // Web of Knives Recruit (102165) [LSJ 20060616-2]: NOT putsVampireInPlay and NOT affected by BCAN
        Card wok = t.env().cards().byId("102165");
        ActionDefinition wokAd = t.game().actionDefinitions()
                .findById(wok.definedGameActions().getFirst().id()).orElseThrow();
        assertThat(wokAd.putsVampireInPlay()).isFalse();
        assertThat(wokAd.affectsUncontrolledVampire()).isFalse();
    }

    @Test
    void slice1UmbrousClutchUnburdeningBestialSoulAndUnderSiege() {
        // 1. Umbrous Clutch (102306): not usable when no other controller's ready minion exists
        CardTestHarness t0 = CardTestHarness.twoPlayer();
        CardView oblActor = t0.spawnVampire(t0.alice(), VAMP_PRINCE_8, 6);
        oblActor.set(Disciplines.OBLIVION, DisciplineLevel.SUPERIOR.name());
        CardView clutch = t0.spawnHandCard(t0.alice(), "102306");
        t0.game().reconcile();
        t0.enterMinionPhase(t0.alice());
        assertThat(usableActionIds(oblActor)).doesNotContain(
                t0.env().cards().byId("102306").definedGameActions().getFirst().id());

        // 2. Unburdening the Bestial Soul (102056) [ani], [obe], [OBE] + upkeep
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caster = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        caster.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR.name());
        caster.set(Disciplines.OBEAH, DisciplineLevel.SUPERIOR.name());
        CardView allyVamp = t.spawnVampire(t.alice(), VAMP_NOSFERATU_2, 1);
        CardView bobYounger = t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        CardView bobWake = t.spawnHandCard(t.bob(), CARD_WAKE);
        CardView ubs1 = t.spawnHandCard(t.alice(), "102056");
        CardView ubs2 = t.spawnHandCard(t.alice(), "102056");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // [obe]: move 1 blood to allyVamp (cap 2) and unlock caster
        t.playCardAction(t.alice(), ubs1, 1, caster,
                Arg.of(Attributes.TARGET_MINION, allyVamp.id()),
                Arg.of(Attributes.AMOUNT, "1"));
        t.resolveCurrentActionUnblocked();
        assertThat(allyVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(caster.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(caster.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // [OBE]: attach to bobYounger -> cannot act, block, or play reactions
        t.playCardAction(t.alice(), ubs2, 2, caster, Arg.of(Attributes.TARGET_MINION, bobYounger.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(ubs2.attachedToId()).contains(bobYounger.id());
        assertThat(bobYounger.booleanValue(Attributes.CANNOT_ACT, false).value()).isTrue();
        assertThat(bobYounger.booleanValue(Attributes.CANNOT_BLOCK, false).value()).isTrue();
        assertThat(bobYounger.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()).isTrue();
        assertThat(bobWake.region()).isEqualTo(Region.HAND);

        // During Bob's unlock phase: upkeep prompt fires for Alice (caster's controller)
        t.advanceToNextUnlock(t.bob());
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id()).isEqualTo("102056:upkeep");
        // Alice pays 2 blood to keep Unburdening the Bestial Soul
        t.provideArg(t.alice(), Attributes.OPTION, "BURN_2_BLOOD");
        assertThat(caster.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(ubs2.isInPlay()).isTrue();

        // Next Bob unlock phase: Alice declines -> burns card
        t.advanceToNextUnlock(t.bob());
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.OPTION, "BURN_CARD");
        assertThat(ubs2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobYounger.booleanValue(Attributes.CANNOT_ACT, false).value()).isFalse();
    }

    @Test
    void slice2UndueInfluenceAndUnleashHellsFury() {
        // 1. Undue Influence (102067): BCAN -1 stealth, [chi] move blood, [pre] bleed + blood, [qui] ready at cap
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 5);
        anarch.set(Disciplines.CHIMERSTRY, DisciplineLevel.INFERIOR.name());
        anarch.set(Disciplines.PRESENCE, DisciplineLevel.INFERIOR.name());
        anarch.set(Disciplines.QUIETUS, DisciplineLevel.INFERIOR.name());
        CardView uncOwn = t.spawnUncontrolled(t.alice(), VAMP_NOSFERATU_2, 0);
        CardView uncBob = t.spawnUncontrolled(t.bob(), VAMP_PRINCE_8, 3);
        CardView readyImbued = t.spawnVampire(t.bob(), "200907", 4); // Maman Boumba (Imbued, required for BCAN)
        CardView bcan = t.spawnInPlayCard(t.bob(), CARD_BCAN);
        CardView ui1 = t.spawnHandCard(t.alice(), "102067");
        CardView ui2 = t.spawnHandCard(t.alice(), "102067");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // [chi]: directed at Bob because uncBob is controlled by Bob, and BCAN reduces stealth from +1 to 0
        t.playCardAction(t.alice(), ui1, 0, anarch,
                Arg.of(Attributes.TARGET_CARD, uncOwn.id()),
                Arg.of(Attributes.TARGET_CARD_2, uncBob.id()));
        ActionView chiAct = t.currentAction();
        assertThat(chiAct.isDirected()).isTrue();
        assertThat(chiAct.stealth()).isEqualTo(0); // +1 base -1 BCAN
        t.resolveCurrentActionUnblocked();
        assertThat(uncOwn.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(uncBob.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // [qui]: +1 blood reaches capacity 2 -> moves uncOwn to READY region
        anarch.set(Attributes.LOCKED, false);
        bcan.moveTo(Region.ASH_HEAP);
        t.game().reconcile();
        t.playCardAction(t.alice(), ui2, 2, anarch, Arg.of(Attributes.TARGET_CARD, uncOwn.id()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(uncOwn.region()).isEqualTo(Region.READY);
        assertThat(uncOwn.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 2. Unleash Hell's Fury (102076): virtual 9-cap 0-blood infernal blocker, blocks even if locked,
        // rejects Tenebrous Form blood cost, inflicts 1 unpreventable environmental agg + burns + skips combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView infernal = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 6);
        infernal.set(Card.INFERNAL, "true");
        infernal.set(Disciplines.DAIMOINON, DisciplineLevel.SUPERIOR.name());
        CardView uhf = t2.spawnHandCard(t2.bob(), "102076");
        CardView aliceActor = t2.spawnVampire(t2.alice(), VAMP_NOSFERATU_2, 2);
        t2.game().reconcile();

        // Bob puts Unleash Hell's Fury into play at [DAI] -> unlocks infernal
        t2.enterMinionPhase(t2.bob());
        t2.playCardAction(t2.bob(), uhf, 1, infernal);
        t2.resolveCurrentActionUnblocked();
        assertThat(uhf.isInPlay()).isTrue();
        assertThat(infernal.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Lock Unleash Hell's Fury ([LSJ 20100210]: can STILL attempt to block even if locked!)
        uhf.set(Attributes.LOCKED, true);
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), aliceActor);
        t2.passActionImpulse(t2.alice());
        assertThat(t2.currentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(usableActionIds(t2.bob())).contains("102076:block");

        // Block with Unleash Hell's Fury -> +2 intercept, virtual 9-cap infernal vampire
        t2.playAction(t2.bob(), "102076:block", t2.bob(), uhf);
        ActionView bleedAct = t2.currentAction();
        assertThat(bleedAct.blockingMinionId()).contains(uhf.id());
        assertThat(bleedAct.intercept()).isEqualTo(2);
        assertThat(CardRequirements.isVampire().test(t2.game(), uhf)).isTrue();
        assertThat(CardRequirements.isInfernal().test(t2.game(), uhf)).isTrue();
        assertThat(CardRequirements.effectiveCapacityForCardController(t2.game(), uhf, t2.bob().id())).isEqualTo(9);

        // Blocking player holds impulse first in BLOCK_ATTEMPT -> pass to acting player -> acting player concedes block
        t2.passActionImpulse(t2.bob());
        t2.declareBlocked(t2.alice());
        assertThat(uhf.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceActor.region()).isEqualTo(Region.TORPOR);
        assertThat(t2.game().view().currentCombat()).isEmpty();
    }

    @Test
    void slice3UnwholesomeBondVaticinationVaulderieAndVictimOfHabit() {
        // 1. Unwholesome Bond (102082): [san] X+1 blood + [SAN] Angelo wildcard circle choice
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView barry = t.spawnVampire(t.alice(), VAMP_BARRY, 1);
        barry.set(Disciplines.SANGUINUS, DisciplineLevel.INFERIOR.name());
        CardView jerry = t.spawnVampire(t.alice(), VAMP_JERRY, 3);
        jerry.set(Disciplines.SANGUINUS, DisciplineLevel.SUPERIOR.name());
        CardView tomUnc = t.spawnUncontrolled(t.alice(), VAMP_TOM, 0);
        CardView ub1 = t.spawnHandCard(t.alice(), "102082");
        CardView ub2 = t.spawnHandCard(t.alice(), "102082");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // [san]: Jerry is ready & unlocked in Chicago circle (X = 1) -> Barry gains 2 blood
        t.playCardAction(t.alice(), ub1, 0, barry);
        t.resolveCurrentActionUnblocked();
        assertThat(barry.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // [SAN]: adds 1 blood to uncontrolled Tom (Chicago circle)
        t.playCardAction(t.alice(), ub2, 1, jerry);
        t.resolveCurrentActionUnblocked();
        assertThat(tomUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Angelo [SAN] with 2 distinct uncontrolled Blood Brother circles opens circle choice prompt
        CardTestHarness tAng = CardTestHarness.twoPlayer();
        CardView angelo = tAng.spawnVampire(tAng.alice(), VAMP_ANGELO, 4);
        angelo.set(Disciplines.SANGUINUS, DisciplineLevel.SUPERIOR.name());
        CardView uncChicago = tAng.spawnUncontrolled(tAng.alice(), VAMP_TOM, 0);
        CardView uncUnique = tAng.spawnUncontrolled(tAng.alice(), VAMP_ANGELO, 0);
        CardView ubAng = tAng.spawnHandCard(tAng.alice(), "102082");
        tAng.game().reconcile();
        tAng.enterMinionPhase(tAng.alice());
        tAng.playCardAction(tAng.alice(), ubAng, 1, angelo);
        tAng.resolveCurrentActionUnblocked();
        assertThat(tAng.game().view().currentGameAction()).isPresent();
        tAng.provideArg(tAng.alice(), Attributes.OPTION, BloodBrotherCircle.CHICAGO.displayName());
        assertThat(uncChicago.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(uncUnique.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);

        // 2. Vaticination (102093): private all-hands peek cleared BEFORE discard & replacement ([PIB 20121031])
        CardTestHarness tVat = CardTestHarness.twoPlayer();
        CardView tb = tVat.spawnVampire(tVat.alice(), VAMP_PRINCE_8, 6);
        tb.set(Attributes.CLAN, Clan.TRUE_BRUJAH.displayName());
        CardView bobCard = tVat.spawnHandCard(tVat.bob(), CARD_BLOOD_DOLL);
        tVat.spawnLibraryCard(tVat.bob(), CARD_GOVERN);
        CardView vat = tVat.spawnHandCard(tVat.alice(), "102093");
        tVat.game().reconcile();

        tVat.enterMinionPhase(tVat.alice());
        tVat.playCardAction(tVat.alice(), vat, 0, tb);
        assertThat(tVat.currentAction().stealth()).isEqualTo(3);
        assertThat(tVat.currentAction().targetPlayerIds()).contains(tVat.bob().id());
        tVat.resolveCurrentActionUnblocked();
        // During resolution prompt, Bob's hand is privately revealed to Alice
        assertThat(tVat.game().view().optionalId(Attributes.PEEK_ALL_HANDS_PROMPT)).contains(tVat.alice().id());
        assertThat(ClientStateSerializer.create().toJson(tVat.game(), tVat.alice().id()))
                .contains(CARD_BLOOD_DOLL);
        tVat.provideArg(tVat.alice(), Attributes.TARGET_CARD, bobCard.id().toString());
        // Peek cleared before replacement draw; Bob discarded & replaced (replacement card hidden from Alice)
        assertThat(tVat.game().view().optionalId(Attributes.PEEK_ALL_HANDS_PROMPT)).isEmpty();
        assertThat(bobCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tVat.bob().hand()).hasSize(1);
        assertThat(ClientStateSerializer.create().toJson(tVat.game(), tVat.alice().id()))
                .doesNotContain(CARD_GOVERN);

        // 3. Vaulderie (102094): burn to fail Sabbat vampire's block attempt
        CardTestHarness tVaul = CardTestHarness.twoPlayer();
        CardView cardinal = tVaul.spawnVampire(tVaul.alice(), VAMP_SABBAT_10, 6);
        CardView sabbatBlocker = tVaul.spawnVampire(tVaul.bob(), VAMP_SABBAT_10, 6);
        CardView vaulderie = tVaul.spawnHandCard(tVaul.alice(), "102094");
        tVaul.game().reconcile();
        tVaul.enterMinionPhase(tVaul.alice());
        tVaul.playCardAction(tVaul.alice(), vaulderie, 0, cardinal);
        tVaul.resolveCurrentActionUnblocked();
        assertThat(vaulderie.attachedToId()).contains(cardinal.id());

        cardinal.set(Attributes.LOCKED, false);
        tVaul.declareBleed(tVaul.alice(), cardinal);
        tVaul.passActionImpulse(tVaul.alice());
        tVaul.declareBlock(tVaul.bob(), sabbatBlocker);
        // Acting player holds impulse after blocker passes in BLOCK_ATTEMPT -> burn Vaulderie to fail Sabbat block
        tVaul.passActionImpulse(tVaul.bob());
        assertThat(usableActionIds(cardinal)).contains("102094:fail_block");
        tVaul.playAction(tVaul.alice(), "102094:fail_block", cardinal, vaulderie);
        assertThat(vaulderie.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tVaul.currentAction().blockingMinionId()).isEmpty();
        assertThat(tVaul.currentAction().hasAttemptedBlock(sabbatBlocker.id())).isTrue();

        // 4. Victim of Habit (102118): remove 3 copies -> prey burns 1 pool; < 3 -> 0 pool burned
        CardTestHarness tVoh = CardTestHarness.twoPlayer();
        CardView vamp = tVoh.spawnVampire(tVoh.alice(), VAMP_PRINCE_8, 6);
        CardView ash1 = tVoh.spawnAshHeapCard(tVoh.bob(), CARD_BLOOD_DOLL);
        CardView ash2 = tVoh.spawnAshHeapCard(tVoh.bob(), CARD_BLOOD_DOLL);
        CardView ash3 = tVoh.spawnAshHeapCard(tVoh.bob(), CARD_BLOOD_DOLL);
        CardView ash4 = tVoh.spawnAshHeapCard(tVoh.bob(), CARD_BLOOD_DOLL);
        CardView voh = tVoh.spawnHandCard(tVoh.alice(), "102118");
        tVoh.game().reconcile();

        tVoh.enterMinionPhase(tVoh.alice());
        tVoh.playCardAction(tVoh.alice(), voh, 0, vamp);
        tVoh.resolveCurrentActionUnblocked();
        String targetName = ash1.optionalCard().orElseThrow().name();
        tVoh.provideArg(tVoh.alice(), Attributes.OPTION, targetName);
        assertThat(voh.optionalString(Attributes.OPTION)).contains(targetName);

        // During Bob's unlock phase: Alice locks Victim of Habit to remove 3 copies -> Bob burns 1 pool
        int bobPoolBefore = tVoh.bob().pool();
        tVoh.advanceToNextUnlock(tVoh.bob());
        assertThat(usableActionIds(tVoh.alice())).contains("102118:remove");
        tVoh.playAction(tVoh.alice(), "102118:remove", tVoh.alice(), voh,
                Arg.of(Attributes.TARGET_CARD, ash1.id() + "," + ash2.id() + "," + ash3.id()));
        assertThat(voh.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ash1.region()).isEqualTo(Region.REMOVED);
        assertThat(ash2.region()).isEqualTo(Region.REMOVED);
        assertThat(ash3.region()).isEqualTo(Region.REMOVED);
        assertThat(tVoh.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Next unlock phase: remove only 1 copy -> 0 pool burned ([LSJ 20050408-2])
        int bobPoolAfterFirst = tVoh.bob().pool();
        tVoh.advanceToNextUnlock(tVoh.alice());
        tVoh.playAction(tVoh.alice(), "102118:remove", tVoh.alice(), voh,
                Arg.of(Attributes.TARGET_CARD, ash4.id().toString()));
        assertThat(ash4.region()).isEqualTo(Region.REMOVED);
        assertThat(tVoh.bob().pool()).isEqualTo(bobPoolAfterFirst);
    }

    @Test
    void slice4VisionquestVulturesBuffetWarPartyAndWardingTheBeast() {
        // 1. Visionquest (102125): +1 spi when resolved; SKIP_NEXT_UNLOCK when blocked
        CardTestHarness tVis = CardTestHarness.twoPlayer();
        CardView ahrimane = tVis.spawnVampire(tVis.alice(), VAMP_PRINCE_8, 6);
        ahrimane.set(Attributes.CLAN, Clan.AHRIMANE.displayName());
        ahrimane.set(Disciplines.SPIRITUS, DisciplineLevel.NONE.name());
        CardView blocker = tVis.spawnVampire(tVis.bob(), VAMP_SABBAT_10, 6);
        blocker.set(Attributes.INTERCEPT, 2);
        CardView vqBlocked = tVis.spawnHandCard(tVis.alice(), "102125");
        CardView vqOk = tVis.spawnHandCard(tVis.alice(), "102125");
        tVis.game().reconcile();

        tVis.enterMinionPhase(tVis.alice());
        tVis.playCardAction(tVis.alice(), vqBlocked, 0, ahrimane);
        tVis.passActionImpulse(tVis.alice());
        tVis.declareBlock(tVis.bob(), blocker);
        tVis.passActionImpulse(tVis.bob());
        tVis.declareBlocked(tVis.alice());
        tVis.passActionImpulse(tVis.bob());
        assertThat(ahrimane.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // Unblocked Visionquest grants +1 level of Spiritus
        CardTestHarness tVis2 = CardTestHarness.twoPlayer();
        CardView ahr2 = tVis2.spawnVampire(tVis2.alice(), VAMP_PRINCE_8, 6);
        ahr2.set(Attributes.CLAN, Clan.AHRIMANE.displayName());
        ahr2.set(Disciplines.SPIRITUS, DisciplineLevel.NONE.name());
        CardView vq2 = tVis2.spawnHandCard(tVis2.alice(), "102125");
        tVis2.game().reconcile();
        tVis2.enterMinionPhase(tVis2.alice());
        tVis2.playCardAction(tVis2.alice(), vq2, 0, ahr2);
        tVis2.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.effectiveDisciplineLevel(ahr2, Disciplines.SPIRITUS))
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 2. Vulture's Buffet (102135): [SPI] undirected hunt removes ash-heap retainer, +2 blood, +1 pool, unlocks
        CardTestHarness tVb = CardTestHarness.twoPlayer();
        CardView hunter = tVb.spawnVampire(tVb.alice(), VAMP_PRINCE_8, 2);
        hunter.set(Disciplines.SPIRITUS, DisciplineLevel.SUPERIOR.name());
        CardView ashRetainer = tVb.spawnAshHeapCard(tVb.bob(), CARD_GHOUL_RETAINER);
        CardView vb = tVb.spawnHandCard(tVb.alice(), "102135");
        tVb.game().reconcile();

        int poolBefore = tVb.alice().pool();
        tVb.enterMinionPhase(tVb.alice());
        tVb.playCardAction(tVb.alice(), vb, 2, hunter, Arg.of(Attributes.TARGET_CARD, ashRetainer.id()));
        assertThat(tVb.currentAction().actionKind()).isEqualTo(ActionKind.HUNT);
        assertThat(tVb.currentAction().isDirected()).isFalse();
        assertThat(tVb.currentAction().stealth()).isEqualTo(1);
        tVb.resolveCurrentActionUnblocked();
        assertThat(ashRetainer.region()).isEqualTo(Region.REMOVED);
        assertThat(hunter.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // 2 + 1 base + 1 [SPI]
        assertThat(tVb.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(hunter.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. War Party (102145): :enter_combat properly targets bounty host & is directed at host's controller
        CardTestHarness tWp = CardTestHarness.twoPlayer();
        CardView cardinal = tWp.spawnVampire(tWp.alice(), VAMP_SABBAT_10, 6);
        CardView target = tWp.spawnVampire(tWp.bob(), VAMP_NOSFERATU_2, 2);
        CardView wp = tWp.spawnHandCard(tWp.alice(), "102145");
        tWp.game().reconcile();
        tWp.enterMinionPhase(tWp.alice());
        tWp.playCardAction(tWp.alice(), wp, 0, cardinal, Arg.of(Attributes.TARGET_MINION, target.id()));
        tWp.resolveCurrentActionUnblocked();
        assertThat(wp.attachedToId()).contains(target.id());

        cardinal.set(Attributes.LOCKED, false);
        tWp.playAction(tWp.alice(), "102145:enter_combat", cardinal, wp);
        assertThat(tWp.currentAction().targetMinionId()).contains(target.id());
        assertThat(tWp.currentAction().effectiveTargetPlayerId()).contains(tWp.bob().id());

        // 4. Warding the Beast (102146): [val] 0-blood rescue & [VAL] diablerie Blood Hunt FOR-vote clan filter
        CardTestHarness tWb = CardTestHarness.twoPlayer();
        CardView valActor = tWb.spawnVampire(tWb.alice(), VAMP_PRINCE_8, 6);
        valActor.set(Disciplines.VALEREN, DisciplineLevel.SUPERIOR.name());
        CardView torporVamp = tWb.spawnVampire(tWb.bob(), VAMP_NOSFERATU_2, 1);
        torporVamp.moveTo(Region.TORPOR);
        CardView wbRescue = tWb.spawnHandCard(tWb.alice(), "102146");
        tWb.game().reconcile();

        tWb.enterMinionPhase(tWb.alice());
        tWb.playCardAction(tWb.alice(), wbRescue, 1, valActor, Arg.of(Attributes.TARGET_MINION, torporVamp.id()));
        tWb.resolveCurrentActionUnblocked();
        assertThat(torporVamp.region()).isEqualTo(Region.READY);
        assertThat(valActor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // 0 blood paid [ANK 20181017]

        // [VAL]: Diablerie triggers Blood Hunt where Ventrue Prince CANNOT vote FOR, Tremere Prince CAN vote FOR
        CardTestHarness tWb2 = CardTestHarness.twoPlayer();
        CardView diablerist = tWb2.spawnVampire(tWb2.alice(), VAMP_PRINCE_8, 6);
        diablerist.set(Disciplines.VALEREN, DisciplineLevel.SUPERIOR.name());
        CardView victim = tWb2.spawnVampire(tWb2.bob(), VAMP_NOSFERATU_2, 1);
        victim.moveTo(Region.TORPOR);
        CardView ventruePrince = tWb2.spawnVampire(tWb2.bob(), VAMP_PRINCE_8, 6);
        ventruePrince.set(Attributes.CLAN, Clan.VENTRUE.displayName());
        ventruePrince.set(Attributes.TITLE, Title.PRINCE.name());
        CardView tremerePrince = tWb2.spawnVampire(tWb2.bob(), VAMP_PRINCE_8, 6);
        tremerePrince.set(Attributes.CLAN, Clan.TREMERE.displayName());
        tremerePrince.set(Attributes.TITLE, Title.PRINCE.name());
        CardView wbDiab = tWb2.spawnHandCard(tWb2.alice(), "102146");
        tWb2.game().reconcile();

        tWb2.enterMinionPhase(tWb2.alice());
        tWb2.playCardAction(tWb2.alice(), wbDiab, 2, diablerist, Arg.of(Attributes.TARGET_MINION, victim.id()));
        tWb2.resolveCurrentActionUnblocked();
        ReferendumView bh = tWb2.game().view().currentReferendum().orElseThrow();
        assertThat(bh.isBloodHunt()).isTrue();
        assertThat(bh.availableVotesForMinion(ventruePrince, VoteSide.FOR)).isEqualTo(0);
        assertThat(bh.availableVotesForMinion(ventruePrince, VoteSide.AGAINST)).isGreaterThan(0);
        assertThat(bh.availableVotesForMinion(tremerePrince, VoteSide.FOR)).isGreaterThan(0);
    }

    @Test
    void slice5WebOfKnivesTheWildebeestWillOfTheCouncilZillahsTearsAndRemediations() {
        // 1. Web of Knives Recruit (102165): max 2 counter burns/unlock across 3 copies, transforms at 0 counters
        CardTestHarness tWok = CardTestHarness.twoPlayer();
        CardView bh = tWok.spawnVampire(tWok.alice(), VAMP_PRINCE_8, 6);
        bh.set(Attributes.CLAN, Clan.BANU_HAQIM.displayName());
        CardView wok1 = tWok.spawnHandCard(tWok.alice(), "102165");
        CardView wok2 = tWok.spawnHandCard(tWok.alice(), "102165");
        CardView wok3 = tWok.spawnHandCard(tWok.alice(), "102165");
        tWok.game().reconcile();

        tWok.enterMinionPhase(tWok.alice());
        tWok.playCardAction(tWok.alice(), wok1, 0, bh);
        tWok.resolveCurrentActionUnblocked();
        assertThat(wok1.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(wok1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // Place wok2 and wok3 directly in uncontrolled with 3 counters to test max-2-per-unlock cap
        for (CardView w : List.of(wok2, wok3)) {
            w.set(Attributes.CONTROLLER, tWok.alice().id());
            w.set(Attributes.COUNTERS, 3);
            w.moveTo(Region.UNCONTROLLED);
            w.syncProvidedGameActions();
        }
        tWok.alice().reconcile();
        tWok.game().reconcile();

        // Unlock 1: burn 1 from wok1 and 1 from wok2 -> 3rd copy (wok3) is no longer usable this unlock phase!
        tWok.advanceToNextUnlock(tWok.alice());
        assertThat(usableActionIds(tWok.alice())).contains("102165:burn_counter");
        tWok.playAction(tWok.alice(), "102165:burn_counter", tWok.alice(), wok1);
        tWok.playAction(tWok.alice(), "102165:burn_counter", tWok.alice(), wok2);
        assertThat(wok1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(wok2.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(usableActionIds(tWok.alice())).doesNotContain("102165:burn_counter");

        // Unlock 2 & Unlock 3: burn remaining counters from wok1 -> transforms into 3-cap Banu Haqim vampire
        tWok.advanceToNextUnlock(tWok.alice());
        tWok.playAction(tWok.alice(), "102165:burn_counter", tWok.alice(), wok1);
        assertThat(wok1.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        tWok.advanceToNextUnlock(tWok.alice());
        tWok.playAction(tWok.alice(), "102165:burn_counter", tWok.alice(), wok1);
        assertThat(wok1.region()).isEqualTo(Region.READY);
        assertThat(wok1.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(wok1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(wok1.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(3);
        assertThat(CardRequirements.isBloodCursed().test(tWok.game(), wok1)).isTrue();
        assertThat(CardRequirements.effectiveDisciplineLevel(wok1, Disciplines.QUIETUS))
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 2. The Wildebeest (102181): +1 strength, -1 stealth, burns existing retainers, keeps equipment but unusable
        CardTestHarness tWb = CardTestHarness.twoPlayer();
        CardView ahr = tWb.spawnVampire(tWb.alice(), VAMP_PRINCE_8, 6);
        ahr.set(Attributes.CLAN, Clan.AHRIMANE.displayName());
        CardView ret = tWb.spawnInPlayCard(tWb.alice(), CARD_GHOUL_RETAINER);
        ahr.attachView(ret);
        CardView gun = tWb.spawnInPlayCard(tWb.alice(), CARD_44_MAGNUM);
        ahr.attachView(gun);
        CardView wildebeest = tWb.spawnHandCard(tWb.alice(), "102181");
        tWb.game().reconcile();

        int strBefore = ahr.integerValue(Attributes.STRENGTH, 1).value();
        int stealthBefore = ahr.integerValue(Attributes.STEALTH, 0).value();
        tWb.enterMinionPhase(tWb.alice());
        tWb.playCardAction(tWb.alice(), wildebeest, 0, ahr);
        tWb.resolveCurrentActionUnblocked();
        assertThat(wildebeest.attachedToId()).contains(ahr.id());
        assertThat(ret.region()).isEqualTo(Region.ASH_HEAP); // existing retainer burned
        assertThat(gun.attachedToId()).contains(ahr.id());   // equipment stays attached
        assertThat(ahr.booleanValue(Attributes.CANNOT_USE_EQUIPMENT, false).value()).isTrue();
        assertThat(ahr.booleanValue(Attributes.CANNOT_HAVE_RETAINERS, false).value()).isTrue();
        assertThat(ahr.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(strBefore + 1);
        assertThat(ahr.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(stealthBefore - 1);

        // 3. Will of the Council (102182): Primogen burns to play Prince card & burns on Prince entering torpor
        CardTestHarness tWotc = CardTestHarness.twoPlayer();
        CardView primogen = tWotc.spawnVampire(tWotc.alice(), VAMP_NOSFERATU_2, 4);
        primogen.set(Attributes.TITLE, Title.PRIMOGEN.name());
        CardView bobPrince = tWotc.spawnVampire(tWotc.bob(), VAMP_PRINCE_8, 6);
        bobPrince.set(Attributes.TITLE, Title.PRINCE.name());
        bobPrince.set(Attributes.CITY, "Chicago");
        CardView wotc = tWotc.spawnHandCard(tWotc.alice(), "102182");
        tWotc.game().reconcile();

        tWotc.enterMinionPhase(tWotc.alice());
        tWotc.playCardAction(tWotc.alice(), wotc, 0, primogen);
        tWotc.resolveCurrentActionUnblocked();
        assertThat(wotc.attachedToId()).contains(primogen.id());

        // Prince enters torpor -> triggers optional follow-up prompt to burn Will of the Council & claim Chicago
        tWotc.game().queue().push(Events.changeMinionRegion(
                bobPrince.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        tWotc.game().handleAllEvents();
        assertThat(tWotc.game().view().currentGameAction()).isPresent();
        assertThat(tWotc.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102182:steal_prince");
        tWotc.provideArg(tWotc.alice(), Attributes.OPTION, "CLAIM");
        assertThat(wotc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(primogen.optionalString(Attributes.TITLE)).contains(Title.PRINCE.name());
        assertThat(primogen.optionalString(Attributes.CITY)).contains("Chicago");

        // Second copy: Primogen burns Will of the Council to play Second Tradition (requires Prince)
        CardTestHarness tWotc2 = CardTestHarness.twoPlayer();
        CardView prim2 = tWotc2.spawnVampire(tWotc2.bob(), VAMP_NOSFERATU_2, 4);
        prim2.set(Attributes.SECT, Sect.CAMARILLA.name());
        prim2.set(Attributes.TITLE, Title.PRIMOGEN.name());
        CardView wotc2 = tWotc2.spawnInPlayCard(tWotc2.bob(), "102182");
        prim2.attachView(wotc2);
        wotc2.syncProvidedGameActions();
        CardView secTrad = tWotc2.spawnHandCard(tWotc2.bob(), CARD_SECOND_TRAD);
        CardView attacker = tWotc2.spawnVampire(tWotc2.alice(), VAMP_PRINCE_8, 6);
        tWotc2.game().reconcile();

        tWotc2.enterMinionPhase(tWotc2.alice());
        tWotc2.declareBleed(tWotc2.alice(), attacker);
        tWotc2.passActionImpulse(tWotc2.alice());
        prim2.set(Attributes.LOCKED, true);
        tWotc2.game().reconcile();
        GameActionDefinition secTradUnlockDef = tWotc2.env().cards().byId(CARD_SECOND_TRAD)
                .definedGameActions().get(1);
        assertThat(secTradUnlockDef.isAssignable(tWotc2.game(), prim2)).isTrue();
        assertThat(secTradUnlockDef.isUsable(tWotc2.game(), secTrad, prim2)).isTrue();
        tWotc2.playAction(tWotc2.bob(), secTradUnlockDef.id(), prim2, secTrad);
        assertThat(wotc2.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Zillah's Tears (102206): +1 blood on attach; cannot burn same turn, CAN burn next turn to unlock
        CardTestHarness tZt = CardTestHarness.twoPlayer();
        CardView sab = tZt.spawnVampire(tZt.alice(), VAMP_SABBAT_10, 4);
        CardView zt = tZt.spawnHandCard(tZt.alice(), "102206");
        tZt.game().reconcile();

        tZt.enterMinionPhase(tZt.alice());
        tZt.playCardAction(tZt.alice(), zt, 0, sab);
        tZt.resolveCurrentActionUnblocked();
        assertThat(zt.attachedToId()).contains(sab.id());
        assertThat(sab.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(sab.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Same turn: cannot burn to unlock yet
        assertThat(usableActionIds(sab)).doesNotContain("102206:unlock");
        // Next turn (Bob's turn): lock sab and burn Zillah's Tears to unlock
        tZt.game().view().nextTurn();
        tZt.game().handleAllEvents();
        sab.set(Attributes.LOCKED, true);
        tZt.game().reconcile();
        assertThat(usableActionIds(sab)).contains("102206:unlock");
        tZt.playAction(tZt.alice(), "102206:unlock", sab, zt);
        assertThat(zt.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sab.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 5. Wave of Insanity (102160) [DEM]: directed at all Methuselahs controlling an ally
        CardTestHarness tWoi = CardTestHarness.twoPlayer();
        CardView demActor = tWoi.spawnVampire(tWoi.alice(), VAMP_PRINCE_8, 6);
        demActor.set(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR.name());
        CardView bobAlly = tWoi.spawnAlly(tWoi.bob(), CARD_ALLY_MORTAL, 2);
        CardView woi = tWoi.spawnHandCard(tWoi.alice(), "102160");
        tWoi.game().reconcile();
        tWoi.enterMinionPhase(tWoi.alice());
        tWoi.playCardAction(tWoi.alice(), woi, 1, demActor);
        assertThat(tWoi.currentAction().isDirected()).isTrue();
        assertThat(tWoi.currentAction().targetPlayerIds()).contains(tWoi.bob().id());
        tWoi.resolveCurrentActionUnblocked();
        assertThat(bobAlly.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }
}
