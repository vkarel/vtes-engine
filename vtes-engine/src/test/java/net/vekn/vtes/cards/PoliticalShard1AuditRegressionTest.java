package net.vekn.vtes.cards;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Political Actions Shard 1
 * ({@code PoliticalCardsAtoP.java}: 141 cards, {@code Alastor} through {@code Public Vilification}),
 * verifying every Shard 1 audit remediation end-to-end.
 */
class PoliticalShard1AuditRegressionTest {

    // Verified KRCG crypt card IDs (.cache/vtes.json)
    private static final String VAMP_PRINCE_8 = "201529";     // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_JUSTICAR_10 = "200060";  // Alonso Petrodon (Camarilla Nosferatu Justicar, cap 10)
    private static final String VAMP_CARDINAL_10 = "201733";  // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_PRIMOGEN_8 = "201787";   // Addison Payne (Camarilla Primogen, cap 8)
    private static final String VAMP_PRISCUS_10 = "200220";   // Bronwen (Sabbat Priscus, cap 10, PRE)
    private static final String VAMP_MAGAJI_10 = "200262";    // Cesewayo (Laibon Magaji, cap 10)
    private static final String VAMP_LAIBON_6 = "200008";     // Abiku (Laibon Osebo, cap 6)
    private static final String VAMP_BARON_8 = "201664";      // Adrino Manauara (Anarch Baron, cap 8)
    private static final String VAMP_PANDER_1 = "200090";     // Angela Decker (Sabbat Pander, cap 1, untitled)
    private static final String VAMP_SABBAT_4 = "200002";     // Aaron Bathurst (Sabbat, cap 4)
    private static final String VAMP_CAM_8 = "201623";        // Abraham DuSable (Camarilla, cap 8)
    private static final String VAMP_MINISTRY_4 = "200001";   // Aabbt Kindred (Ministry, cap 4)

    // Verified KRCG library card IDs
    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_JACKET = "101081";       // Leather Jacket (equipment, 1 pool)
    private static final String CARD_WARSAW = "102149";       // Warsaw Station (location)
    private static final String CARD_BLOOD_HUNT = "100202";   // Blood Hunt (Action)
    private static final String CARD_BEWITCHING = "100157";   // Bewitching Oration (Action Modifier, pre/PRE)
    private static final String CARD_PRAXIS_ATHENS = "101448";
    private static final String CARD_KINE_RESOURCES = "101056";

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void alastorSetsBloodCursedAndOptionalEquipmentSearchAndOncePerGameMetadata() {
        // 1. Alastor (100038): optional equipment search (declining still attaches) + BLOOD_CURSED
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView justicar = t.spawnVampire(t.alice(), VAMP_JUSTICAR_10, 6);
        CardView cam = t.spawnVampire(t.alice(), VAMP_CAM_8, 6);
        t.alice().set(Attributes.HAND_SIZE, 0);
        CardView equip = t.spawnLibraryCard(t.alice(), CARD_JACKET);
        CardView alastor = t.spawnHandCard(t.alice(), "100038");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100038", justicar, alastor);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, cam);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), justicar, VoteSide.FOR, 3);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        // Decline optional equipment selection (empty list)
        t.provideArg(t.alice(), Attributes.TARGET_CARD, "");
        t.passCancelWindow();

        assertThat(alastor.attachedToId()).contains(cam.id());
        assertThat(equip.region()).isEqualTo(Region.LIBRARY);
        assertThat(cam.booleanValue(Card.BLOOD_CURSED, false).value()).isTrue();
        // Hand provider guard: Alastor in play cannot be re-played as its referendum action
        assertThat(usableActionIds(justicar)).doesNotContain("100038");

        // 2. Metadata: Protect Thine Own (101499) is banned; Ancient Influence & Political Stranglehold oncePerGame
        assertThat(t.game().cards().byId("101499").isBanned()).isTrue();
        assertThat(Boolean.parseBoolean(t.game().cards().byId("100064").get(Attributes.ONCE_PER_GAME))).isTrue();
        assertThat(Boolean.parseBoolean(t.game().cards().byId("101417").get(Attributes.ONCE_PER_GAME))).isTrue();
    }

