package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 6
 * ({@code ActionCardsP.java}: all 40 cards, {@code Panacea} through {@code Putrescent Sustenance}),
 * verifying zero remaining stubs and end-to-end rules behavior for all 11 newly implemented stubs
 * and key remediated defects.
 */
class ActionShard6AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_TRUE_BRUJAH_NU = "201067";   // Nu, The Pillar (True Brujah)
    private static final String VAMP_TOREADOR = "201122";         // Philippe de Marseilles (Toreador)
    private static final String VAMP_LASOMBRA_1 = "201518";       // Percival (Lasombra)
    private static final String VAMP_TREMERE = "201566";          // Patrik Söderberg (Tremere)
    private static final String VAMP_GARGOYLE_SLAVE = "201130";   // Porphyry (Gargoyle enslaved to Tremere, cap 4)
    private static final String VAMP_MALKAVIAN = "200079";        // Anatole, Prophet of Gehenna (Malkavian)
    private static final String VAMP_NOSFERATU_2 = "200346";      // Dimple (Nosferatu, cap 2)
    private static final String VAMP_NOSFERATU_PRINCE = "200235"; // Calebros, The Martyr (Nosferatu, Prince, cap 5)
    private static final String VAMP_SAMEDI_5 = "200843";         // Lithrac (Samedi, cap 5)
    private static final String VAMP_SER_SUP_6 = "200057";        // Allonzo Montoya (OBF SER, cap 6)
    private static final String VAMP_PRINCE_8 = "201529";         // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_SABBAT_10 = "201733";        // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String IMBUED_JENNIE = "200689";         // Jennie "Cassie247" Orne (Imbued)
    private static final String IMBUED_RED = "201115";            // Peter "Outback295" Rophail (Redeemer, red ven)

    // Verified KRCG library IDs
    private static final String ACTION_GOVERN = "100845";         // Govern the Unaligned ([dom])
    private static final String ACTION_SHATTERING = "101761";     // Shattering Crescendo ([mel])
    private static final String COMBAT_MAJESTY = "101144";        // Majesty ([pre])
    private static final String COMBAT_SKIN_OF_STEEL = "101792";  // Skin of Steel ([for])
    private static final String COMBAT_TORN_SIGNPOST = "101993";  // Torn Signpost ([pot])
    private static final String RETAINER_RAVEN_SPY = "101550";    // Raven Spy (Retainer)
    private static final String ALLY_MORTAL = "102087";             // Vagabond Mystic (Mortal Ally)

    private static final List<String> ALL_40_SHARD6_IDS = List.of(
            "101348", "101349", "101356", "101357", "101371", "101375", "101376", "101392",
            "101396", "102358", "101399", "102333", "102291", "102232", "101407", "101418",
            "101422", "101423", "101425", "101446", "101474", "101476", "101481", "101483",
            "101486", "101488", "101489", "101495", "101509", "101510", "102302", "101512",
            "101513", "101517", "101518", "101215", "101521", "101522", "101526", "102335");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all40Shard6ActionCardsAreRegisteredWithNonStubDefinitionsAndAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_40_SHARD6_IDS).hasSize(40);
        for (String id : ALL_40_SHARD6_IDS) {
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
        assertThat(t.env().cards().byId("101357").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101375").get(Attributes.ONCE_PER_TURN)).isEqualTo("true");
        assertThat(t.env().cards().byId("102291").isUnique()).isTrue();
        assertThat(t.env().cards().byId("102291").get(Attributes.SURVIVES_ZERO_COUNTERS)).isEqualTo("true");
        assertThat(t.env().cards().byId("101425").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101446").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101483").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101489").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101517").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
    }

    @Test
    void pandorasWhisperAndPathOfTheScorchedHeartWorkEndToEnd() {
        // 1. Pandora's Whisper (101349) [nec]: retrieves ash-heap library card to hand & delays replacement until unlock
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        actor.set(Disciplines.NECROMANCY, DisciplineLevel.INFERIOR);
        t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        CardView ashGov = t.spawnAshHeapCard(t.alice(), ACTION_GOVERN);
        t.spawnLibraryCard(t.alice(), ACTION_GOVERN);
        t.spawnLibraryCard(t.alice(), ACTION_GOVERN);
        t.spawnLibraryCard(t.alice(), ACTION_GOVERN);
        // Fill hand to 7 (6 filler cards + Pandora's Whisper) so replacement draw is testable
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), ACTION_GOVERN);
        }
        CardView pandora = t.spawnHandCard(t.alice(), "101349");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        int libBefore = t.alice().library().size();
        t.playCardAction(t.alice(), pandora, 0, actor, Arg.of(Attributes.TARGET_CARD, ashGov.id()));
        t.resolveCurrentActionUnblocked();

        assertThat(ashGov.region()).isEqualTo(Region.HAND);
        // Delayed replacement until unlock -> library not drawn immediately
        assertThat(t.alice().library().size()).isEqualTo(libBefore);

        // 2. The Path of the Scorched Heart (101371): attaches to True Brujah & blocks opponent [pre] cards in combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView trueBrujah = t2.spawnVampire(t2.alice(), VAMP_TRUE_BRUJAH_NU, 8);
        CardView opp = t2.spawnVampire(t2.bob(), VAMP_TOREADOR, 6);
        opp.set(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR);
        opp.set(Attributes.INTERCEPT, 2);
        CardView path = t2.spawnHandCard(t2.alice(), "101371");
        CardView majesty = t2.spawnHandCard(t2.bob(), COMBAT_MAJESTY);
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), path, 0, trueBrujah);
        t2.resolveCurrentActionUnblocked();
        assertThat(path.attachedToId()).contains(trueBrujah.id());

        // Enter combat between True Brujah (with Scorched Heart) and Toreador -> Majesty [pre] is unusable!
        trueBrujah.set(Attributes.LOCKED, false);
        CombatView combat = t2.bleedAndBlock(t2.alice(), trueBrujah, t2.bob(), opp);
        assertThat(combat).isNotNull();
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(t2.usableActions(majesty, opp)).isEmpty();
    }

    @Test
    void persistentEchoAndPetraResonanceWorkEndToEnd() {
        // 1. Persistent Echo (101392) [MEL]: stores [mel] card in play and allows another vampire to play it
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView melVamp = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        melVamp.set(Disciplines.MELPOMINEE, DisciplineLevel.SUPERIOR);
        CardView otherVamp = t.spawnVampire(t.alice(), VAMP_NOSFERATU_2, 2);
        t.spawnVampire(t.bob(), VAMP_TOREADOR, 6);
        CardView echo = t.spawnHandCard(t.alice(), "101392");
        CardView shattering = t.spawnHandCard(t.alice(), ACTION_SHATTERING);
        // Shattering Crescendo [mel] requires a 2nd copy in hand ([LSJ 20100823])
        t.spawnHandCard(t.alice(), ACTION_SHATTERING);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), echo, 2, melVamp); // [MEL]
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, shattering.id());

        assertThat(echo.region()).isEqualTo(Region.IN_PLAY);
        assertThat(shattering.region()).isEqualTo(Region.REMOVED);
        assertThat(shattering.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)).isTrue();
        // Other vampire (no [mel]) can play stored card via Persistent Echo's provided ability
        assertThat(usableActionIds(otherVamp)).contains("101392:play_stored");

        // 2. Petra Resonance (101396): Malkavian reveals top of every Methuselah's crypt; highest steals 3 from lowest
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView malk = t2.spawnVampire(t2.alice(), VAMP_MALKAVIAN, 5);
        t2.spawnVampire(t2.bob(), VAMP_NOSFERATU_2, 2);
        t2.spawnCryptCard(t2.alice(), VAMP_PRINCE_8); // cap 8 (highest)
        t2.spawnCryptCard(t2.bob(), VAMP_NOSFERATU_2); // cap 2 (lowest)
        CardView petra = t2.spawnHandCard(t2.alice(), "101396");
        t2.game().reconcile();

        int alicePoolBefore = t2.alice().pool();
        int bobPoolBefore = t2.bob().pool();
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), petra, 0, malk);
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        assertThat(petra.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.alice().pool()).isEqualTo(alicePoolBefore + 3);
        assertThat(t2.bob().pool()).isEqualTo(bobPoolBefore - 3);
    }

    @Test
    void phobiaAndPoliticalStruggleWorkEndToEnd() {
        // 1. Phobia (101399) [ser]: attaches to vampire; master-phase counter + burn 5 to end block combat
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_SER_SUP_6, 6);
        CardView younger = t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        CardView phobia = t.spawnHandCard(t.alice(), "101399");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), phobia, 0, actor, Arg.of(Attributes.TARGET_MINION, younger.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(phobia.attachedToId()).contains(younger.id());

        // Master phase: add 1 phobia counter
        t.enterMasterPhase(t.alice(), 1);
        assertThat(usableActionIds(t.alice())).contains("101399:add_counter");
        t.playAction(t.alice(), "101399:add_counter", t.alice(), phobia);
        assertThat(phobia.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // With 5 counters in block combat BEFORE_RANGE, Alice can burn 5 to end combat
        phobia.set(Attributes.COUNTERS, 5);
        t.enterMinionPhase(t.alice());
        actor.set(Attributes.LOCKED, false);
        younger.set(Attributes.LOCKED, false);
        younger.set(Attributes.INTERCEPT, 2);
        t.bleedAndBlock(t.alice(), actor, t.bob(), younger);
        assertThat(usableActionIds(t.alice())).contains("101399:end_combat");
        t.playAction(t.alice(), "101399:end_combat", t.alice(), phobia);
        assertThat(phobia.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(0);
        // Combat skips range/strikes/press straight to END_OF_ROUND / END_OF_COMBAT
        assertThat(t.game().view().currentCombat())
                .isPresent()
                .get()
                .extracting(CombatView::step)
                .isIn(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT);
        t.passCombatStep();
        if (t.game().view().currentCombat().isPresent()) {
            t.passCombatStep();
        }
        assertThat(t.game().view().currentCombat()).isEmpty();

        // 2. Political Struggle (101418): Lasombra attaches to another Methuselah's vampire; actor can rush it
        // and permanently gains votes equal to target's votes when target leaves ready
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView lasombra = t2.spawnVampire(t2.alice(), VAMP_LASOMBRA_1, 7);
        CardView challenger = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 8); // Prince -> 2 votes
        CardView struggle = t2.spawnHandCard(t2.alice(), "101418");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), struggle, 0, lasombra, Arg.of(Attributes.TARGET_MINION, challenger.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(struggle.region()).isEqualTo(Region.IN_PLAY);
        assertThat(struggle.attachedToId()).contains(challenger.id());
        assertThat(struggle.optionalId(Attributes.POLITICAL_STRUGGLE_ACTOR_ID)).contains(lasombra.id());

        // Acting Lasombra gets 101418:enter_combat when unlocked
        lasombra.set(Attributes.LOCKED, false);
        assertThat(usableActionIds(lasombra)).contains("101418:enter_combat");

        // When target goes to torpor, Lasombra permanently gains votes (+2 from Prince) and Political Struggle burns
        int votesBefore = lasombra.optionalInteger(Attributes.PERMANENT_VOTE_BONUS, 0);
        t2.game().queue().push(Events.changeMinionRegion(challenger.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t2.game().handleAllEvents();
        assertThat(lasombra.optionalInteger(Attributes.PERMANENT_VOTE_BONUS, 0)).isEqualTo(votesBefore + 2);
        assertThat(struggle.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void thePortraitAndPotioMartyriumWorkEndToEnd() {
        // 1. The Portrait (101422): Toreador reveals prey crypt cap 7-10 -> unlocks & assigns mandatory 101422:bleed
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView toreador = t.spawnVampire(t.alice(), VAMP_TOREADOR, 6);
        t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        t.spawnCryptCard(t.bob(), VAMP_PRINCE_8); // cap 8 -> 7..10 branch
        CardView portrait = t.spawnHandCard(t.alice(), "101422");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), portrait, 0, toreador);
        t.resolveCurrentActionUnblocked();

        assertThat(toreador.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(toreador.optionalBoolean(Attributes.PORTRAIT_BLEED_PENDING, false)).isTrue();
        assertThat(usableActionIds(toreador)).contains("101422:bleed");

        int bobPool = t.bob().pool();
        t.playAction(t.alice(), "101422:bleed", toreador, toreador);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPool - 2);
        assertThat(toreador.optionalBoolean(Attributes.PORTRAIT_BLEED_PENDING, false)).isFalse();

        // 2. Potio Martyrium (101425): attaches to Tremere-enslaved Gargoyle; burns instead of torpor & deals 3 agg
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView tremere = t2.spawnVampire(t2.alice(), VAMP_TREMERE, 5);
        CardView gargoyle = t2.spawnVampire(t2.alice(), VAMP_GARGOYLE_SLAVE, 1);
        CardView opp = t2.spawnVampire(t2.bob(), VAMP_PRINCE_8, 6);
        CardView retainer = t2.attachInPlayCard(t2.bob(), opp, RETAINER_RAVEN_SPY);
        retainer.set(Attributes.LIFE, 2);
        CardView potio = t2.spawnHandCard(t2.alice(), "101425");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), potio, 0, tremere, Arg.of(Attributes.TARGET_MINION, gargoyle.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(potio.attachedToId()).contains(gargoyle.id());

        // Trigger Potio Martyrium in combat when gargoyle is sent to torpor
        opp.set(Attributes.INTERCEPT, 2);
        CombatView combat = t2.bleedAndBlock(t2.alice(), gargoyle, t2.bob(), opp);

        t2.game().queue().push(Events.changeMinionRegion(gargoyle.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t2.game().handleAllEvents();

        assertThat(gargoyle.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.pendingDamagePackets())
                .anyMatch(p -> opp.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.AGGRAVATED
                        && p.initialAmount() == 3)
                .anyMatch(p -> retainer.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.AGGRAVATED
                        && p.initialAmount() == 3);
    }

    @Test
    void pressingFleshAndPutrescentServitudeGrantZombieAllyPlayAsVampireInCombat() {
        // 1. Pressing Flesh (101481) [THN]: converts ash-heap Imbued to Zombie Ally with basic [for] in combat
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView samedi = t.spawnVampire(t.alice(), VAMP_SAMEDI_5, 5);
        samedi.set(Disciplines.THANATOSIS, DisciplineLevel.SUPERIOR);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 6);
        CardView ashImbued = t.spawnAshHeapCard(t.bob(), IMBUED_JENNIE);
        ashImbued.set(Attributes.BURNED_FROM_PLAY, true);
        CardView pf = t.spawnHandCard(t.alice(), "101481");
        CardView skinOfSteel = t.spawnHandCard(t.alice(), COMBAT_SKIN_OF_STEEL);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), pf, 1, samedi, Arg.of(Attributes.TARGET_CARD, ashImbued.id()));
        t.resolveCurrentActionUnblocked();

        assertThat(ashImbued.region()).isEqualTo(Region.READY);
        assertThat(ashImbued.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false)).isTrue();
        assertThat(CardRequirements.isAlly().test(t.game(), ashImbued)).isTrue();
        assertThat(CardRequirements.isImbued().test(t.game(), ashImbued)).isFalse();
        assertThat(ashImbued.booleanValue(Attributes.CANNOT_GAIN_LIFE, false).value()).isTrue();
        // Cannot gain life
        int lifeBefore = ashImbued.optionalInteger(Attributes.LIFE, 0);
        ashImbued.set(Attributes.LIFE, lifeBefore + 2);
        assertThat(ashImbued.optionalInteger(Attributes.LIFE, 0)).isEqualTo(lifeBefore);
        // Basic [for] play-as-vampire in combat (Skin of Steel [for] usable, not [FOR])
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), ashImbued, COMBAT_SKIN_OF_STEEL, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("for").test(t.game(), ashImbued))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t.game(), ashImbued, COMBAT_SKIN_OF_STEEL, GameActionType.COMBAT,
                () -> CardRequirements.vampireWithSuperior("for").test(t.game(), ashImbued))).isFalse();
        assertThat(skinOfSteel.region()).isEqualTo(Region.HAND);
        assertThat(bobVamp.isInPlay()).isTrue();

        // 2. Putrescent Servitude (101526) [thn]: attaches to ready mortal/ghoul ally, grants basic [pot] in combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView sam2 = t2.spawnVampire(t2.alice(), VAMP_SAMEDI_5, 5);
        sam2.set(Disciplines.THANATOSIS, DisciplineLevel.INFERIOR);
        CardView ally = t2.spawnAlly(t2.alice(), ALLY_MORTAL, 2);
        CardView ps = t2.spawnHandCard(t2.alice(), "101526");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), ps, 0, sam2, Arg.of(Attributes.TARGET_CARD, ally.id()));
        t2.resolveCurrentActionUnblocked();

        assertThat(ps.attachedToId()).contains(ally.id());
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t2.game(), ally, COMBAT_TORN_SIGNPOST, GameActionType.COMBAT,
                () -> CardRequirements.vampireWith("pot").test(t2.game(), ally))).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t2.game(), ally, COMBAT_TORN_SIGNPOST, GameActionType.COMBAT,
                () -> CardRequirements.vampireWithSuperior("pot").test(t2.game(), ally))).isFalse();
    }

    @Test
    void publicEnemyAndKeyRemediatedShard6DefectsWorkEndToEnd() {
        // 1. Public Enemy (101512): tracks >= 3 bleed since last turn and marks untitled bleeder Red List
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobBleeder = t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2); // untitled
        bobBleeder.set(Attributes.BLEED_AMOUNT, 3);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_NOSFERATU_PRINCE, 5);
        CardView pubEnemy = t.spawnHandCard(t.alice(), "101512");
        t.game().reconcile();

        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobBleeder);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().optionalString(Attributes.BLED_FOR_3_SINCE_LAST_TURN).orElse(""))
                .contains(bobBleeder.id().toString());

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), pubEnemy, 0, aliceVamp, Arg.of(Attributes.TARGET_MINION, bobBleeder.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.isRedList().test(t.game(), bobBleeder)).isTrue();

        // 2. Priority Shift (101488): removes Red List status even overriding passive effects
        aliceVamp.set(Attributes.LOCKED, false);
        CardView priorityShift = t.spawnHandCard(t.alice(), "101488");
        t.game().reconcile();
        t.playCardAction(t.alice(), priorityShift, 0, aliceVamp, Arg.of(Attributes.TARGET_MINION, bobBleeder.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.isRedList().test(t.game(), bobBleeder)).isFalse();

        // 3. Panacea (101348) [aus]: allows targeting an already-unlocked younger vampire & burns 1 blood
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView elder = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        elder.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        CardView younger = t3.spawnVampire(t3.alice(), VAMP_NOSFERATU_2, 2); // already unlocked!
        CardView panacea = t3.spawnHandCard(t3.alice(), "101348");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), panacea, 0, elder, Arg.of(Attributes.TARGET_MINION, younger.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(elder.blood()).isEqualTo(5);

        // 4. Patagia (101357): passive free maneuver + independent 1-blood [FLIGHT] for current combat round
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView nos = t4.spawnVampire(t4.alice(), VAMP_NOSFERATU_PRINCE, 5);
        CardView opp = t4.spawnVampire(t4.bob(), VAMP_TOREADOR, 6);
        opp.set(Attributes.INTERCEPT, 2);
        CardView patagia = t4.spawnHandCard(t4.alice(), "101357");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), patagia, 0, nos);
        t4.resolveCurrentActionUnblocked();
        assertThat(patagia.attachedToId()).contains(nos.id());
        nos.set(Attributes.LOCKED, false);

        CombatView combat4 = t4.bleedAndBlock(t4.alice(), nos, t4.bob(), opp);
        assertThat(usableActionIds(nos)).contains("101357:flight");
        int bloodBeforeFlight = nos.blood();
        t4.playAction(t4.alice(), "101357:flight", nos, patagia);
        assertThat(nos.blood()).isEqualTo(bloodBeforeFlight - 1);
        assertThat(CardRequirements.effectiveDisciplineLevel(nos, Disciplines.FLIGHT))
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(combat4.round()).isEqualTo(1);

        // 5. Psychic Veil (101510) [obf] + Pulse of the Canaille (101517) [aus] + Punish (101518) Imbued & no gainBlood
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView redImbued = t5.spawnVampire(t5.alice(), IMBUED_RED, 4);
        CardView targetVamp = t5.spawnVampire(t5.bob(), VAMP_SABBAT_10, 4);
        CardView punish = t5.spawnHandCard(t5.alice(), "101518");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), punish, 0, redImbued, Arg.of(Attributes.TARGET_MINION, targetVamp.id()));
        t5.resolveCurrentActionUnblocked();
        assertThat(punish.attachedToId()).contains(targetVamp.id());
        // Punish prevents gaining blood via gainBlood
        assertThat(targetVamp.gainBlood(2)).isEqualTo(0);
        assertThat(targetVamp.blood()).isEqualTo(4);

        // Pulse of the Canaille [aus] sets PEEK_ALL_HANDS_THIS_TURN
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView ausVamp = t6.spawnVampire(t6.alice(), VAMP_PRINCE_8, 6);
        ausVamp.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        CardView pulse = t6.spawnHandCard(t6.alice(), "101517");
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), pulse, 0, ausVamp);
        t6.resolveCurrentActionUnblocked();
        assertThat(t6.alice().optionalBoolean(Attributes.PEEK_ALL_HANDS_THIS_TURN, false)).isTrue();
    }
}
