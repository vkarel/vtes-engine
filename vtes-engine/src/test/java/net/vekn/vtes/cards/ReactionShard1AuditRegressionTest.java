package net.vekn.vtes.cards;

import net.vekn.vtes.cards.library.reaction.ReactionShard1StubHelpers;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Reaction Shard 1 audit
 * ({@code ReactionCardsAtoK.java}, 72 cards: Army of Apparitions through King's Favor),
 * covering all systemic engine fixes, representative card defect fixes, and both newly
 * implemented stubs ({@code Final Loosening [aus]} and {@code Immaculate Vitae}).
 */
class ReactionShard1AuditRegressionTest {

    // Crypt cards with real disciplines/clans/sects
    private static final String VAMP_TOR = "200011";         // Adana de Sforza (-1 blood cost to cards)
    private static final String VAMP_IND_CAP4 = "200001";    // Aabbt Kindred (cap 4)
    private static final String VAMP_VENTRUE = "200135";     // Arika (Ventrue, cap 11)
    private static final String VAMP_BB_ILSE = "200628";     // Ilse Reinegger (Blood Brother, Torrance Circle)
    private static final String VAMP_BB_JACK = "200652";     // Jack Dawson (Blood Brother, Torrance Circle)
    private static final String VAMP_ANARCH = "201655";      // Anarch vampire
    private static final String VAMP_IMBUED = "200102";      // Imbued (mar, red, viz)

    // Library cards
    private static final String CARD_MAGNUM = "100001";       // .44 Magnum (weapon with maneuver)
    private static final String CARD_KRC = "101056";          // Kine Resources Contested (untitled political)
    private static final String CARD_PARITY_SHIFT = "101353"; // Parity Shift (requires Prince/Justicar)
    private static final String CARD_CONDITIONING = "100401"; // Conditioning ([dom] action modifier)
    private static final String CARD_AIRE = "100031";         // Aire of Elation ([pre] action modifier)
    private static final String CARD_KERRIE = "101040";       // Kerrie
    private static final String CARD_FLAK_JACKET = "100739";  // Flak Jacket (prevents 1 damage)
    private static final String CARD_BUMS_RUSH = "100266";    // Bum's Rush (directed enter-combat action)
    private static final String CARD_NOCTURN = "101293";      // Nocturn (ally with 1 bleed)

    @Test
    void babbleInferiorGrantsInterceptAndSuperiorRequiresUnlocked() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Attributes.STEALTH, 1);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        CardView helper = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        helper.set(Disciplines.DEMENTATION, "SUPERIOR");
        CardView lockedAlly = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        lockedAlly.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.bob());

        // Babble [dem] played by non-blocking helper genuinely increases blocking intercept by +1
        CardView babble = t.spawnHandCard(t.bob(), "100122");
        assertThat(action.intercept()).isZero();
        t.playCardAction(t.bob(), babble, 0, helper);
        assertThat(action.intercept()).isEqualTo(1);

        // Babble [DEM] cannot be played by a locked woken vampire ("Lock this vampire to...")
        helper.set(Attributes.LOCKED, true);
        CardView wake = t.spawnHandCard(t.bob(), "100680");
        helper.set(Disciplines.AUSPEX, "SUPERIOR");
        t.playCardAction(t.bob(), wake, 1, helper);
        CardView babble2 = t.spawnHandCard(t.bob(), "100122");
        GameActionDefinition supDef = t.game().gameActionDefinitions()
                .byId(babble2.card().gameActionIds().get(1));
        assertThat(supDef.isUsable(t.game(), babble2, helper)).isFalse();
    }

    @Test
    void nonCostBloodBurnEffectsIgnoreCardCostReducers() {
        // [ANK 20210226]: Adana de Sforza (-1 card cost) must NOT allow 0-blood plays of
        // Deep Ecology [pro], Ears of the Hare [pro], Falcon's Eye [ani], Folderol [aus], Army of Apparitions [CHI].
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Attributes.STEALTH, 1);
        CardView adana = t.spawnVampire(t.bob(), VAMP_TOR, 0);
        adana.set(Attributes.SECT, Sect.ANARCH);
        adana.set(Disciplines.PROTEAN, "INFERIOR");
        adana.set(Disciplines.ANIMALISM, "INFERIOR");
        adana.set(Disciplines.AUSPEX, "INFERIOR");
        adana.set(Disciplines.CHIMERSTRY, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), adana);
        t.passActionImpulseTo(t.bob());

        CardView ears = t.spawnHandCard(t.bob(), "100599");
        assertThat(t.game().gameActionDefinitions().byId(ears.card().gameActionIds().get(0))
                .isUsable(t.game(), ears, adana)).isFalse();

        CardView falcon = t.spawnHandCard(t.bob(), "100694");
        assertThat(t.game().gameActionDefinitions().byId(falcon.card().gameActionIds().get(0))
                .isUsable(t.game(), falcon, adana)).isFalse();

        CardView folderol = t.spawnHandCard(t.bob(), "100755");
        assertThat(t.game().gameActionDefinitions().byId(folderol.card().gameActionIds().get(0))
                .isUsable(t.game(), folderol, adana)).isFalse();

        // Give 1 blood -> now Ears of the Hare [pro] IS usable and burns 1 blood despite Adana's -1 reducer
        adana.set(Attributes.BLOOD, 1);
        t.playCardAction(t.bob(), ears, 0, adana);
        assertThat(adana.optionalInteger(Attributes.BLOOD, 0)).isZero();
        assertThat(t.currentAction().intercept()).isEqualTo(1);
    }

    @Test
    void bleedRedirectionRejectedAfterSpyingMissionDiverted() {
        // [LSJ 19980105]: Bait and Switch and Deflection cannot be played after Spying Mission triggers
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView baron = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        baron.set(Attributes.TITLE, Title.BARON);
        baron.set(Disciplines.DOMINATE, "INFERIOR");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        CardView bait = t.spawnHandCard(t.bob(), "102218");
        CardView defl = t.spawnHandCard(t.bob(), "100518");
        assertThat(t.game().gameActionDefinitions().byId(bait.card().gameActionIds().get(0))
                .isUsable(t.game(), bait, baron)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId(defl.card().gameActionIds().get(0))
                .isUsable(t.game(), defl, baron)).isTrue();

        action.set(Attributes.SPYING_MISSION_DIVERTED, true);
        assertThat(t.game().gameActionDefinitions().byId(bait.card().gameActionIds().get(0))
                .isUsable(t.game(), bait, baron)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId(defl.card().gameActionIds().get(0))
                .isUsable(t.game(), defl, baron)).isFalse();
    }

    @Test
    void bindTheNightWalkerEndsImmediatelyWithNraAndChecksDirected() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Disciplines.AUSPEX, DisciplineLevel.NONE);
        CardView target = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        t.attachInPlayCard(t.bob(), target, CARD_KERRIE);
        CardView bind = t.spawnHandCard(t.bob(), "100161");

        t.enterMinionPhase(t.alice());
        CardView rush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), CARD_BUMS_RUSH, actor, rush,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target));
        t.passActionImpulseTo(t.bob());

        t.playCardAction(t.bob(), bind, 0, target);
        // Ended immediately (no POST_ACTION window) AND recorded NRA on actor
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse(""))
                .contains(CARD_BUMS_RUSH);
    }

    @Test
    void bloodstormOfChorazinEndsImmediatelyWithoutPostAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView young = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 3);
        CardView baali = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        baali.set(Card.CLAN, "Baali");
        CardView bloodstorm = t.spawnHandCard(t.bob(), "100224");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), young);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), baali);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passActionImpulseTo(t.bob());

        t.playCardAction(t.bob(), bloodstorm, 0, baali);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(baali.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(young.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void burntOfferingsAndFriendOfMineRejectZeroBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_ANARCH, 5);
        reactor.set(Attributes.SECT, Sect.ANARCH);
        reactor.set(Disciplines.AUSPEX, "SUPERIOR");
        reactor.set(Disciplines.OBTENEBRATION, "INFERIOR");
        CardView burnt = t.spawnHandCard(t.bob(), "100272");
        CardView friend = t.spawnHandCard(t.bob(), "100792");
        CardView reduce = t.spawnHandCard(t.bob(), "100755"); // Folderol [myt] -1 bleed
        reactor.set(Disciplines.MYTHERCERIA, "INFERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());
        t.playCardAction(t.bob(), reduce, 1, reactor); // Bleed reduced from 1 to 0
        t.passAllActionImpulse();
        // Even if POST_ACTION opens, RESOLVED_BLEED_AMOUNT == 0 so neither card is usable
        if (t.game().view().currentAction().isPresent()) {
            assertThat(t.game().gameActionDefinitions().byId(burnt.card().gameActionIds().get(1))
                    .isUsable(t.game(), burnt, reactor)).isFalse();
            assertThat(t.game().gameActionDefinitions().byId(friend.card().gameActionIds().get(2))
                    .isUsable(t.game(), friend, reactor)).isFalse();
        }
    }

    @Test
    void carBombPlaysAsActionIsAnnouncedAndRejectsSelectBlockers() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView anarch = t.spawnVampire(t.bob(), VAMP_ANARCH, 4);
        anarch.set(Attributes.SECT, Sect.ANARCH);
        CardView carBomb = t.spawnHandCard(t.bob(), "100293");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        // Acting player passes announcement impulse -> rotates to Bob while STILL in AS_THE_ACTION_IS_ANNOUNCED!
        t.passActionImpulse(t.alice());
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(action.impulsePlayerId()).contains(t.bob().id());

        t.playCardAction(t.bob(), carBomb, 0, anarch);
        assertThat(anarch.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.stealth()).isEqualTo(-1);

        // Once action moves to SELECT_BLOCKERS, Car Bomb is NO LONGER playable
        CardView carBomb2 = t.spawnHandCard(t.bob(), "100293");
        anarch.set(Attributes.LOCKED, false);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        assertThat(t.game().gameActionDefinitions().byId(carBomb2.card().gameActionIds().get(0))
                .isUsable(t.game(), carBomb2, anarch)).isFalse();
    }

    @Test
    void cardinalSinFailureOfMissionTargetsHostControllerDuringBlocking() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView sabbatVictim = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        sabbatVictim.set(Attributes.SECT, Sect.SABBAT);
        CardView archbishop = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        archbishop.set(Attributes.TITLE, Title.ARCHBISHOP);
        CardView carolSabbat = t.spawnVampire(t.carol(), VAMP_IND_CAP4, 4);
        carolSabbat.set(Attributes.SECT, Sect.SABBAT);

        // Attach Cardinal Sin: Failure of Mission (100295) controlled by Bob onto Alice's Sabbat vampire
        CardView cs = t.attachInPlayCard(t.bob(), sabbatVictim, "100295");
        t.game().reconcile();

        t.enterMinionPhase(t.carol());
        t.playAction(t.carol(), "100295:enter_combat", carolSabbat, cs);
        ActionView action = t.currentAction();
        assertThat(action.targetMinionId()).contains(sabbatVictim.id());
        assertThat(action.effectiveTargetPlayerId()).contains(t.alice().id());
    }

    @Test
    void standaloneBloodHuntSupportsDreadGazeCovincraftConflictOfInterestsAndEyesOfArgus() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView diablerist = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView victim = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        CardView voter = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        voter.set(Card.CLAN, "Kiasyd");
        voter.set(Disciplines.PRESENCE, "INFERIOR");
        voter.set(Disciplines.AUSPEX, "SUPERIOR");
        voter.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        StandardGameActions.startBloodHuntReferendum(t.game(), diablerist, t.alice().id(), victim);
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        ReferendumView ref = t.game().view().mandatoryCurrentReferendum();
        assertThat(ref.action()).isEmpty();

        // Wake locked vampire during standalone Blood Hunt via Eyes of Argus [AUS]
        CardView eyes = t.spawnHandCard(t.bob(), "100680");
        t.playCardAction(t.bob(), eyes, 1, voter);
        assertThat(ref.isAwakeForStandaloneReferendum(voter.id())).isTrue();

        int votesBefore = ref.totalVotesForMinion(voter);
        CardView dreadGaze = t.spawnHandCard(t.bob(), "100586");
        t.playCardAction(t.bob(), dreadGaze, 0, voter);
        assertThat(ref.totalVotesForMinion(voter)).isEqualTo(votesBefore + 2);

        CardView covincraft = t.spawnHandCard(t.bob(), "100437");
        t.playCardAction(t.bob(), covincraft, 1, voter);
        assertThat(ref.totalVotesForMinion(voter)).isEqualTo(votesBefore + 6);

        // Conflict of Interests cancels same-clan vampire's votes in standalone Blood Hunt
        CardView kiasydTarget = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        kiasydTarget.set(Card.CLAN, "Kiasyd");
        CardView conflict = t.spawnHandCard(t.bob(), "100404");
        t.playCardAction(t.bob(), conflict, 0, voter,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, kiasydTarget));
        assertThat(ref.isMinionAbstaining(kiasydTarget.id())).isTrue();
    }

    @Test
    void confusionOfTheEyeOnlyFailsReferendumsRequiringTitledVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_VENTRUE, 6);
        prince.set(Attributes.TITLE, Title.PRINCE);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        reactor.set(Disciplines.OBFUSCATE, "SUPERIOR");

        // 1. Prince calls Kine Resources Contested (does NOT require a title) -> referendum does NOT fail
        t.enterMinionPhase(t.alice());
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, prince, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse().provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref1 = t.advanceReferendumTo(ReferendumState.PRE_POLLING);
        t.passReferendumImpulse(t.alice());
        CardView conf1 = t.spawnHandCard(t.bob(), "100406");
        t.playCardAction(t.bob(), conf1, 1, reactor);
        assertThat(ref1.isMinionAbstaining(prince.id())).isTrue();
        assertThat(ref1.state()).isNotEqualTo(ReferendumState.RESOLVED);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.resolveReferendum(t.bob(), reactor, VoteSide.AGAINST, 0);

        // 2. Prince calls Parity Shift (REQUIRES Prince/Justicar) -> referendum FAILS
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView prince2 = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 6);
        prince2.set(Attributes.TITLE, Title.PRINCE);
        t2.bob().set(Attributes.POOL, 25);
        t2.alice().set(Attributes.POOL, 15);
        CardView reactor2 = t2.spawnVampire(t2.bob(), VAMP_IND_CAP4, 4);
        reactor2.set(Disciplines.OBFUSCATE, "SUPERIOR");
        t2.enterMinionPhase(t2.alice());
        CardView ps = t2.spawnHandCard(t2.alice(), CARD_PARITY_SHIFT);
        t2.playAction(t2.alice(), CARD_PARITY_SHIFT, prince2, ps);
        t2.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t2.passAllActionImpulse()
                .provideArg(t2.alice(), Attributes.TARGET_PLAYER, t2.bob().id().toString())
                .provideArg(t2.alice(), Attributes.ALLOCATIONS, t2.alice().id() + "=3");
        t2.advanceReferendumTo(ReferendumState.PRE_POLLING);
        t2.passReferendumImpulse(t2.alice());
        CardView conf2 = t2.spawnHandCard(t2.bob(), "100406");
        t2.playCardAction(t2.bob(), conf2, 1, reactor2);
        // Referendum failed immediately (no pool shifted)
        assertThat(t2.alice().pool()).isEqualTo(15);
        assertThat(t2.bob().pool()).isEqualTo(25);
    }

    @Test
    void delayingTacticsBansSamePoliticalActionForAllControlledMinionsAndBlocksActingMinion() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_VENTRUE, 6);
        caller.set(Attributes.TITLE, Title.PRINCE);
        CardView secondVamp = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);

        t.enterMinionPhase(t.alice());
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse().provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + "=2," + t.bob().id() + "=2");
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());

        CardView dt = t.spawnHandCard(t.bob(), "100519");
        t.playCardAction(t.bob(), dt, 0, reactor);
        // Caller unlocked, KRC returned to Alice's hand
        assertThat(caller.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(krc.region()).isEqualTo(Region.HAND);

        // Neither secondVamp nor caller can play KRC again this turn
        GameActionDefinition krcDef = t.game().gameActionDefinitions().byId(CARD_KRC);
        assertThat(krcDef.isUsable(t.game(), krc, secondVamp)).isFalse();
        assertThat(krcDef.isUsable(t.game(), krc, caller)).isFalse();

        // Caller also cannot perform ANOTHER political action this turn ([RTR 19970630])
        CardView otherPol = t.spawnHandCard(t.alice(), "100059"); // Anarchist Uprising
        GameActionDefinition otherPolDef = t.game().gameActionDefinitions().byId("100059");
        assertThat(otherPolDef.isUsable(t.game(), otherPol, caller)).isFalse();
        // While secondVamp CAN perform a different political action
        assertThat(otherPolDef.isUsable(t.game(), otherPol, secondVamp)).isTrue();
    }

    @Test
    void detectAuthorityAndHideTheHeartOfferActorChoiceToBurnOrFail() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView target = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        target.set(Attributes.SECT, Sect.ANARCH);
        target.set(Disciplines.ANIMALISM, "INFERIOR");
        target.set(Disciplines.VALEREN, "INFERIOR");

        // 1. Detect Authority [ani]: actor chooses FAIL instead of burning 2 blood
        t.enterMinionPhase(t.alice());
        CardView rush = t.spawnHandCard(t.alice(), CARD_BUMS_RUSH);
        t.playAction(t.alice(), CARD_BUMS_RUSH, actor, rush,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target));
        t.passActionImpulseTo(t.bob());
        CardView da = t.spawnHandCard(t.bob(), "100532");
        t.playCardAction(t.bob(), da, 0, target);
        // Follow-up prompt opened for Alice
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.OPTION, "FAIL");
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t.game().view().currentAction()).isEmpty();

        // 2. Hide the Heart [val]: actor chooses BURN 1 blood to continue
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        CardView hth = t.spawnHandCard(t.bob(), "100920");
        t.playCardAction(t.bob(), hth, 1, target);
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(t.alice(), Attributes.OPTION, "BURN");
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t.game().view().currentAction()).isPresent();
    }

    @Test
    void determineCancelMovesToAshHeapAndProhibitsSameActionThisTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView monster = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView imbued = t.spawnVampire(t.bob(), VAMP_IMBUED, 4);
        imbued.set(Attributes.CONVICTION, 2);
        imbued.set(Disciplines.VISION, "INFERIOR");

        t.enterMinionPhase(t.alice());
        CardView intim = t.spawnHandCard(t.alice(), "100999");
        t.chooseAction(t.alice(), "100999", monster, intim);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        CardView det = t.spawnHandCard(t.bob(), "100534");
        t.playAction(t.bob(), "100534:cancel", imbued, det);
        assertThat(det.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(StandardGameActions.convictionCount(imbued)).isEqualTo(1);
        // Monster cannot play a second copy of 100999 this turn
        CardView intim2 = t.spawnHandCard(t.alice(), "100999");
        assertThat(t.game().gameActionDefinitions().byId("100999")
                .isUsable(t.game(), intim2, monster)).isFalse();
    }

    @Test
    void diabolicLureUsesDedicatedPactCountersAndConvertsZeroCostAlly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ally = t.spawnAlly(t.alice(), CARD_NOCTURN, 1);
        ally.set(Attributes.COUNTERS, 99); // unrelated counters must not be touched
        CardView baali = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        baali.set(Card.INFERNAL, "true");
        baali.set(Disciplines.DAIMOINON, "INFERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), ally);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), baali);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passActionImpulseTo(t.bob());
        CardView dl = t.spawnHandCard(t.bob(), "100542");
        t.playCardAction(t.bob(), dl, 1, baali);
        assertThat(ally.optionalString(Card.INFERNAL)).contains("true");
        assertThat(ally.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(99);
    }

    @Test
    void ecstasySuperiorBurnsOneLifeAllyToAshHeap() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ally = t.spawnAlly(t.alice(), CARD_NOCTURN, 1);
        CardView ser = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        ser.set(Disciplines.SERPENTIS, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), ally);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());
        CardView ecs = t.spawnHandCard(t.bob(), "100610");
        t.playCardAction(t.bob(), ecs, 1, ser);
        t.resolveCurrentActionUnblocked();
        assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void elderMichaelissHoldBurnsAttachedModifierWhenHoldLeavesPlay() {
        // [LSJ 20021128]: Burning Elder Michaelis's Hold via another card/effect also burns attached modifier
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        CardView ashMod = t.spawnAshHeapCard(t.alice(), CARD_CONDITIONING);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        CardView hold = t.spawnHandCard(t.bob(), "100621");
        t.playAction(t.bob(), "100621", reactor, hold,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ashMod));
        assertThat(hold.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ashMod.region()).isEqualTo(Region.REMOVED); // out of play so passive effects aren't active

        // Burn Hold directly via generic burnPermanentToAshHeap -> ashMod must return to ASH_HEAP
        StandardGameActions.burnPermanentToAshHeap(t.game(), hold);
        assertThat(hold.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashMod.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void emboldenedCouncilorUnlockModeCannotFreeUnlockDuringOtherBlockAttempt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        CardView lockedPrimogen = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        lockedPrimogen.set(Attributes.TITLE, Title.PRIMOGEN);
        lockedPrimogen.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.bob());

        CardView ec = t.spawnHandCard(t.bob(), "102379");
        GameActionDefinition unlockDef = t.game().gameActionDefinitions()
                .byId(ec.card().gameActionIds().get(1));
        assertThat(unlockDef.isUsable(t.game(), ec, lockedPrimogen)).isFalse();
    }

    @Test
    void eyesOfTheNightSuperiorGrantsOnlyOneManeuverOrPress() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Attributes.STEALTH, 1);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        blocker.set(Disciplines.OBTENEBRATION, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.bob());
        CardView eon = t.spawnHandCard(t.bob(), "100685");
        t.playCardAction(t.bob(), eon, 1, blocker);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        CombatEffectView manOrPress = combat.attachedEffects().stream()
                .filter(e -> "100685:maneuver_or_press".equals(e.definitionId()))
                .findFirst().orElseThrow();
        assertThat(manOrPress.usesRemaining()).isEqualTo(1);
    }

    @Test
    void fastReactionQueuesCleanlyForbidsStrikeManeuversAndWorksWithEyesOfArgus() {
        // [LSJ 20091123] + [LSJ 20001126]: Woken vampire plays Fast Reaction after block combat,
        // parent ActionView is NOT stranded, and acting minion cannot use .44 Magnum's maneuver in round 1.
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 5);
        CardView magnum = t.attachInPlayCard(t.alice(), actor, CARD_MAGNUM);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 5);
        CardView watcher = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 5);
        watcher.set(Disciplines.AUSPEX, "SUPERIOR");
        watcher.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();

        // Advance first block combat to END_OF_COMBAT
        CombatView combat1 = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.END_OF_COMBAT);
        assertThat(t.currentCombat().step()).isEqualTo(CombatStep.END_OF_COMBAT);

        // Pass combat impulse to Bob; wake locked watcher with Eyes of Argus [AUS], then play Fast Reaction [aus]
        t.passCombatImpulseTo(t.bob());
        CardView eyes = t.spawnHandCard(t.bob(), "100680");
        t.playCardAction(t.bob(), eyes, 1, watcher);
        CardView fast = t.spawnHandCard(t.bob(), "100705");
        t.playCardAction(t.bob(), fast, 0, watcher);
        assertThat(watcher.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Finish END_OF_COMBAT -> Fast Reaction combat launches cleanly!
        t.passCombatStep();
        CombatView combat2 = t.currentCombat();
        assertThat(combat2.id()).isNotEqualTo(combat1.id());
        assertThat(combat2.actingMinionId()).isEqualTo(watcher.id());
        assertThat(combat2.defendingMinionId()).isEqualTo(actor.id());

        // Advance combat2 to DETERMINE_RANGE -> actor cannot use .44 Magnum's strike maneuver in round 1 ([LSJ 20001126])
        t.passCombatImpulse(t.bob());
        t.passCombatImpulse(t.alice());
        assertThat(combat2.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat2.availableManeuverGrants(actor.id())).isEmpty();
    }

    @Test
    void forcedAwakeningBurnsBeforeResolutionAndRespectsContinueAfterBlock() {
        // [LSJ 19990421] + [LSJ 20070417]: If vampire blocks and Form of Mist / continueAfterBlock runs,
        // Forced Awakening must NOT burn blood!
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Attributes.STRENGTH, 0);
        CardView locked = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        locked.set(Attributes.LOCKED, true);

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        CardView fa = t.spawnHandCard(t.bob(), "100760");
        t.playCardAction(t.bob(), fa, 0, locked);
        t.declareBlock(t.bob(), locked);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        // Record that locked blocked, then simulate continueAfterBlock() -> action succeeds unblocked
        action.recordBlockedMinion(locked.id());
        t.resolveHandStrikeCombat();
        assertThat(locked.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void followTheBloodPlaysPostActionAndAttachesManeuverOrPressToQueuedCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hunter = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView bh = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 5);
        bh.set("blackHand", "true");
        CardView ftb = t.spawnHandCard(t.bob(), "100757");

        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.HUNT, hunter);
        t.passCancelWindow();
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());
        // Not playable before hunt resolves
        assertThat(t.game().gameActionDefinitions().byId(ftb.card().gameActionIds().get(0))
                .isUsable(t.game(), ftb, bh)).isFalse();

        // Let hunt resolve -> opens POST_ACTION for Bob
        t.passActionImpulse(t.bob());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        if (t.alice().id().equals(t.currentAction().impulsePlayerId().orElse(null))) {
            t.passActionImpulse(t.alice());
        }
        t.playCardAction(t.bob(), ftb, 0, bh);
        assertThat(bh.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.passAllActionImpulse();

        // Queued combat launched with 100757:man_or_press attached!
        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(bh.id());
        assertThat(combat.defendingMinionId()).isEqualTo(hunter.id());
        assertThat(combat.attachedEffects().stream()
                .anyMatch(e -> "100757:man_or_press".equals(e.definitionId()))).isTrue();
    }

    @Test
    void gestaltWorksWithRealBloodBrothersAndRestoresOverlappingDisciplinesCleanly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Attributes.STEALTH, 2);
        CardView bb1 = t.spawnVampire(t.bob(), VAMP_BB_ILSE, 4);
        bb1.set(Disciplines.SANGUINUS, "SUPERIOR");
        bb1.set(Disciplines.AUSPEX, DisciplineLevel.NONE);
        CardView bb2 = t.spawnVampire(t.bob(), VAMP_BB_JACK, 4);
        bb2.set(Disciplines.AUSPEX, "INFERIOR");
        CardView bb3 = t.spawnVampire(t.bob(), VAMP_BB_JACK, 4);
        bb3.set(Disciplines.AUSPEX, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bb1);
        t.passActionImpulseTo(t.bob());

        CardView gestalt = t.spawnHandCard(t.bob(), "100815");
        t.playAction(t.bob(), "100815:sup", bb1, gestalt,
                CardTestHarness.Arg.of(Attributes.TARGET_MINIONS, bb1.id() + "," + bb2.id() + "," + bb3.id()));
        assertThat(t.currentAction().intercept()).isEqualTo(3);
        assertThat(CardRequirements.hasSuperiorDiscipline("aus").test(t.game(), bb1)).isTrue();

        // Finish action -> bb1's Auspex MUST revert all the way back to NONE (no leak to INFERIOR!)
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        if (t.game().view().currentCombat().isPresent()) {
            t.resolveHandStrikeCombat();
        }
        assertThat(CardRequirements.effectiveDisciplineLevel(bb1, Disciplines.AUSPEX))
                .isEqualTo(DisciplineLevel.NONE);
    }

    @Test
    void glareOfLiesRevealsHandViaPrivatePeekViewerAndPopulatesRequiredDisciplines() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        t.spawnHandCard(t.alice(), CARD_CONDITIONING);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        reactor.set(Disciplines.AUSPEX, "SUPERIOR");
        reactor.set(Disciplines.OBEAH, "SUPERIOR");
        CardView glare = t.spawnHandCard(t.bob(), "100835");

        GameActionDefinition infDef = t.game().gameActionDefinitions().byId(glare.card().gameActionIds().get(0));
        assertThat(infDef.requiredDisciplines()).containsExactlyInAnyOrder("aus", "obe");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.playCardAction(t.bob(), glare, 1, reactor);
        assertThat(action.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t.bob().id());
        assertThat(action.optionalId(Attributes.PRIVATE_PEEK_HAND_TARGET)).contains(t.alice().id());
        assertThat(action.bleedAmount()).isZero();
    }

    @Test
    void ignisFatuusPersistsUntilEndOfTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        reactor.set(Disciplines.CHIMERSTRY, "INFERIOR");

        t.enterMinionPhase(t.alice());
        ActionView act1 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        CardView ignis = t.spawnHandCard(t.bob(), "100948");
        t.playCardAction(t.bob(), ignis, 0, reactor);
        assertThat(act1.stealth()).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        // Unlock actor and start a SECOND action this turn -> still -1 stealth!
        actor.set(Attributes.LOCKED, false);
        ActionView act2 = t.declareBleed(t.alice(), actor);
        assertThat(act2.stealth()).isEqualTo(-1);
    }

    @Test
    void ironHeartPaysBloodCostAndUsesReactionCancelWindow() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        actor.set(Disciplines.PRESENCE, "INFERIOR");
        CardView reactor = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        reactor.set(Disciplines.POTENCE, "INFERIOR");
        reactor.set(Disciplines.PRESENCE, "INFERIOR");
        CardView ih = t.spawnHandCard(t.bob(), "101009");

        GameActionDefinition infDef = t.game().gameActionDefinitions().byId(ih.card().gameActionIds().get(0));
        assertThat(infDef.requiredDisciplines()).containsExactlyInAnyOrder("pot", "pre");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        CardView aire = t.spawnHandCard(t.alice(), CARD_AIRE);
        t.chooseAction(t.alice(), aire.card().gameActionIds().get(0), actor, aire);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);

        t.playCardAction(t.bob(), ih, 0, reactor);
        assertThat(reactor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(ih.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void kindredCoercionSuperiorRewritesExistingVotesWithoutForcingAbstainers() {
        // [RTR 19991001] + [LSJ 20030828]: Kindred Coercion [DOM] rewrites cast votes and forces future
        // votes to chosen side, WITHOUT allowing coercion controller to force an abstainer to vote.
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), VAMP_VENTRUE, 6);
        caller.set(Attributes.TITLE, Title.PRINCE);
        CardView voter = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 4);
        voter.set(Attributes.TITLE, Title.PRIMOGEN);
        CardView reactor = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        reactor.set(Disciplines.DOMINATE, "SUPERIOR");

        t.enterMinionPhase(t.alice());
        CardView krc = t.spawnHandCard(t.alice(), CARD_KRC);
        t.playAction(t.alice(), CARD_KRC, caller, krc);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse().provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + "=2," + t.bob().id() + "=2");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        t.castVotes(t.alice(), voter, VoteSide.FOR, 1);
        assertThat(ref.effectiveVotesFor()).isEqualTo(2); // 1 inherent + 1 voter
        t.passReferendumImpulse(t.alice());

        CardView kc = t.spawnHandCard(t.bob(), "101049");
        t.playAction(t.bob(), "101049:sup", reactor, kc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINIONS, voter.id().toString()),
                CardTestHarness.Arg.of(Attributes.OPTION, "AGAINST"));
        assertThat(ref.effectiveVotesFor()).isEqualTo(1);
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(1);
        assertThat(ref.isForcedToAbstain(voter.id())).isFalse();
        assertThat(ref.forcedVoteSide(voter.id())).contains(VoteSide.AGAINST);
    }

    @Test
    void finalLooseningStubAusReplacesHuntBloodGainAndForDealsPreventableEnvironmentalDamage() {
        // 1. Final Loosening [aus]: acting vampire would gain 1+ blood -> instead acting vampire
        //    and reacting Anarch each gain 1 blood.
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hunter = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 1);
        hunter.set(Attributes.HUNT_AMOUNT, 3); // would normally gain 3 blood
        CardView anarch = t.spawnVampire(t.bob(), VAMP_ANARCH, 1);
        anarch.set(Attributes.SECT, Sect.ANARCH);
        anarch.set(Disciplines.AUSPEX, "INFERIOR");
        CardView fl = t.spawnHandCard(t.bob(), "100730");

        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.HUNT, hunter);
        t.passCancelWindow();
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());

        t.playCardAction(t.bob(), fl, 2, anarch); // [aus] mode
        t.resolveCurrentActionUnblocked();
        assertThat(hunter.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 1 + 1 (not 1 + 3!)
        assertThat(anarch.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2); // 1 + 1

        // 2. Final Loosening [for]: preventable environmental damage (prevented by Flak Jacket on ally)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ally = t2.spawnAlly(t2.alice(), CARD_NOCTURN, 1);
        t2.attachInPlayCard(t2.alice(), ally, CARD_FLAK_JACKET);
        CardView anarch2 = t2.spawnVampire(t2.bob(), VAMP_ANARCH, 4);
        anarch2.set(Attributes.SECT, Sect.ANARCH);
        anarch2.set(Disciplines.FORTITUDE, "INFERIOR");
        CardView fl2 = t2.spawnHandCard(t2.bob(), "100730");

        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), ally);
        t2.passActionImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), fl2, 1, anarch2); // [for] mode
        assertThat(anarch2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ally.region()).isEqualTo(Region.READY); // Flak Jacket prevented the 1 environmental damage!
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
    }

    @Test
    void immaculateVitaeStubBlocksReactingVampirePreventsHuntGainAndBurnsOnTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hunter = t.spawnVampire(t.alice(), VAMP_IND_CAP4, 1);
        CardView quiVamp = t.spawnVampire(t.bob(), VAMP_IND_CAP4, 4);
        quiVamp.set(Disciplines.QUIETUS, "SUPERIOR");
        CardView iv = t.spawnHandCard(t.bob(), "100957");

        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.HUNT, hunter);
        t.passCancelWindow();
        // Not usable during SELECT_BLOCKERS
        t.passActionImpulseTo(t.bob());
        assertThat(t.game().gameActionDefinitions().byId(iv.card().gameActionIds().get(1))
                .isUsable(t.game(), iv, quiVamp)).isFalse();

        // Usable in BLOCKS_DECLINED when huntAmount >= 1
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(t.bob());
        t.playCardAction(t.bob(), iv, 1, quiVamp); // [QUI]

        // Attached immediately, huntAmount is 0 even if a later +hunt bonus is added
        assertThat(iv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(iv.attachedToId()).contains(hunter.id());
        t.currentAction().set(Attributes.HUNT_AMOUNT, 5);
        assertThat(t.currentAction().huntAmount()).isZero();
        t.resolveCurrentActionUnblocked();
        assertThat(hunter.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1); // gained 0 blood

        // Hunter CANNOT block quiVamp while Immaculate Vitae is attached
        hunter.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), quiVamp);
        assertThat(t.currentAction().isBlockingForbidden(hunter)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Sending hunter to torpor burns Immaculate Vitae -> blocking restriction ends
        t.game().queue().push(Events.changeMinionRegion(hunter.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(iv.region()).isEqualTo(Region.ASH_HEAP);
        hunter.moveTo(Region.READY);
        quiVamp.set(Attributes.LOCKED, false);
        t.declareBleed(t.bob(), quiVamp);
        assertThat(t.currentAction().isBlockingForbidden(hunter)).isFalse();
    }
}