    @Test
    void autoDaFeAllowsBurnChoiceAndBeyondReproachRestrictsPrimogen() {
        // 1. Auto-da-fé (100116): controller can choose to burn vampire instead of paying pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView cardinal = t1.spawnVampire(t1.alice(), VAMP_CARDINAL_10, 6);
        CardView target = t1.spawnVampire(t1.bob(), VAMP_MINISTRY_4, 4);
        CardView adf = t1.spawnHandCard(t1.alice(), "100116");
        int bobPoolBefore = t1.bob().pool();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100116", cardinal, adf);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, target);
        t1.advanceReferendumTo(ReferendumState.POLLING);
        t1.castVotes(t1.alice(), cardinal, VoteSide.FOR, 3);
        t1.passReferendumImpulse(t1.alice());
        t1.passReferendumImpulse(t1.bob());
        t1.provideArg(t1.bob(), Attributes.OPTION, "BURN");
        t1.passCancelWindow();

        assertThat(target.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.bob().pool()).isEqualTo(bobPoolBefore);

        // 2. Beyond Reproach (100158): Primogen cannot attempt political actions & gets -1 vote in political actions
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView prince = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        CardView primogen = t2.spawnVampire(t2.bob(), VAMP_PRIMOGEN_8, 6);
        CardView br = t2.spawnHandCard(t2.alice(), "100158");
        CardView krcBob = t2.spawnHandCard(t2.bob(), CARD_KINE_RESOURCES);
        CardView krcAlice = t2.spawnHandCard(t2.alice(), CARD_KINE_RESOURCES);

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100158", prince, br);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), prince);
        assertThat(br.region()).isEqualTo(Region.IN_PLAY);

        // During Alice's next political action, Bob's Primogen (normally 1 vote) has 0 votes
        prince.set(Attributes.LOCKED, false);
        t2.playAction(t2.alice(), CARD_KINE_RESOURCES, prince, krcAlice);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.ALLOCATIONS, t2.alice().id() + "=2," + t2.bob().id() + "=2");
        t2.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t2.game().view().currentReferendum().orElseThrow();
        assertThat(ref.availableVotesForMinion(primogen)).isEqualTo(0);
        t2.resolveReferendumFor(t2.alice(), prince);

