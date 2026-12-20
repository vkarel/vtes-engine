package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 46 Wave 11 Action Modifiers (24) and Reactions (22)
 * implemented in {@code net.vekn.vtes.cards.library.modifier}.
 */
class ModifierReactionWave11Test {

    // Verified test vampires & allies
    private static final String VAMP_LAIBON_OSEBO = "200008";     // Abiku (cap 6, Osebo, Laibon, AUS POT)
    private static final String VAMP_LAIBON_GURUHI = "200130";    // Aren (cap 7, Guruhi, Laibon, POT PRE)
    private static final String VAMP_LAIBON_AKUNANSE = "200028";  // Aisata (cap 7, Akunanse, Laibon, ANI FOR VIC)
    private static final String VAMP_THN_OBF = "200167";          // The Baron (cap 9, FOR NEC OBF THN)
    private static final String VAMP_AUS_DEM = "200054";          // Alicia Barrows (cap 9, Sabbat, AUS DEM OBF POT PRE)
    private static final String VAMP_FOR_OBF = "201735";          // Aelswith (cap 9, Sabbat, AUS DOM FOR OBF)
    private static final String VAMP_SER = "200057";              // Allonzo Montoya (cap 6, OBF SER)
    private static final String VAMP_CHI_THA = "200025";          // Aidan Lyle (cap 7, Tremere, AUS CHI THA)
    private static final String VAMP_SABBAT = "201733";           // Aaradhya (cap 10, Sabbat, ANI DOM FOR POT PRE)
    private static final String VAMP_ANARCH = "201664";           // Adrino Manauara (cap 8, Anarch, ANI DOM PRO)
    private static final String VAMP_ANARCH_PRE = "201576";       // Aline Gädeke (cap 7, Anarch, POT PRE)
    private static final String VAMP_BLACK_HAND = "200038";       // Al-Muntathir (cap 8, Sabbat, Black Hand, AUS FOR PRE)
    private static final String VAMP_TREMERE = "201623";          // Abraham DuSable (cap 8, Tremere, AUS DOM FOR THA)
    private static final String VAMP_GARGOYLE_SLAVE = "200257";   // Cedric (cap 6, Gargoyle, slave Tremere)
    private static final String VAMP_ANI_AUS = "200049";          // Alexandra (cap 11, ANI AUS CEL PRE)
    private static final String VAMP_SPI = "200306";              // Cynthia Ingold (cap 6, SPI)
    private static final String VAMP_QUI = "200004";              // Abd al-Rashid (cap 5, CEL QUI)
    private static final String VAMP_NEC = "200019";              // Agaitas (cap 6, AUS NEC)
    private static final String VAMP_MYT = "200172";              // Bartholomew (cap 8, Kiasyd, AUS MYT NEC)
    private static final String VAMP_NOS_ANTI = "200017";         // Aeron (cap 9, Nosferatu antitribu)
    private static final String VAMP_BRUJAH_ANTI = "200071";      // Amelia (cap 7, Brujah antitribu, CEL POT PRE)
    private static final String VAMP_RAVNOS = "200050";           // Alexis Sorokin (cap 8, Ravnos, CEL CHI OBF PRO)
    private static final String VAMP_BB_1 = "200021";             // Ági (cap 6, Blood Brother G6, FOR SAN VIC)
    private static final String VAMP_BB_2 = "200487";             // Gabi (cap 6, Blood Brother G6, SAN VIC)
    private static final String VAMP_VIS = "200039";              // Alabástrom (cap 7, Gargoyle, POT VIS)
    private static final String VAMP_LOW_CAP = "200003";          // Aaron Duggan (cap 2)

    private static final String ALLY_ZOMBIE = "102286";           // Aggressive Corpse (Zombie Ally)
    private static final String ALLY_STONE_DOG = "101873";        // Stone Dog (Gargoyle creature)
    private static final String ALLY_ROYALS = "102217";           // 47th Street Royals (life 2)
    private static final String POL_ANARCHIST_UPRISING = "100059";

    private static final List<String> ALL_46_IDS = List.of(
            // 24 Action Modifiers
            "100062", "100111", "100249", "100350", "100502", "100547",
            "100565", "100622", "100664", "100670", "100686", "100873",
            "100992", "101222", "101304", "101313", "101429", "101496",
            "101725", "101854", "101867", "101916", "102062", "102143",
            // 22 Reactions
            "100092", "100122", "100171", "100272", "100283", "100532",
            "100578", "100628", "100683", "100792", "100797", "100948",
            "101126", "101221", "101413", "101559", "101840", "101967",
            "101999", "102096", "102130", "102197");

    @Test
    void all46Wave11CardsAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_46_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 11 card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Action Modifiers: Bleed, Stealth, Hunt & Referendum Votes
    // -------------------------------------------------------------------------

