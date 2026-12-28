package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 7
 * ({@code ActionCardsR.java}: all 37 cards, {@code Rampage} through {@code Rutor's Hand}),
 * verifying zero remaining stubs and end-to-end rules behavior for all 17 newly implemented stubs
 * and key remediated defects.
 */
class ActionShard7AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_PRINCE_8 = "201529";          // Alexa Draper (Camarilla Prince, cap 8)
    private static final String VAMP_SABBAT_10 = "201733";         // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_TREMERE = "201566";           // Patrik Söderberg (Tremere)
    private static final String VAMP_GARGOYLE_SLAVE = "201130";    // Porphyry (Gargoyle enslaved to Tremere, cap 4)
    private static final String VAMP_NOSFERATU_2 = "200346";       // Dimple (Nosferatu, cap 2)
    private static final String VAMP_SER_SUP_6 = "200057";         // Allonzo Montoya (OBF SER, cap 6)
    private static final String VAMP_CHI_PRO_8 = "200050";         // Alexis Sorokin (CEL CHI OBF PRO for, cap 8)
    private static final String VAMP_ANARCH = "201576";            // Aline Gädeke (Anarch)
    private static final String VAMP_KIASYD = "200914";            // Marconius (Kiasyd, cap 9)
    private static final String VAMP_INFERNAL = "200157";          // Baali / Infernal (we can also set Card.INFERNAL)

    // Verified KRCG library IDs
    private static final String ACTION_GOVERN = "100845";          // Govern the Unaligned ([dom])
    private static final String ALLY_MORTAL = "102087";            // Vagabond Mystic (Mortal Ally)
    private static final String RETAINER_RAVEN_SPY = "101550";     // Raven Spy (Retainer)
    private static final String EQUIP_MAGNUM = "100001";           // .44 Magnum (Equipment)
    private static final String LOC_HUNTING_GROUND = "100015";     // Academic Hunting Ground

    private static final List<String> ALL_37_SHARD7_IDS = List.of(
            "101539", "101543", "101546", "101549", "101554", "101555", "101560", "101568",
            "101570", "101571", "101574", "101579", "101582", "101585", "101589", "101593",
            "101603", "101604", "101609", "101613", "101615", "101616", "101617", "101618",
            "101620", "101621", "101624", "101625", "101627", "101632", "101634", "101638",
            "101641", "101652", "101657", "101661", "101664");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all37Shard7ActionCardsAreRegisteredWithNonStubDefinitionsAndAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_37_SHARD7_IDS).hasSize(37);
        for (String id : ALL_37_SHARD7_IDS) {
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
        assertThat(t.env().cards().byId("101546").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101603").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101638").isUnique()).isTrue();
        assertThat(t.env().cards().byId("101641").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
        assertThat(t.env().cards().byId("101661").get(Card.SECT)).isEqualTo(Sect.SABBAT.name());
        assertThat(t.env().cards().byId("101664").get(Card.MAX_ONE_PER_MINION)).isEqualTo("true");
    }

    @Test
    void rastacourereRawRecruitAndRealityWorkEndToEnd() {
        // 1. Rastacourere (101546): attaches to titled vampire (-1 capacity min 1, -1 political stealth, -1 title votes)
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_NOSFERATU_2, 2);
        CardView prince = t.spawnVampire(t.bob(), VAMP_PRINCE_8, 8);
        int capBefore = prince.integerValue(Attributes.CAPACITY, 0).value();
        CardView rasta = t.spawnHandCard(t.alice(), "101546");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), rasta, 0, actor, Arg.of(Attributes.TARGET_MINION, prince.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(rasta.attachedToId()).contains(prince.id());
        assertThat(prince.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(capBefore - 1);
        assertThat(prince.blood()).isEqualTo(capBefore - 1);

        // 2. Raw Recruit (101554): slave Gargoyle holds torpor vampire; Tremere transforms it into a Gargoyle
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView garg = t2.spawnVampire(t2.alice(), VAMP_GARGOYLE_SLAVE, 4);
        CardView trem = t2.spawnVampire(t2.alice(), VAMP_TREMERE, 5);
        CardView torporVictim = t2.spawnTorporVampire(t2.bob(), VAMP_PRINCE_8, 3);
        CardView rawRecruit = t2.spawnHandCard(t2.alice(), "101554");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), rawRecruit, 0, garg, Arg.of(Attributes.TARGET_MINION, torporVictim.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(rawRecruit.region()).isEqualTo(Region.IN_PLAY);
        assertThat(torporVictim.region()).isEqualTo(Region.REMOVED);
        assertThat(torporVictim.blood()).isEqualTo(0);

        // Tremere transforms Raw Recruit into a non-unique Gargoyle with cap 8 and for/pot/vis/FLIGHT
        assertThat(usableActionIds(trem)).contains("101554:transform");
        t2.playAction(t2.alice(), "101554:transform", trem, rawRecruit);
        t2.resolveCurrentActionUnblocked();
        assertThat(rawRecruit.region()).isEqualTo(Region.READY);
        assertThat(rawRecruit.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(rawRecruit.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(8);
        assertThat(CardRequirements.effectiveDisciplineLevel(rawRecruit, Disciplines.FLIGHT))
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 3. Reality (101560) [chi]: attaches to younger vampire; forbids actions except 101560:burn & forbids blocking
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView elder = t3.spawnVampire(t3.alice(), VAMP_CHI_PRO_8, 6);
        CardView younger = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 2);
        CardView reality = t3.spawnHandCard(t3.alice(), "101560");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), reality, 0, elder, Arg.of(Attributes.TARGET_MINION, younger.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(reality.attachedToId()).contains(younger.id());

        // Younger vampire cannot block Alice's bleed
        elder.set(Attributes.LOCKED, false);
        t3.declareBleed(t3.alice(), elder);
        t3.passActionImpulse(t3.alice());
        assertThat(t3.currentAction().isBlockingForbidden(younger)).isTrue();
        t3.resolveCurrentActionUnblocked();

        // On Bob's turn, younger vampire can ONLY burn Reality (cannot bleed)
        t3.enterMinionPhase(t3.bob());
        assertThat(usableActionIds(younger)).contains("101560:burn")
                .doesNotContain(net.vekn.vtes.effects.standard.StandardGameActions.BLEED);
    }

    @Test
    void recureRegenerationReindoctrinationReformationAndRenewedVigorWorkEndToEnd() {
        // 1. Recure of the Homeland (101571): locked Tremere antitribu leaves torpor for 0 blood
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView treAnti = t.spawnTorporVampire(t.alice(), VAMP_TREMERE, 2);
        treAnti.set(Attributes.CLAN, Clan.TREMERE_ANTITRIBU.displayName());
        treAnti.set(Attributes.LOCKED, true);
        CardView recure = t.spawnHandCard(t.alice(), "101571");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), recure, 0, treAnti);
        t.resolveCurrentActionUnblocked();
        assertThat(treAnti.region()).isEqualTo(Region.READY);
        assertThat(treAnti.blood()).isEqualTo(2);

        // 2. Regeneration (101585) [FOR]: torpor vampire gains 5 blood and stays in torpor
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView torp = t2.spawnTorporVampire(t2.alice(), VAMP_CHI_PRO_8, 1);
        torp.set(Attributes.LOCKED, false);
        torp.set(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR);
        CardView regen = t2.spawnHandCard(t2.alice(), "101585");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), regen, 1, torp);
        t2.resolveCurrentActionUnblocked();
        assertThat(torp.region()).isEqualTo(Region.TORPOR);
        assertThat(torp.blood()).isEqualTo(6);

        // 3. Reindoctrination (101589): Tremere takes control of younger Gargoyle and unlocks it
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView trem = t3.spawnVampire(t3.alice(), VAMP_TREMERE, 6);
        trem.set(Attributes.CAPACITY, 8);
        CardView bobGarg = t3.spawnVampire(t3.bob(), VAMP_GARGOYLE_SLAVE, 3);
        bobGarg.set(Attributes.LOCKED, true);
        CardView reind = t3.spawnHandCard(t3.alice(), "101589");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), reind, 0, trem, Arg.of(Attributes.TARGET_MINION, bobGarg.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(bobGarg.controllerId()).isEqualTo(t3.alice().id());
        assertThat(bobGarg.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // 4. Reformation (101582) [dom]: Anarch burns 1 unreduced blood to steal hunting ground
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView anarch = t4.spawnVampire(t4.alice(), VAMP_ANARCH, 4);
        anarch.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        CardView bobHg = t4.spawnInPlayCard(t4.bob(), LOC_HUNTING_GROUND);
        CardView ref = t4.spawnHandCard(t4.alice(), "101582");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), ref, 1, anarch, Arg.of(Attributes.TARGET_CARD, bobHg.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(bobHg.controllerId()).isEqualTo(t4.alice().id());
        assertThat(anarch.blood()).isEqualTo(3);

        // 5. Renewed Vigor (101603) [OBE] (mode 3): refills another ready vampire to capacity
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView obe = t5.spawnVampire(t5.alice(), VAMP_PRINCE_8, 6);
        obe.set(Disciplines.OBEAH, DisciplineLevel.SUPERIOR);
        CardView lowVamp = t5.spawnVampire(t5.alice(), VAMP_SER_SUP_6, 1);
        CardView rv = t5.spawnHandCard(t5.alice(), "101603");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), rv, 3, obe, Arg.of(Attributes.TARGET_MINION, lowVamp.id()));
        t5.resolveCurrentActionUnblocked();
        assertThat(lowVamp.blood()).isEqualTo(6);
    }

    @Test
    void resilientMindRestructureResumeResurrectionAndRetainQuickBloodWorkEndToEnd() {
        // 1. Resilient Mind (101609) [FOR]: attaches & unlocks acting vampire
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_CHI_PRO_8, 6);
        vamp.set(Disciplines.FORTITUDE, DisciplineLevel.SUPERIOR);
        CardView rm = t.spawnHandCard(t.alice(), "101609");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), rm, 1, vamp);
        t.resolveCurrentActionUnblocked();
        assertThat(rm.attachedToId()).contains(vamp.id());
        assertThat(vamp.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // 2. Restructure (101615) [dem]: passive DOES_NOT_UNLOCK + unlock_pay burns 1 pool to unlock
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView dem = t2.spawnVampire(t2.alice(), VAMP_PRINCE_8, 6);
        dem.set(Disciplines.DEMENTATION, DisciplineLevel.INFERIOR);
        CardView bobAlly = t2.spawnAlly(t2.bob(), ALLY_MORTAL, 2);
        bobAlly.set(Attributes.LOCKED, true);
        CardView restr = t2.spawnHandCard(t2.alice(), "101615");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), restr, 0, dem, Arg.of(Attributes.TARGET_MINION, bobAlly.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(restr.attachedToId()).contains(bobAlly.id());
        assertThat(bobAlly.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThan(0);

        t2.enterUnlockPhase(t2.bob());
        assertThat(bobAlly.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(usableActionIds(t2.bob())).contains("101615:unlock_pay");
        int bobPool = t2.bob().pool();
        t2.playAction(t2.bob(), "101615:unlock_pay", t2.bob(), restr);
        assertThat(t2.bob().pool()).isEqualTo(bobPool - 1);
        assertThat(bobAlly.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // 3. Resume the Coil (101616) [nec]: torpor vampire self-rescues for 0 blood
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView torpNec = t3.spawnTorporVampire(t3.alice(), VAMP_NOSFERATU_2, 1);
        torpNec.set(Attributes.LOCKED, false);
        torpNec.set(Disciplines.NECROMANCY, DisciplineLevel.INFERIOR);
        CardView rtc = t3.spawnHandCard(t3.alice(), "101616");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), rtc, 0, torpNec);
        t3.resolveCurrentActionUnblocked();
        assertThat(torpNec.region()).isEqualTo(Region.READY);

        // 4. Resurrection (101617) [OBE]: raises ally burned since last turn unlocked & ready
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView obe = t4.spawnVampire(t4.alice(), VAMP_PRINCE_8, 6);
        obe.set(Disciplines.OBEAH, DisciplineLevel.SUPERIOR);
        CardView ashAlly = t4.spawnAshHeapCard(t4.bob(), ALLY_MORTAL);
        ashAlly.set(Attributes.BURNED_FROM_PLAY, true);
        t4.alice().set(Attributes.RECENT_BURNED_FROM_PLAY, ashAlly.id().toString());
        CardView res = t4.spawnHandCard(t4.alice(), "101617");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), res, 2, obe, Arg.of(Attributes.TARGET_CARD, ashAlly.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(ashAlly.region()).isEqualTo(Region.READY);
        assertThat(ashAlly.controllerId()).isEqualTo(t4.alice().id());
        assertThat(ashAlly.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // 5. Retain the Quick Blood (101618) [CEL][QUI]: attaches & moves stored blood in unlock
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView cq = t5.spawnVampire(t5.alice(), VAMP_CHI_PRO_8, 4);
        cq.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        cq.set(Disciplines.QUIETUS, DisciplineLevel.SUPERIOR);
        CardView rtqb = t5.spawnHandCard(t5.alice(), "101618");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), rtqb, 1, cq);
        t5.resolveCurrentActionUnblocked();
        assertThat(rtqb.attachedToId()).contains(cq.id());

        rtqb.set(Attributes.BLOOD, 2);
        t5.enterUnlockPhase(t5.alice());
        assertThat(usableActionIds(t5.alice())).contains("101618:move_blood");
        t5.playAction(t5.alice(), "101618:move_blood", t5.alice(), rtqb, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(rtqb.optionalInteger(Attributes.BLOOD, -1)).isEqualTo(0);
        assertThat(cq.blood()).isEqualTo(6);
    }

    @Test
    void returnToInnocenceRevelationOfEcstasyRevelationsRiddleRiseAndRubiconWorkEndToEnd() {
        // 1. The Return to Innocence (101620): successful bleed attaches; unlock removes vampire & burns cap prey pool
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView v = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        CardView rti = t.spawnHandCard(t.alice(), "101620");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), rti, 0, v);
        t.resolveCurrentActionUnblocked();
        assertThat(rti.attachedToId()).contains(v.id());

        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.alice());
        assertThat(usableActionIds(t.alice())).contains("101620:unlock_remove");
        t.playAction(t.alice(), "101620:unlock_remove", t.alice(), rti);
        assertThat(v.region()).isEqualTo(Region.REMOVED);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 8);

        // 2. Revelation of Ecstasy (101624) [SER]: can target already-locked prey minion & add corruption
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ser = t2.spawnVampire(t2.alice(), VAMP_SER_SUP_6, 6);
        CardView bobLocked = t2.spawnVampire(t2.bob(), VAMP_NOSFERATU_2, 2);
        bobLocked.set(Attributes.LOCKED, true);
        CardView roe = t2.spawnHandCard(t2.alice(), "101624");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), roe, 1, ser, Arg.of(Attributes.TARGET_MINION, bobLocked.id()));
        t2.resolveCurrentActionUnblocked();
        assertThat(MinionActionResolvers.corruptionCounters(bobLocked, t2.alice().id())).isEqualTo(1);

        // 3. Revelations (101627) [aus]: resolution-time peek, discard & prey draws replacement
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView aus = t3.spawnVampire(t3.alice(), VAMP_PRINCE_8, 6);
        aus.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        CardView bobCard = t3.spawnHandCard(t3.bob(), ACTION_GOVERN);
        t3.spawnLibraryCard(t3.bob(), ACTION_GOVERN);
        CardView rev = t3.spawnHandCard(t3.alice(), "101627");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), rev, 0, aus);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_CARD, bobCard.id());
        assertThat(bobCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t3.bob().hand()).hasSize(1); // Replacement card drawn!

        // 4. Riddle Phantastique (101634): attaches with floor(cap/2) counters; unlock burns 1 counter instead
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView kiasyd = t4.spawnVampire(t4.alice(), VAMP_KIASYD, 5); // cap 9 -> floor(9/2) = 4
        CardView bobVamp = t4.spawnVampire(t4.bob(), VAMP_NOSFERATU_2, 2);
        bobVamp.set(Attributes.LOCKED, true);
        CardView riddle = t4.spawnHandCard(t4.alice(), "101634");
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), riddle, 0, kiasyd, Arg.of(Attributes.TARGET_MINION, bobVamp.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(riddle.attachedToId()).contains(bobVamp.id());
        int initCounters = riddle.optionalInteger(Attributes.COUNTERS, 0);
        assertThat(initCounters).isGreaterThan(0);

        t4.enterUnlockPhase(t4.bob());
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(riddle.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(initCounters - 1);

        // 5. Rise of the Fallen (101638): Infernal puts in play; unlock burns corrupted vampire to burn card
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView inf = t5.spawnVampire(t5.alice(), VAMP_PRINCE_8, 6);
        inf.set(Card.INFERNAL, "true");
        CardView bobV = t5.spawnVampire(t5.bob(), VAMP_NOSFERATU_2, 2);
        MinionActionResolvers.addCorruptionCounter(bobV, t5.alice().id(), 1);
        CardView rotf = t5.spawnHandCard(t5.alice(), "101638");
        t5.game().reconcile();

        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), rotf, 0, inf);
        t5.resolveCurrentActionUnblocked();
        assertThat(rotf.region()).isEqualTo(Region.IN_PLAY);

        t5.enterUnlockPhase(t5.bob());
        assertThat(usableActionIds(t5.bob())).contains("101638:unlock_burn");
        t5.playAction(t5.bob(), "101638:unlock_burn", t5.bob(), rotf, Arg.of(Attributes.TARGET_MINION, bobV.id()));
        assertThat(bobV.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(rotf.region()).isEqualTo(Region.ASH_HEAP);

        // 6. Rubicon (101657): titled vampire burns younger non-titled killer of non-Red List vampire
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView titled = t6.spawnVampire(t6.alice(), VAMP_PRINCE_8, 6);
        CardView killer = t6.spawnVampire(t6.bob(), VAMP_NOSFERATU_2, 2);
        t6.alice().set(Attributes.BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN, killer.id().toString());
        CardView rubicon = t6.spawnHandCard(t6.alice(), "101657");
        t6.game().reconcile();

        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), rubicon, 0, titled, Arg.of(Attributes.TARGET_MINION, killer.id()));
        t6.resolveCurrentActionUnblocked();
        assertThat(killer.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void keyRemediatedShard7DefectsWorkEndToEnd() {
        // 1. Red List (101574): chosen target cannot block the Red List action itself
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView titled = t.spawnVampire(t.alice(), VAMP_PRINCE_8, 6);
        CardView target = t.spawnVampire(t.bob(), VAMP_NOSFERATU_2, 2);
        CardView rl = t.spawnHandCard(t.alice(), "101574");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), rl, 0, titled, Arg.of(Attributes.TARGET_MINION, target.id()));
        t.passActionImpulse(t.alice());
        assertThat(t.currentAction().isBlockingForbidden(target)).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.isRedList().test(t.game(), target)).isTrue();

        // 2. Recruitment Exercise (101570): legally playable even when crypt is empty ([LSJ 20060620])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bh = t2.spawnVampire(t2.alice(), VAMP_SABBAT_10, 6);
        bh.set(Card.BLACK_HAND, "true");
        CardView re = t2.spawnHandCard(t2.alice(), "101570");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        assertThat(t2.alice().crypt()).isEmpty();
        t2.playCardAction(t2.alice(), re, 0, bh);
        t2.resolveCurrentActionUnblocked();
        assertThat(re.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Repair the Undead Flesh (101604) [for]: heals chosen agg damage at 3 blood/pt without altering normal cost
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView v3 = t3.spawnVampire(t3.alice(), VAMP_CHI_PRO_8, 6);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_NOSFERATU_2, 2);
        opp3.set(Attributes.INTERCEPT, 2);
        CardView ruf = t3.spawnHandCard(t3.alice(), "101604");
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), ruf, 0, v3); // [for] -> 3 blood per point
        t3.resolveCurrentActionUnblocked();
        v3.set(Attributes.LOCKED, false);

        CombatView combat3 = t3.bleedAndBlock(t3.alice(), v3, t3.bob(), opp3);
        combat3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat3.nextDamageSequence())
                .targetMinionId(v3.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp3.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build());
        t3.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        t3.passCombatImpulseTo(t3.alice());
        assertThat(usableActionIds(v3)).contains("101604:mend_agg");
        t3.playAction(t3.alice(), "101604:mend_agg", v3, ruf, Arg.of(Attributes.AMOUNT, "1"));
        assertThat(v3.blood()).isEqualTo(3); // Paid 3 blood for 1 agg point!
        assertThat(combat3.pendingDamagePackets().stream()
                .filter(p -> v3.id().equals(p.targetMinionId()) && p.damageType() == DamageType.AGGRAVATED)
                .mapToInt(DamagePacket::remaining)
                .sum()).isEqualTo(1);

        // 4. Rumble (101661): burns 1 pool from acting player even when BLOCKED if actor leaves ready
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView sab = t4.spawnVampire(t4.alice(), VAMP_SABBAT_10, 6);
        CardView blocker = t4.spawnVampire(t4.bob(), VAMP_PRINCE_8, 6);
        blocker.set(Attributes.INTERCEPT, 2);
        CardView rumble = t4.spawnHandCard(t4.alice(), "101661");
        t4.game().reconcile();

        int alicePoolBefore = t4.alice().pool();
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), rumble, 0, sab, Arg.of(Attributes.TARGET_MINION, blocker.id()));
        t4.passActionImpulse(t4.alice());
        CombatView combat4 = t4.declareBlock(t4.bob(), blocker).passActionImpulse(t4.bob())
                .passAllActionImpulse().currentCombat();
        assertThat(combat4).isNotNull();
        sab.moveTo(Region.TORPOR);
        t4.game().queue().push(Events.resumeActionAfterCombat(combat4.id(), null));
        t4.game().handleAllEvents();
        assertThat(t4.alice().pool()).isEqualTo(alicePoolBefore - 1);
    }
}