        // On Bob's turn, Primogen cannot call political action (Kine Resources Contested not usable)
        t2.advanceToNextUnlock(t2.bob());
        t2.enterMinionPhase(t2.bob());
        assertThat(usableActionIds(primogen)).doesNotContain(CARD_KINE_RESOURCES);
        assertThat(krcBob.region()).isEqualTo(Region.HAND);
    }

    @Test
    void bloodSiegeForbidsModifiersAndAllowsBurnBloodForVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView priscus = t.spawnVampire(t.alice(), VAMP_PRISCUS_10, 8);
        CardView sabbat = t.spawnVampire(t.alice(), VAMP_SABBAT_4, 4);
        CardView prince = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 6);
        CardView bs = t.spawnHandCard(t.alice(), "100210");
        CardView bewitching = t.spawnHandCard(t.alice(), CARD_BEWITCHING);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100210", priscus, bs);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, sabbat);
        t.provideArg(t.alice(), Attributes.TARGET_MINION_2, prince);
        t.advanceReferendumTo(ReferendumState.POLLING);

        // Action modifiers cannot be played during Blood Siege referendum
        assertThat(t.game().view().currentAction().orElseThrow()
                .optionalBoolean(Attributes.NO_ACTION_MODIFIERS, false)).isTrue();
        assertThat(usableActionIds(priscus)).doesNotContain(CARD_BEWITCHING);
        assertThat(bewitching.region()).isEqualTo(Region.HAND);

        // Alice can burn 1 blood on sabbat via 100210:burn_blood_for_vote to gain +1 vote
        t.playAction(t.alice(), "100210:burn_blood_for_vote", t.alice(), bs);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, sabbat);
        t.passCancelWindow();
        assertThat(sabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref.availableVotesForMinion(sabbat)).isEqualTo(1);
    }

    @Test
    void camarillaThreatAndMasqueradeEnforcementAndMeddlingOfSemsith() {
        // 1. Camarilla Threat (100285): +1 pool cost to use discard phase action
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView prince = t1.spawnVampire(t1.alice(), VAMP_PRINCE_8, 6);
        CardView ct = t1.spawnHandCard(t1.alice(), "100285");
        CardView handCard = t1.spawnHandCard(t1.alice(), CARD_BLOOD_DOLL);
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100285", prince, ct);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), prince);

        t1.enterDiscardPhase(t1.alice());
        int poolBeforeDiscard = t1.alice().pool();
        t1.chooseAction(t1.alice(), StandardGameActions.DISCARD_CARD, t1.alice());
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, handCard);
        t1.passCancelWindow();
        assertThat(t1.alice().pool()).isEqualTo(poolBeforeDiscard - 1);

        // 2. Masquerade Enforcement (101184): +1 pool when moving vampire from uncontrolled to controlled
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView p2 = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        CardView me = t2.spawnHandCard(t2.alice(), "101184");
        CardView unc = t2.spawnUncontrolled(t2.alice(), VAMP_PANDER_1, 1); // cap 1, full blood
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "101184", p2, me);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), p2);

        t2.enterPhase(t2.alice(), Phase.INFLUENCE);
        int poolBeforeInfluence = t2.alice().pool();
        t2.chooseAction(t2.alice(), StandardGameActions.INFLUENCE_OUT, unc);
        t2.passCancelWindow();
        assertThat(unc.region()).isEqualTo(Region.READY);
        assertThat(t2.alice().pool()).isEqualTo(poolBeforeInfluence - 1);

        // 3. The Meddling of Semsith (101192): chosen Methuselah does not replace cards during minion phase
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView p3 = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        CardView bobV = t3.spawnVampire(t3.bob(), VAMP_CAM_8, 6);
        CardView meddling = t3.spawnHandCard(t3.alice(), "101192");
        t3.spawnLibraryCard(t3.bob(), CARD_BLOOD_DOLL);
        t3.spawnLibraryCard(t3.bob(), CARD_BLOOD_DOLL);
        CardView bobPol = t3.spawnHandCard(t3.bob(), CARD_KINE_RESOURCES);
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "101192", p3, meddling);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_PLAYER, t3.bob());
        t3.resolveReferendumFor(t3.alice(), p3);

        // Advance to Bob's minion phase; Bob has 1 card in hand and plays it -> does NOT draw replacement
        t3.advanceToNextUnlock(t3.bob());
        t3.enterMinionPhase(t3.bob());
        int handBefore = t3.bob().hand().size();
        t3.playAction(t3.bob(), CARD_KINE_RESOURCES, bobV, bobPol);
        assertThat(t3.bob().hand().size()).isEqualTo(handBefore - 1);
    }

    @Test
    void eatTheRichEdgeAndPriscusAndOverseerIgnoreMagajiAndLegacyOfPander() {
        // 1. Eat the Rich (100605): Priscus gets -1 ballot, burning Edge worth 2 votes
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView baron = t1.spawnVampire(t1.alice(), VAMP_BARON_8, 6);
        CardView priscus = t1.spawnVampire(t1.bob(), VAMP_PRISCUS_10, 6);
        CardView etr = t1.spawnHandCard(t1.alice(), "100605");
        t1.game().view().set(Attributes.EDGE_HOLDER, t1.alice().id());

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100605", baron, etr);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.TARGET_PLAYERS, t1.bob().id().toString());
        t1.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref1 = t1.game().view().currentReferendum().orElseThrow();
        assertThat(ref1.totalBallotsForMinion(priscus)).isEqualTo(0);
        // Burn Edge -> worth 2 votes (1 base + 1 bonus)
        ref1.castVotes(t1.alice().id(), null, VoteSide.FOR, 1, true);
        assertThat(ref1.castVotesFor()).isEqualTo(2);

        // 2. Overseer (101339): Magaji votes cast FOR are ignored
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView laibon = t2.spawnVampire(t2.alice(), VAMP_LAIBON_6, 5);
        CardView magaji = t2.spawnVampire(t2.alice(), VAMP_MAGAJI_10, 6);
        CardView ov = t2.spawnHandCard(t2.alice(), "101339");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "101339", laibon, ov);
        t2.resolveCurrentActionUnblocked();
        t2.advanceReferendumTo(ReferendumState.POLLING);
        t2.castVotes(t2.alice(), magaji, VoteSide.FOR, 2);
        ReferendumView ref2 = t2.game().view().currentReferendum().orElseThrow();
        assertThat(ref2.castVotesFor()).isEqualTo(0);

        // 3. Legacy of Pander (101087): untitled ready Pander gets +1 vote
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView cardinal = t3.spawnVampire(t3.alice(), VAMP_CARDINAL_10, 6);
        CardView pander = t3.spawnVampire(t3.alice(), VAMP_PANDER_1, 1);
        CardView lop = t3.spawnHandCard(t3.alice(), "101087");
        CardView krc = t3.spawnHandCard(t3.alice(), CARD_KINE_RESOURCES);
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "101087", cardinal, lop);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.alice(), cardinal);
        // Clear any remaining post-action impulse
        while (t3.game().view().currentAction().isPresent()) {
            UUID imp = t3.game().view().currentAction().get().impulsePlayerId().orElse(t3.alice().id());
            t3.passActionImpulse(t3.player(imp));
        }

        cardinal.set(Attributes.LOCKED, false);
        t3.playAction(t3.alice(), CARD_KINE_RESOURCES, cardinal, krc);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.ALLOCATIONS, t3.alice().id() + "=2," + t3.bob().id() + "=2");
        t3.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(t3.game().view().currentReferendum().orElseThrow()
                .availableVotesForMinion(pander)).isEqualTo(1);
    }

    @Test
    void firstTraditionSkipBurnsAt3AndNationalGuardStealthAndCounters() {
        // 1. First Tradition (100737): controller skipping 3 turns burns card
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView prince = t1.spawnVampire(t1.alice(), VAMP_PRINCE_8, 6);
        CardView ft = t1.spawnHandCard(t1.alice(), "100737");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100737", prince, ft);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), prince);

        for (int i = 0; i < 3; i++) {
            t1.advanceToNextUnlock(t1.alice());
            t1.playAction(t1.alice(), "100737:unlock_burn", t1.alice(), ft);
            t1.provideArg(t1.alice(), Attributes.OPTION, "SKIP");
            t1.passCancelWindow();
        }
        assertThat(ft.region()).isEqualTo(Region.ASH_HEAP);

        // 2. National Guard Support (101266): -1 stealth on directed actions + counters are initialVotesFor on burn ref
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView p2 = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        CardView bobV = t2.spawnVampire(t2.bob(), VAMP_CAM_8, 6);
        CardView ngs = t2.spawnHandCard(t2.alice(), "101266");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "101266", p2, ngs);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), p2);
        ngs.set(Attributes.COUNTERS, 2);

        // Directed action (bleed) suffers -1 stealth from NGS
        p2.set(Attributes.LOCKED, false);
        p2.set(Attributes.STEALTH, 2);
        ActionView bleed = t2.declareBleed(t2.alice(), p2);
        assertThat(bleed.stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();

        // Bob calls burn referendum on NGS -> 2 counters become 2 initialVotesFor
        t2.advanceToNextUnlock(t2.bob());
        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.bob(), "101266:burn_ref", bobV, ngs);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.game().view().currentReferendum().orElseThrow().initialVotesFor()).isEqualTo(2);
    }

    @Test
    void kutaHierophantPersonaNonGrataAndPoliticalFluxAndRepayToKeep() {
        // 1. Kuta (101069): attached vampire cannot block older vampires
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView laibon = t1.spawnVampire(t1.alice(), VAMP_LAIBON_6, 5);
        CardView prince = t1.spawnVampire(t1.alice(), VAMP_PRINCE_8, 6);
        CardView young = t1.spawnVampire(t1.bob(), VAMP_MINISTRY_4, 4);
        CardView kuta = t1.spawnHandCard(t1.alice(), "101069");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101069", laibon, kuta);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, young);
        t1.resolveReferendumFor(t1.alice(), prince);

        // Prince (cap 8 > young cap 4) bleeds Bob -> young cannot block Prince
        prince.set(Attributes.LOCKED, false);
        ActionView bleed = t1.declareBleed(t1.alice(), prince);
        assertThat(bleed.isBlockingForbidden(young)).isTrue();

        // 2. Hierophant (100923): blocking vampire burns 1 blood when blocking Hierophant host
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView hieroHost = t2.spawnVampire(t2.alice(), VAMP_MINISTRY_4, 4);
        CardView blocker = t2.spawnVampire(t2.bob(), VAMP_CAM_8, 6);
        t2.attachInPlayCard(t2.alice(), hieroHost, "100923");
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), hieroHost);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.bob(), blocker);
        t2.passActionImpulse(t2.bob());
        t2.declareBlocked(t2.alice());
        assertThat(blocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // 3. Persona Non Grata (101393): prevents gaining non-Anarch title (Praxis Seizure) & -1 stealth on directed
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView cam = t3.spawnVampire(t3.alice(), VAMP_CAM_8, 6);
        t3.attachInPlayCard(t3.alice(), cam, "101393");
        CardView praxis = t3.spawnHandCard(t3.alice(), CARD_PRAXIS_ATHENS);
        t3.enterMinionPhase(t3.alice());
        assertThat(usableActionIds(cam)).doesNotContain(CARD_PRAXIS_ATHENS);
        assertThat(praxis.region()).isEqualTo(Region.HAND);
        cam.set(Attributes.STEALTH, 2);
        ActionView pngBleed = t3.declareBleed(t3.alice(), cam);
        assertThat(pngBleed.stealth()).isEqualTo(1);

        // 4. Political Flux (101414): overrides next predator oust pool reward to 10 (consumed on use)
        CardTestHarness t4 = CardTestHarness.threePlayer();
        t4.game().view().set(Attributes.POLITICAL_FLUX_OUST_POOL, 10);
        int alicePoolBefore = t4.alice().pool();
        t4.game().view().oustPlayer(t4.bob());
        assertThat(t4.alice().pool()).isEqualTo(alicePoolBefore + 10);
        assertThat(t4.game().view().optionalInteger(Attributes.POLITICAL_FLUX_OUST_POOL, -1)).isEqualTo(-1);

        // 5. Jericho Founding (101022): controller can choose KEEP by repaying pool cost
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView cardinal = t5.spawnVampire(t5.alice(), VAMP_CARDINAL_10, 6);
        CardView loc = t5.spawnInPlayCard(t5.bob(), CARD_WARSAW);
        int locCost = Integer.parseInt(loc.optionalCard().orElseThrow().get(Card.POOL_COST));
        int bobPoolBefore = t5.bob().pool();
        CardView jf = t5.spawnHandCard(t5.alice(), "101022");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "101022", cardinal, jf);
        t5.resolveCurrentActionUnblocked();
        t5.advanceReferendumTo(ReferendumState.POLLING);
        t5.castVotes(t5.alice(), cardinal, VoteSide.FOR, 3);
        t5.passReferendumImpulse(t5.alice());
        t5.passReferendumImpulse(t5.bob());
        t5.provideArg(t5.bob(), Attributes.OPTION, "KEEP");
        t5.passCancelWindow();
        assertThat(loc.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t5.bob().pool()).isEqualTo(bobPoolBefore - locCost);
    }

    @Test
    void eldestCommandUndeathLextalionisMightOfCamarillaMyKinAndImperator() {
        // 1. The Eldest Command Undeath (100623): acting vampire cannot gain blood during the action
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView laibon = t1.spawnVampire(t1.alice(), VAMP_LAIBON_6, 5);
        t1.spawnVampire(t1.bob(), VAMP_MINISTRY_4, 4);
        CardView ecu = t1.spawnHandCard(t1.alice(), "100623");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100623", laibon, ecu);
        t1.provideArg(t1.alice(), Attributes.AMOUNT, "5");
        t1.passCancelWindow();
        int bloodAfterCost = laibon.optionalInteger(Attributes.BLOOD, 0);
        int gained = StandardGameActions.gainBloodCapped(laibon, 2);
        assertThat(gained).isEqualTo(0);
        assertThat(laibon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodAfterCost);

        // 2. Lextalionis (101099): NOT usable when no player gained a VP since caller's last turn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView p2 = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        t2.spawnHandCard(t2.alice(), "101099");
        t2.enterMinionPhase(t2.alice());
        assertThat(usableActionIds(p2)).doesNotContain("101099");

        // 3. Might of the Camarilla (101208): prompts player when 2+ uncontrolled vampires exist
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView j3 = t3.spawnVampire(t3.alice(), VAMP_JUSTICAR_10, 6);
        CardView unc1 = t3.spawnUncontrolled(t3.bob(), VAMP_PANDER_1, 0);
        CardView unc2 = t3.spawnUncontrolled(t3.bob(), VAMP_SABBAT_4, 0);
        CardView moc = t3.spawnHandCard(t3.alice(), "101208");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "101208", j3, moc);
        t3.resolveCurrentActionUnblocked();
        t3.advanceReferendumTo(ReferendumState.POLLING);
        t3.castVotes(t3.alice(), j3, VoteSide.FOR, 3);
        t3.passReferendumImpulse(t3.alice());
        t3.passReferendumImpulse(t3.bob());
        t3.provideArg(t3.bob(), Attributes.TARGET_MINION, unc2);
        t3.passCancelWindow();
        assertThat(unc1.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(unc2.region()).isEqualTo(Region.ASH_HEAP);

        // 4. My Kin Against the World (101260): max 1 per turn
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView actor4 = t4.spawnVampire(t4.alice(), VAMP_PRINCE_8, 6);
        CardView young4 = t4.spawnVampire(t4.alice(), VAMP_CAM_8, 6);
        young4.set(Attributes.CAPACITY, 4);
        young4.set(Attributes.CLAN, Clan.VENTRUE.displayName());
        CardView kin1 = t4.spawnHandCard(t4.alice(), "101260");
        CardView kin2 = t4.spawnHandCard(t4.alice(), "101260");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "101260", actor4, kin1);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_MINIONS, young4.id().toString());
        t4.resolveReferendumFor(t4.alice(), actor4);
        assertThat(usableActionIds(actor4)).doesNotContain("101260");
        assertThat(kin2.region()).isEqualTo(Region.HAND);

        // 5. Imperator (100960): host can play Blood Hunt (100202) from ash heap as a prince
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView host5 = t5.spawnVampire(t5.alice(), VAMP_CAM_8, 6);
        t5.spawnVampire(t5.bob(), VAMP_MINISTRY_4, 4);
        CardView imp = t5.attachInPlayCard(t5.alice(), host5, "100960");
        CardView bh = t5.spawnAshHeapCard(t5.alice(), CARD_BLOOD_HUNT);
        t5.enterMinionPhase(t5.alice());
        assertThat(usableActionIds(host5)).contains("100960:play_blood_hunt");
        assertThat(imp.attachedToId()).contains(host5.id());
        assertThat(bh.region()).isEqualTo(Region.ASH_HEAP);
    }
}