    @Test
    void actionModifiersBleedStealthHuntAndVotes() {
        // 1. Ancestor's Insight (100062): Laibon [aus] -1 bleed reaction, [AUS] +1 limited bleed AM
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView laibonAlice = t1.spawnVampire(t1.alice(), VAMP_LAIBON_OSEBO, 6);
        CardView laibonBob = t1.spawnVampire(t1.bob(), VAMP_LAIBON_OSEBO, 6);
        CardView aiAm = t1.spawnHandCard(t1.alice(), "100062");
        CardView aiRxn = t1.spawnHandCard(t1.bob(), "100062");
        t1.enterMinionPhase(t1.alice());
        ActionView bleed1 = t1.declareBleed(t1.alice(), laibonAlice);
        t1.playAction(t1.alice(), "100062_2", laibonAlice, aiAm);
        assertThat(bleed1.bleedAmount()).isEqualTo(2);
        t1.passActionImpulse(t1.alice());
        t1.playAction(t1.bob(), "100062", laibonBob, aiRxn);
        assertThat(bleed1.bleedAmount()).isEqualTo(1);

        // 2. Aura Absorption (100111): [MYT] AM +1 stealth; [myt] Reaction +1 intercept
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mytAlice = t2.spawnVampire(t2.alice(), VAMP_MYT, 6);
        CardView mytBob = t2.spawnVampire(t2.bob(), VAMP_TREMERE, 6);
        mytBob.set(Disciplines.MYTHERCERIA, DisciplineLevel.INFERIOR);
        CardView aaAm = t2.spawnHandCard(t2.alice(), "100111");
        CardView aaRxn = t2.spawnHandCard(t2.bob(), "100111");
        t2.enterMinionPhase(t2.alice());
        ActionView bleed2 = t2.declareBleed(t2.alice(), mytAlice);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), mytBob);
        t2.passActionImpulse(t2.bob());
        t2.playAction(t2.alice(), "100111_3", mytAlice, aaAm);
        assertThat(bleed2.stealth()).isEqualTo(1);
        t2.passActionImpulse(t2.alice());
        t2.playAction(t2.bob(), "100111_2", mytBob, aaRxn);
        assertThat(bleed2.intercept()).isEqualTo(1);

        // 3. The Eldest Are Kholo (100622): Ravnos polling -> each Ravnos gets +1 vote (RXN)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_SABBAT, 6);
        CardView ravBob = t3.spawnVampire(t3.bob(), VAMP_RAVNOS, 6);
        CardView pol3 = t3.spawnHandCard(t3.alice(), POL_ANARCHIST_UPRISING);
        CardView kholo = t3.spawnHandCard(t3.bob(), "100622");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), POL_ANARCHIST_UPRISING, actor3, pol3);
        t3.resolveCurrentActionUnblocked();
        ReferendumView ref3 = t3.advanceReferendumTo(ReferendumState.POLLING);
        t3.passReferendumImpulse(t3.alice());
        int baseVotes3 = ref3.totalVotesForMinion(ravBob);
        t3.playAction(t3.bob(), "100622_2", ravBob, kholo);
        assertThat(ref3.totalVotesForMinion(ravBob)).isEqualTo(baseVotes3 + 1);

        // 4. Excellent Thirst (100670): Laibon with 0 blood hunting successfully -> +2 hunt blood
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView laibon0 = t4.spawnVampire(t4.alice(), VAMP_LAIBON_OSEBO, 0);
        CardView et = t4.spawnHandCard(t4.alice(), "100670");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), StandardGameActions.HUNT, laibon0, null);
        t4.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t4.playAction(t4.alice(), "100670", laibon0, et);
        t4.resolveCurrentActionUnblocked();
        assertThat(laibon0.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3); // 1 base + 2 bonus

        // 5. The Guruhi Are the Land (100873): Guruhi bleed +1 limited; hunt +1 blood
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView guruhi = t5.spawnVampire(t5.alice(), VAMP_LAIBON_GURUHI, 3);
        CardView gLand = t5.spawnHandCard(t5.alice(), "100873");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), StandardGameActions.HUNT, guruhi, null);
        t5.playAction(t5.alice(), "100873_2", guruhi, gLand);
        t5.resolveCurrentActionUnblocked();
        assertThat(guruhi.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 6. Occlusion (101313): [CHI] AM +1 stealth
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView chi = t6.spawnVampire(t6.alice(), VAMP_CHI_THA, 6);
        CardView blocker6 = t6.spawnVampire(t6.bob(), VAMP_TREMERE, 6);
        CardView occ = t6.spawnHandCard(t6.alice(), "101313");
        t6.enterMinionPhase(t6.alice());
        ActionView bleed6 = t6.declareBleed(t6.alice(), chi);
        t6.passActionImpulse(t6.alice());
        t6.declareBlock(t6.bob(), blocker6);
        t6.passActionImpulse(t6.bob());
        t6.playAction(t6.alice(), "101313_2", chi, occ);
        assertThat(bleed6.stealth()).isEqualTo(1);

        // 7. Power of One (101429): Anarch [pot] +1 unlimited bleed (action _2)
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView anarch7 = t7.spawnVampire(t7.alice(), VAMP_ANARCH_PRE, 6);
        CardView po1 = t7.spawnHandCard(t7.alice(), "101429");
        t7.enterMinionPhase(t7.alice());
        ActionView bleed7 = t7.declareBleed(t7.alice(), anarch7);
        t7.playAction(t7.alice(), "101429_2", anarch7, po1);
        assertThat(bleed7.bleedAmount()).isEqualTo(2);

        // 8. Stealth Ritus (101867): Sabbat cost 1, another Sabbat burns 1 blood -> +1 stealth
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView sab1 = t8.spawnVampire(t8.alice(), VAMP_SABBAT, 6);
        CardView sab2 = t8.spawnVampire(t8.alice(), VAMP_FOR_OBF, 6);
        CardView sr = t8.spawnHandCard(t8.alice(), "101867");
        t8.enterMinionPhase(t8.alice());
        ActionView bleed8 = t8.declareBleed(t8.alice(), sab1);
        t8.playAction(t8.alice(), "101867", sab1, sr,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sab2.id()));
        assertThat(bleed8.stealth()).isEqualTo(1);
        assertThat(sab1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(sab2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 9. Swiftness of the Stag (101916): [SPI] AM +1 stealth (action _4)
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView spi = t9.spawnVampire(t9.alice(), VAMP_SPI, 6);
        CardView blocker9 = t9.spawnVampire(t9.bob(), VAMP_TREMERE, 6);
        CardView stag = t9.spawnHandCard(t9.alice(), "101916");
        t9.enterMinionPhase(t9.alice());
        ActionView bleed9 = t9.declareBleed(t9.alice(), spi);
        t9.passActionImpulse(t9.alice());
        t9.declareBlock(t9.bob(), blocker9);
        t9.passActionImpulse(t9.bob());
        t9.playAction(t9.alice(), "101916_4", spi, stag);
        assertThat(bleed9.stealth()).isEqualTo(1);

        // 10. Wanderer's Counsel (102143): Akunanse hunt +1 blood
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView akun = t10.spawnVampire(t10.alice(), VAMP_LAIBON_AKUNANSE, 3);
        CardView wc = t10.spawnHandCard(t10.alice(), "102143");
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), StandardGameActions.HUNT, akun, null);
        t10.advanceActionTo(ActionState.POST_ACTION);
        t10.playAction(t10.alice(), "102143", akun, wc);
        t10.passAllActionImpulse();
        assertThat(akun.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
    }

    // -------------------------------------------------------------------------
    // Action Modifiers: Post-Action, Edge & Permanent Attachments
    // -------------------------------------------------------------------------

    @Test
    void actionModifiersPostActionAndPermanentCards() {
        // 1. Dirty Little Secrets (100547): Nosferatu antitribu post-bleed -> burn bled cards from target library
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nos = t1.spawnVampire(t1.alice(), VAMP_NOS_ANTI, 6);
        for (int i = 0; i < 7; i++) {
            t1.spawnHandCard(t1.bob(), "100062");
        }
        t1.spawnLibraryCard(t1.bob(), "100062");
        t1.spawnLibraryCard(t1.bob(), "100062");
        CardView dls = t1.spawnHandCard(t1.alice(), "100547");
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), nos);
        t1.advanceActionTo(ActionState.POST_ACTION);
        t1.playAction(t1.alice(), "100547", nos, dls);
        assertThat(t1.bob().library()).hasSize(1);
        assertThat(t1.bob().ashHeap()).hasSize(1);

        // 2. Esteem (100664): post-action directed at Methuselah with The Edge -> gain The Edge
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_CHI_THA, 6);
        CardView bobMinion2 = t2.spawnVampire(t2.bob(), VAMP_TREMERE, 6);
        t2.game().view().setEdgeHolder(t2.bob().id());
        CardView drabaAction = t2.spawnHandCard(t2.alice(), "100578");
        CardView esteem = t2.spawnHandCard(t2.alice(), "100664");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100578", actor2, drabaAction,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinion2.id()));
        t2.advanceActionTo(ActionState.POST_ACTION);
        t2.playAction(t2.alice(), "100664", actor2, esteem);
        assertThat(t2.game().view().hasEdge(t2.alice().id())).isTrue();

        // 3. Propaganda of the Deed (101496): Anarch post-directed-action -> in play; burn in POLLING for +2 votes
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView anarch = t3.spawnVampire(t3.alice(), VAMP_ANARCH, 6);
        CardView prop = t3.spawnHandCard(t3.alice(), "101496");
        CardView pol3 = t3.spawnHandCard(t3.alice(), POL_ANARCHIST_UPRISING);
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), anarch);
        t3.advanceActionTo(ActionState.POST_ACTION);
        t3.playAction(t3.alice(), "101496", anarch, prop);
        assertThat(prop.region()).isEqualTo(Region.IN_PLAY);
        t3.passActionImpulse(t3.alice());
        anarch.set(Attributes.LOCKED, false);
        t3.playAction(t3.alice(), POL_ANARCHIST_UPRISING, anarch, pol3);
        t3.resolveCurrentActionUnblocked();
        ReferendumView ref3 = t3.advanceReferendumTo(ReferendumState.POLLING);
        int baseVotes3 = ref3.totalVotesForPlayer(t3.alice());
        t3.playAction(t3.alice(), "101496:votes", t3.alice(), prop);
        assertThat(ref3.totalVotesForPlayer(t3.alice())).isEqualTo(baseVotes3 + 2);
        assertThat(prop.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Spoils of War (101854): Brujah antitribu post-directed-action -> +1 blood & +1 pool
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ba = t4.spawnVampire(t4.alice(), VAMP_BRUJAH_ANTI, 4);
        CardView spoils = t4.spawnHandCard(t4.alice(), "101854");
        int pool4 = t4.alice().pool();
        t4.enterMinionPhase(t4.alice());
        t4.declareBleed(t4.alice(), ba);
        t4.advanceActionTo(ActionState.POST_ACTION);
        t4.playAction(t4.alice(), "101854", ba, spoils);
        assertThat(ba.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(t4.alice().pool()).isEqualTo(pool4 + 1);

        // 5. Under My Skin (102062): [THN] +2 stealth and attach; burn on future action for +1 stealth
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView thn = t5.spawnVampire(t5.alice(), VAMP_THN_OBF, 6);
        CardView blocker5 = t5.spawnVampire(t5.bob(), VAMP_TREMERE, 6);
        CardView ums = t5.spawnHandCard(t5.alice(), "102062");
        t5.enterMinionPhase(t5.alice());
        ActionView act1 = t5.declareBleed(t5.alice(), thn);
        t5.passActionImpulse(t5.alice());
        t5.declareBlock(t5.bob(), blocker5);
        t5.passActionImpulse(t5.bob());
        t5.playAction(t5.alice(), "102062_3", thn, ums);
        assertThat(act1.stealth()).isEqualTo(2);
        assertThat(ums.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t5.usableActions(ums, thn)).isEmpty();
        t5.resolveCurrentActionUnblocked();
        thn.set(Attributes.LOCKED, false);
        blocker5.set(Attributes.LOCKED, false);
        ActionView act2 = t5.declareBleed(t5.alice(), thn);
        t5.passActionImpulse(t5.alice());
        t5.declareBlock(t5.bob(), blocker5);
        t5.passActionImpulse(t5.bob());
        t5.playAction(t5.alice(), "102062:burn_stealth", thn, ums);
        assertThat(act2.stealth()).isEqualTo(1);
        assertThat(ums.region()).isEqualTo(Region.ASH_HEAP);
    }

    // -------------------------------------------------------------------------
    // Action Modifiers: Combat Carryover, Block Restrictions & Block Failure
    // -------------------------------------------------------------------------

    @Test
    void actionModifiersCombatAndBlockManipulation() {
        // 1. Breath of Thanatos (100249): [NEC] Combat strike: 1 aggravated
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nec = t1.spawnVampire(t1.alice(), VAMP_NEC, 6);
        CardView def1 = t1.spawnVampire(t1.bob(), VAMP_SABBAT, 6);
        CardView bot = t1.spawnHandCard(t1.alice(), "100249");
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), nec);
        t1.passActionImpulse(t1.alice());
        t1.declareBlock(t1.bob(), def1);
        t1.passAllActionImpulse();
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.playAction(t1.alice(), "100249_2", nec, bot);
        assertThat(t1.currentCombat().actingDeclaredStrike()).isPresent();

        // 2. Circumspect Revelation (100350): Black Hand fail Sabbat block attempt
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bh = t2.spawnVampire(t2.alice(), VAMP_BLACK_HAND, 6);
        CardView sabBlocker = t2.spawnVampire(t2.bob(), VAMP_SABBAT, 6);
        CardView cr = t2.spawnHandCard(t2.alice(), "100350");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), bh);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), sabBlocker);
        t2.passActionImpulse(t2.bob());
        t2.playAction(t2.alice(), "100350", bh, cr);
        assertThat(act2.blockingMinionId()).isEmpty();

        // 3. Day Operation (100502): [for] forbids vampires from blocking & sends actor to torpor on resolution
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView fort = t3.spawnVampire(t3.alice(), VAMP_SABBAT, 6);
        CardView vampBlocker = t3.spawnVampire(t3.bob(), VAMP_TREMERE, 6);
        CardView dayOp = t3.spawnHandCard(t3.alice(), "100502");
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), fort);
        t3.playAction(t3.alice(), "100502", fort, dayOp);
        assertThat(act3.isBlockingForbidden(vampBlocker)).isTrue();
        t3.resolveCurrentActionUnblocked();
        assertThat(fort.region()).isEqualTo(Region.TORPOR);

        // 4. Divine Image (100565): [SER] as announced -1 stealth, +1 unlimited bleed, +1 strength carryover
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ser = t4.spawnVampire(t4.alice(), VAMP_SER, 6);
        CardView di = t4.spawnHandCard(t4.alice(), "100565");
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), ser);
        t4.playAction(t4.alice(), "100565_2", ser, di);
        assertThat(act4.bleedAmount()).isEqualTo(2);

        // 5. Eyes of the Serpent (100686): [ser] allies cannot block this action
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView ser5 = t5.spawnVampire(t5.alice(), VAMP_SER, 6);
        CardView allyBlocker = t5.spawnAlly(t5.bob(), ALLY_ROYALS, 2);
        CardView eots = t5.spawnHandCard(t5.alice(), "100686");
        t5.enterMinionPhase(t5.alice());
        ActionView act5 = t5.declareBleed(t5.alice(), ser5);
        t5.playAction(t5.alice(), "100686", ser5, eots);
        assertThat(act5.isBlockingForbidden(allyBlocker)).isTrue();

        // 6. Inspire Greatness (100992): [POT][PRE] non-acting vampire gives younger acting vampire +2 strength
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView bigVamp = t6.spawnVampire(t6.alice(), VAMP_SABBAT, 6); // cap 10, POT PRE
        CardView smallVamp = t6.spawnVampire(t6.alice(), VAMP_LOW_CAP, 2); // cap 2
        CardView blocker6 = t6.spawnVampire(t6.bob(), VAMP_TREMERE, 6);
        CardView ig = t6.spawnHandCard(t6.alice(), "100992");
        t6.enterMinionPhase(t6.alice());
        t6.declareBleed(t6.alice(), smallVamp);
        t6.playAction(t6.alice(), "100992_2", bigVamp, ig);
        t6.passActionImpulse(t6.alice());
        t6.declareBlock(t6.bob(), blocker6);
        t6.passAllActionImpulse();
        assertThat(t6.currentCombat().effectiveStrength(smallVamp.id())).isEqualTo(3);

        // 7. Mirror Image (101222): [chi] AM +1 stealth
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView chi7 = t7.spawnVampire(t7.alice(), VAMP_CHI_THA, 6);
        CardView blocker7 = t7.spawnVampire(t7.bob(), VAMP_TREMERE, 6);
        CardView mi = t7.spawnHandCard(t7.alice(), "101222");
        t7.enterMinionPhase(t7.alice());
        ActionView act7 = t7.declareBleed(t7.alice(), chi7);
        t7.passActionImpulse(t7.alice());
        t7.declareBlock(t7.bob(), blocker7);
        t7.passActionImpulse(t7.bob());
        t7.playAction(t7.alice(), "101222", chi7, mi);
        assertThat(act7.stealth()).isEqualTo(1);

        // 8. Notorious Brutality (101304): Sabbat cap > 7, vampires cap < 6 cannot block
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView bigSab = t8.spawnVampire(t8.alice(), VAMP_SABBAT, 6); // cap 10, Sabbat
        CardView smallBlocker = t8.spawnVampire(t8.bob(), VAMP_LOW_CAP, 2); // cap 2
        CardView bigBlocker = t8.spawnVampire(t8.bob(), VAMP_TREMERE, 6); // cap 8
        CardView nb = t8.spawnHandCard(t8.alice(), "101304");
        t8.enterMinionPhase(t8.alice());
        ActionView act8 = t8.declareBleed(t8.alice(), bigSab);
        t8.playAction(t8.alice(), "101304", bigSab, nb);
        assertThat(act8.isBlockingForbidden(smallBlocker)).isTrue();
        assertThat(act8.isBlockingForbidden(bigBlocker)).isFalse();

        // 9. Serenading the Kami (101725): [THA] as announced +2 strength during action's combat
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView tha9 = t9.spawnVampire(t9.alice(), VAMP_TREMERE, 6);
        CardView blocker9 = t9.spawnVampire(t9.bob(), VAMP_SABBAT, 6);
        CardView kami = t9.spawnHandCard(t9.alice(), "101725");
        t9.enterMinionPhase(t9.alice());
        t9.declareBleed(t9.alice(), tha9);
        t9.playAction(t9.alice(), "101725_2", tha9, kami);
        t9.passActionImpulse(t9.alice());
        t9.declareBlock(t9.bob(), blocker9);
        t9.passAllActionImpulse();
        assertThat(t9.currentCombat().effectiveStrength(tha9.id())).isEqualTo(3);
    }

    // -------------------------------------------------------------------------
    // Reactions: Unlock-Block, Intercept, Stealth Penalty & Bleed Bounce
    // -------------------------------------------------------------------------

    @Test
    void reactionsUnlockBlockInterceptAndBounce() {
        // 1. Black Sunrise (100171): [QUI] locked vampire unlocks & attempts block
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_SABBAT, 6);
        CardView quiBob = t1.spawnVampire(t1.bob(), VAMP_QUI, 5);
        quiBob.set(Attributes.LOCKED, true);
        CardView bs = t1.spawnHandCard(t1.bob(), "100171");
        t1.enterMinionPhase(t1.alice());
        ActionView act1 = t1.declareBleed(t1.alice(), actor1);
        t1.passActionImpulse(t1.alice());
        t1.playAction(t1.bob(), "100171_2", quiBob, bs);
        assertThat(quiBob.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(act1.blockingMinionId()).contains(quiBob.id());

        // 2. Detect Authority (100532): Anarch [tha] -2 bleed (action _3)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_SABBAT, 6);
        CardView anarchBob = t2.spawnVampire(t2.bob(), VAMP_ANARCH, 6);
        anarchBob.set(Disciplines.THAUMATURGY, DisciplineLevel.INFERIOR);
        CardView da = t2.spawnHandCard(t2.bob(), "100532");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), actor2);
        t2.passActionImpulse(t2.alice());
        t2.playAction(t2.bob(), "100532_3", anarchBob, da);
        assertThat(act2.bleedAmount()).isEqualTo(0);

        // 3. Eluding the Arms of Morpheus (100628): cost 1, locked vampire unlocks & attempts block
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_SABBAT, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_SABBAT, 6);
        bob3.set(Attributes.LOCKED, true);
        CardView eam = t3.spawnHandCard(t3.bob(), "100628");
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), actor3);
        t3.passActionImpulse(t3.alice());
        t3.playAction(t3.bob(), "100628", bob3, eam);
        assertThat(bob3.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bob3.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(act3.blockingMinionId()).contains(bob3.id());

        // 4. Ignis Fatuus (100948): [CHI] reduce bleed against any Methuselah by 1
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView actor4 = t4.spawnVampire(t4.alice(), VAMP_TREMERE, 6);
        CardView chiBob = t4.spawnVampire(t4.bob(), VAMP_CHI_THA, 6);
        CardView ifCard = t4.spawnHandCard(t4.bob(), "100948");
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), actor4);
        t4.passActionImpulse(t4.alice());
        t4.playAction(t4.bob(), "100948_2", chiBob, ifCard);
        assertThat(act4.bleedAmount()).isEqualTo(0);

        // 5. Lost in Translation (101126): cost 2, younger actor bleeding you after blocks declined -> lock & bounce
        CardTestHarness t5 = CardTestHarness.threePlayer();
        CardView youngActor = t5.spawnVampire(t5.alice(), VAMP_LOW_CAP, 2); // cap 2
        CardView elderBob = t5.spawnVampire(t5.bob(), VAMP_SABBAT, 6); // cap 10
        CardView lit = t5.spawnHandCard(t5.bob(), "101126");
        t5.enterMinionPhase(t5.alice());
        ActionView act5 = t5.declareBleed(t5.alice(), youngActor);
        t5.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t5.passActionImpulse(t5.alice());
        t5.playAction(t5.bob(), "101126", elderBob, lit,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t5.carol().id()));
        assertThat(act5.effectiveTargetPlayerId()).contains(t5.carol().id());
        assertThat(elderBob.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(elderBob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);

        // 6. Read the Winds (101559): [ANI][AUS] unlock & attempt block +1 intercept
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView actor6 = t6.spawnVampire(t6.alice(), VAMP_SABBAT, 6);
        CardView aaBob = t6.spawnVampire(t6.bob(), VAMP_ANI_AUS, 6);
        aaBob.set(Attributes.LOCKED, true);
        CardView rtw = t6.spawnHandCard(t6.bob(), "101559");
        t6.enterMinionPhase(t6.alice());
        ActionView act6 = t6.declareBleed(t6.alice(), actor6);
        t6.passActionImpulse(t6.alice());
        t6.playAction(t6.bob(), "101559_2", aaBob, rtw);
        assertThat(aaBob.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(act6.intercept()).isEqualTo(1);

        // 7. Speak with Spirits (101840): [SPI] unlock & attempt block (_3), then burn 1 blood for +1 intercept
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView actor7 = t7.spawnVampire(t7.alice(), VAMP_SABBAT, 6);
        actor7.set(Attributes.STEALTH, 1); // intercept needed
        CardView spiBob = t7.spawnVampire(t7.bob(), VAMP_SPI, 6);
        spiBob.set(Attributes.LOCKED, true);
        CardView sws = t7.spawnHandCard(t7.bob(), "101840");
        t7.enterMinionPhase(t7.alice());
        ActionView act7 = t7.declareBleed(t7.alice(), actor7);
        t7.passActionImpulse(t7.alice());
        t7.playAction(t7.bob(), "101840_3", spiBob, sws);
        assertThat(spiBob.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t7.passActionImpulseTo(t7.bob());
        t7.playAction(t7.bob(), "101840:burn_intercept", spiBob, spiBob);
        assertThat(spiBob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(act7.intercept()).isEqualTo(1);

        // 8. Voices of the Castle (102130): [VIS] reduce bleed against you by 2 (action _3)
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView actor8 = t8.spawnVampire(t8.alice(), VAMP_SABBAT, 6);
        CardView visBob = t8.spawnVampire(t8.bob(), VAMP_VIS, 6);
        CardView votc = t8.spawnHandCard(t8.bob(), "102130");
        t8.enterMinionPhase(t8.alice());
        ActionView act8 = t8.declareBleed(t8.alice(), actor8);
        t8.passActionImpulse(t8.alice());
        t8.playAction(t8.bob(), "102130_3", visBob, votc);
        assertThat(act8.bleedAmount()).isEqualTo(0);

        // 9. Wrong and Crosswise (102197): [DEM] polling step +4 votes against referendum
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView actor9 = t9.spawnVampire(t9.alice(), VAMP_SABBAT, 6);
        CardView demBob = t9.spawnVampire(t9.bob(), VAMP_AUS_DEM, 6);
        CardView pol9 = t9.spawnHandCard(t9.alice(), POL_ANARCHIST_UPRISING);
        CardView wac = t9.spawnHandCard(t9.bob(), "102197");
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), POL_ANARCHIST_UPRISING, actor9, pol9);
        t9.resolveCurrentActionUnblocked();
        ReferendumView ref9 = t9.advanceReferendumTo(ReferendumState.POLLING);
        t9.passReferendumImpulse(t9.alice());
        int baseAgainst = ref9.availableVotesForMinion(demBob, VoteSide.AGAINST);
        t9.playAction(t9.bob(), "102197_2", demBob, wac);
        // [LSJ 20031119]: gaining against-only votes immediately forces the vampire to vote AGAINST
        assertThat(ref9.castVotesAgainst()).isEqualTo(baseAgainst + 4);
        assertThat(ref9.availableVotesForMinion(demBob, VoteSide.AGAINST)).isZero();
    }

    // -------------------------------------------------------------------------
    // Reactions: Allies, Circle, Stealth Zero & Combat Carryover
    // -------------------------------------------------------------------------

    @Test
    void reactionsAlliesVotesAndCombatCarryover() {
        // 1. Army of Apparitions (100092): [chi] polling +3 votes (usable locked)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_SABBAT, 6);
        CardView chiBob = t1.spawnVampire(t1.bob(), VAMP_CHI_THA, 6);
        chiBob.set(Attributes.LOCKED, true);
        CardView pol1 = t1.spawnHandCard(t1.alice(), POL_ANARCHIST_UPRISING);
        CardView aoa = t1.spawnHandCard(t1.bob(), "100092");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), POL_ANARCHIST_UPRISING, actor1, pol1);
        t1.resolveCurrentActionUnblocked();
        ReferendumView ref1 = t1.advanceReferendumTo(ReferendumState.POLLING);
        t1.passReferendumImpulse(t1.alice());
        int baseVotes1 = ref1.totalVotesForMinion(chiBob);
        t1.playAction(t1.bob(), "100092", chiBob, aoa);
        assertThat(ref1.totalVotesForMinion(chiBob)).isEqualTo(baseVotes1 + 3);

        // 2. Babble (100122): [DEM] lock self to unlock another ready minion
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_SABBAT, 6);
        CardView demBob = t2.spawnVampire(t2.bob(), VAMP_AUS_DEM, 6);
        CardView lockedFriend = t2.spawnVampire(t2.bob(), VAMP_TREMERE, 6);
        lockedFriend.set(Attributes.LOCKED, true);
        CardView babble = t2.spawnHandCard(t2.bob(), "100122");
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), actor2);
        t2.passActionImpulse(t2.alice());
        t2.playAction(t2.bob(), "100122_2", demBob, babble,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lockedFriend.id()));
        assertThat(demBob.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(lockedFriend.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Camaraderie (100283): [SAN] with another unlocked same-circle Blood Brother -> -3 bleed
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_SABBAT, 6);
        actor3.set(Attributes.BLEED_AMOUNT, 4);
        CardView bb1 = t3.spawnVampire(t3.bob(), VAMP_BB_1, 6);
        t3.spawnVampire(t3.bob(), VAMP_BB_2, 6);
        CardView cam = t3.spawnHandCard(t3.bob(), "100283");
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), actor3);
        t3.passActionImpulse(t3.alice());
        t3.playAction(t3.bob(), "100283_2", bb1, cam);
        assertThat(act3.bleedAmount()).isEqualTo(1);

        // 4. Draba (100578): [CHI] reaction reduces acting minion's stealth to 0
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView actor4 = t4.spawnVampire(t4.alice(), VAMP_SABBAT, 6);
        actor4.set(Attributes.STEALTH, 2);
        CardView chiBob4 = t4.spawnVampire(t4.bob(), VAMP_CHI_THA, 6);
        CardView draba = t4.spawnHandCard(t4.bob(), "100578");
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), actor4);
        assertThat(act4.stealth()).isEqualTo(2);
        t4.passActionImpulse(t4.alice());
        t4.playAction(t4.bob(), "100578_2", chiBob4, draba);
        assertThat(act4.stealth()).isEqualTo(0);

        // 5. Eyes of the Beast (100683): [PRO] +1 intercept, attach to self (-1 stealth), maneuver carryover
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView actor5 = t5.spawnVampire(t5.alice(), VAMP_SABBAT, 6);
        actor5.set(Attributes.STEALTH, 1);
        CardView proBob = t5.spawnVampire(t5.bob(), VAMP_ANARCH, 6); // PRO
        CardView eotb = t5.spawnHandCard(t5.bob(), "100683");
        t5.enterMinionPhase(t5.alice());
        ActionView act5 = t5.declareBleed(t5.alice(), actor5);
        t5.passActionImpulse(t5.alice());
        t5.declareBlock(t5.bob(), proBob);
        t5.playAction(t5.bob(), "100683_2", proBob, eotb);
        assertThat(act5.intercept()).isEqualTo(1);
        assertThat(eotb.region()).isEqualTo(Region.IN_PLAY);

        // 6. Funeral Wake (100797): [NEC] unlock up to 2 undead allies (usable locked)
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView actor6 = t6.spawnVampire(t6.alice(), VAMP_SABBAT, 6);
        CardView necBob = t6.spawnVampire(t6.bob(), VAMP_NEC, 6);
        necBob.set(Attributes.LOCKED, true);
        CardView z1 = t6.spawnAlly(t6.bob(), ALLY_ZOMBIE, 1);
        CardView z2 = t6.spawnAlly(t6.bob(), ALLY_ZOMBIE, 1);
        z1.set(Attributes.LOCKED, true);
        z2.set(Attributes.LOCKED, true);
        CardView fw = t6.spawnHandCard(t6.bob(), "100797");
        t6.enterMinionPhase(t6.alice());
        t6.declareBleed(t6.alice(), actor6);
        t6.passActionImpulse(t6.alice());
        t6.playAction(t6.bob(), "100797_2", necBob, fw,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, z1.id() + "," + z2.id()));
        assertThat(z1.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(z2.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 7. Minor Irritation (101221): when successfully blocking younger vampire before combat -> does not lock for blocking
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView youngActor = t7.spawnVampire(t7.alice(), VAMP_LOW_CAP, 2); // cap 2
        CardView elderBob = t7.spawnVampire(t7.bob(), VAMP_SABBAT, 6); // cap 10
        CardView mi7 = t7.spawnHandCard(t7.bob(), "101221");
        t7.enterMinionPhase(t7.alice());
        t7.declareBleed(t7.alice(), youngActor);
        t7.passActionImpulse(t7.alice());
        t7.declareBlock(t7.bob(), elderBob);
        t7.passActionImpulseTo(t7.alice());
        t7.declareBlocked(t7.alice());
        t7.playAction(t7.bob(), "101221", elderBob, mi7);
        t7.passAllActionImpulse();
        // Resolve the 1-round combat with both dodging so combat ends cleanly
        t7.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t7.chooseStrike(t7.alice(), StrikeKind.DODGE);
        t7.chooseStrike(t7.bob(), StrikeKind.DODGE);
        t7.finishCombat();
        assertThat(elderBob.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 8. Their Master's Voice (101967): Tremere unlock slave Gargoyle (or gargoyle creature ally)
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView actor8 = t8.spawnVampire(t8.alice(), VAMP_SABBAT, 6);
        CardView tremBob = t8.spawnVampire(t8.bob(), VAMP_TREMERE, 6);
        CardView slaveGarg = t8.spawnVampire(t8.bob(), VAMP_GARGOYLE_SLAVE, 5);
        t8.spawnAlly(t8.bob(), ALLY_STONE_DOG, 3);
        slaveGarg.set(Attributes.LOCKED, true);
        CardView tmv = t8.spawnHandCard(t8.bob(), "101967");
        t8.enterMinionPhase(t8.alice());
        t8.declareBleed(t8.alice(), actor8);
        t8.passActionImpulse(t8.alice());
        t8.playAction(t8.bob(), "101967", tremBob, tmv,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, slaveGarg.id()));
        assertThat(slaveGarg.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 9. Veil of Silence (102096): [QUI] successfully blocking vampire gets first strike (hand/melee) & forbids dodge round 1
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView actor9 = t9.spawnVampire(t9.alice(), VAMP_SABBAT, 6);
        CardView quiBob = t9.spawnVampire(t9.bob(), VAMP_QUI, 6);
        CardView vos = t9.spawnHandCard(t9.bob(), "102096");
        t9.enterMinionPhase(t9.alice());
        t9.declareBleed(t9.alice(), actor9);
        t9.passActionImpulse(t9.alice());
        t9.declareBlock(t9.bob(), quiBob);
        t9.passActionImpulseTo(t9.alice());
        t9.declareBlocked(t9.alice());
        t9.playAction(t9.bob(), "102096_2", quiBob, vos);
        t9.passAllActionImpulse();
        CombatView combat9 = t9.currentCombat();
        t9.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat9.legalStrikeCandidates(actor9.id()))
                .noneMatch(c -> c.kind() == StrikeKind.DODGE);
    }

    // -------------------------------------------------------------------------
    // Reactions: Post-Action & Post-Referendum Windows
    // -------------------------------------------------------------------------

    @Test
    void reactionsPostActionAndPostReferendum() {
        // 1. Burnt Offerings (100272): [AUS] after predator's minion successfully bleeds you -> predator burns 1 pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_SABBAT, 6);
        CardView ausBob = t1.spawnVampire(t1.bob(), VAMP_TREMERE, 6);
        CardView bo = t1.spawnHandCard(t1.bob(), "100272");
        int alicePool1 = t1.alice().pool();
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), actor1);
        t1.advanceActionTo(ActionState.POST_ACTION);
        t1.playAction(t1.bob(), "100272_2", ausBob, bo);
        assertThat(t1.alice().pool()).isEqualTo(alicePool1 - 1);
        assertThat(ausBob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 2. Friend of Mine (100792): Anarch [obt] after vampire successfully bleeds you -> acting burns 2 blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView actor2 = t2.spawnVampire(t2.alice(), VAMP_SABBAT, 6);
        CardView anarchBob2 = t2.spawnVampire(t2.bob(), VAMP_ANARCH, 6);
        anarchBob2.set(Disciplines.OBTENEBRATION, DisciplineLevel.INFERIOR);
        CardView fom = t2.spawnHandCard(t2.bob(), "100792");
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), actor2);
        t2.advanceActionTo(ActionState.POST_ACTION);
        t2.playAction(t2.bob(), "100792_3", anarchBob2, fom);
        assertThat(actor2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(anarchBob2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 3. Political Backlash (101413): after referendum fails -> acting controller burns 2 pool
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_TREMERE, 6); // 0 votes
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_ANARCH, 6);
        CardView pol3 = t3.spawnHandCard(t3.alice(), POL_ANARCHIST_UPRISING);
        CardView pb = t3.spawnHandCard(t3.bob(), "101413");
        int alicePool3 = t3.alice().pool();
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), POL_ANARCHIST_UPRISING, actor3, pol3);
        t3.resolveCurrentActionUnblocked();
        t3.advanceReferendumTo(ReferendumState.POLLING);
        t3.passReferendumImpulse(t3.alice());
        t3.castVotes(t3.bob(), bob3, VoteSide.AGAINST, 2);
        t3.advanceReferendumTo(ReferendumState.POST_REFERENDUM);
        t3.passReferendumImpulse(t3.alice());
        ReferendumView ref3 = t3.game().view().currentReferendum().orElseThrow();
        assertThat(ref3.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        assertThat(ref3.outcome()).contains(net.vekn.vtes.enums.ReferendumOutcome.FAILED);
        t3.playAction(t3.bob(), "101413", bob3, pb);
        assertThat(t3.alice().pool()).isEqualTo(alicePool3 - 2);

        // 4. Touch of Pain (101999): [POT] after bleed against you succeeds -> inflict 2 damage on acting minion
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView actor4 = t4.spawnVampire(t4.alice(), VAMP_TREMERE, 6);
        CardView potBob = t4.spawnVampire(t4.bob(), VAMP_SABBAT, 6); // POT
        CardView top = t4.spawnHandCard(t4.bob(), "101999");
        t4.enterMinionPhase(t4.alice());
        t4.declareBleed(t4.alice(), actor4);
        t4.advanceActionTo(ActionState.POST_ACTION);
        t4.playAction(t4.bob(), "101999_2", potBob, top);
        assertThat(actor4.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(potBob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
    }
}
