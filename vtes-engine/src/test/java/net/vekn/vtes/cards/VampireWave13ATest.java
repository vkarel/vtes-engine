package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;

import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 13A Group 4 crypt vampires (25 special-text vampires:
 * {@code 200008}, {@code 200011}, {@code 200013}, {@code 200046}, {@code 200050}, {@code 200065},
 * {@code 200073}, {@code 200087}, {@code 200108}, {@code 200111}, {@code 200114}, {@code 200130},
 * {@code 200138}, {@code 200141}, {@code 200147}, {@code 200153}, {@code 200154}, {@code 200168},
 * {@code 200176}, {@code 200177}, {@code 200187}, {@code 200191}, {@code 200200}, {@code 200231},
 * {@code 200237}).
 */
class VampireWave13ATest {

    private static final String VAMP_TOREADOR = "201444";       // Victoria Ash (Toreador, cap 6)
    private static final String VAMP_LASOMBRA = "200003";       // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_TZIMISCE = "200980";       // Meshenka (Tzimisce, cap 8)
    private static final String VAMP_MALKAVIAN = "201443";      // Victoria (Malkavian, cap 5)
    private static final String VAMP_LAIBON_UNCTRL = "200008";  // Abiku (Laibon)
    private static final String VAMP_BANU_HAQIM = "201495";     // Yusuf (Banu Haqim, cap 5)

    private static final String CARD_BLOOD_FURY = "100201";     // Combat card (1 blood)
    private static final String CARD_THE_EMBRACE = "100633";    // putsVampireInPlay (2 blood)
    private static final String CARD_BASTARD_SWORD = "100139";  // Melee weapon Equipment (1 pool)
    private static final String CARD_SER_ACTION = "100395";     // Concordance ([ser] Action, 1 blood)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna Event)
    private static final String CARD_POLITICAL = "100059";      // Anarchist Uprising (Political Action)
    private static final String CARD_ORUN = "101331";           // Orun (Master)
    private static final String CARD_FILLER = "100199";         // Blood Doll (Master)

    @Test
    void stealthBleedInterceptCostAndActionAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(alice, CARD_FILLER);
            t.spawnHandCard(bob, CARD_FILLER);
        }

        CardView abiku = t.spawnVampire(alice, "200008", 4);
        CardView adana = t.spawnVampire(alice, "200011", 11);
        CardView adhiambo = t.spawnVampire(alice, "200013", 6);
        CardView alexis = t.spawnVampire(alice, "200050", 8);
        CardView amenophobis = t.spawnVampire(alice, "200073", 7);
        CardView antara = t.spawnVampire(alice, "200108", 8);
        CardView antoinette = t.spawnVampire(alice, "200111", 4);
        CardView arriette = t.spawnVampire(alice, "200141", 3);
        CardView azaneal = t.spawnVampire(alice, "200154", 7);
        CardView dieudonne = t.spawnVampire(alice, "200168", 9);
        CardView blackAnnis = t.spawnVampire(alice, "200200", 9);
        CardView callirus = t.spawnVampire(alice, "200237", 5);

        CardView bobToreador = t.spawnVampire(bob, VAMP_TOREADOR, 6);
        CardView bobSabbat = t.spawnVampire(bob, VAMP_LASOMBRA, 2);
        CardView bobSword = t.attachInPlayCard(bob, bobToreador, CARD_BASTARD_SWORD);
        CardView callirusAttached = t.attachInPlayCard(alice, callirus, CARD_BASTARD_SWORD);
        CardView aliceLibDraw = t.spawnLibraryCard(alice, CARD_FILLER);
        t.game().reconcile();

        // Callirus (200237): unlock phase burn 1 blood to burn 1 card attached to him
        t.enterUnlockPhase(alice);
        int calBlood = callirus.blood();
        t.playAction(alice, "200237:unlock_burn_attached", alice, callirus,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, callirusAttached));
        assertThat(callirus.blood()).isEqualTo(calBlood - 1);
        assertThat(callirusAttached.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        t.enterMinionPhase(alice);

        // Adana de Sforza (200011): combat cards cost -1 blood; Azaneal (200154): putsVampireInPlay costs -1 blood
        var adanaCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.game().cards().byId(CARD_BLOOD_FURY), null, GameActionType.COMBAT,
                adana, alice, null, 1, 0, 0, 0));
        assertThat(adanaCost.bloodCost()).isZero();
        var azanealCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.game().cards().byId(CARD_THE_EMBRACE), null, GameActionType.ACTION,
                azaneal, alice, null, 2, 0, 0, 0));
        assertThat(azanealCost.bloodCost()).isEqualTo(1);

        // Abiku (200008): +1 stealth when hunting (base hunt +1 + Abiku +1 = 2)
        t.playAction(alice, StandardGameActions.HUNT, abiku, abiku);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Adhiambo (200013): +1 stealth equipping weapon from hand (base 1 + Adhiambo 1 = 2)
        CardView swordHand = t.spawnHandCard(alice, CARD_BASTARD_SWORD);
        String swordActionId = t.game().cards().byId(CARD_BASTARD_SWORD)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, swordActionId, adhiambo, swordHand);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Alexis Sorokin (200050): +1 bleed vs ready Toreador; D steal equipment
        int bobPoolBeforeAlexis = bob.pool();
        t.declareBleed(alice, alexis);
        t.resolveCurrentActionUnblocked();
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeAlexis - 2);
        alexis.set(Attributes.LOCKED, false);
        t.playAction(alice, "200050:steal_equipment", alexis, alexis,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobToreador),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobSword));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSword.optionalId(Attributes.ATTACHED_TO)).contains(alexis.id());

        // Amenophobis (200073): +1 bleed vs Edge holder; draw 1 card after any successful [ser] action
        t.game().view().set(Attributes.EDGE_HOLDER, bob.id());
        int bobPoolBeforeAm = bob.pool();
        t.declareBleed(alice, amenophobis);
        t.resolveCurrentActionUnblocked();
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeAm - 2);
        amenophobis.set(Attributes.LOCKED, false);
        CardView concordance = t.spawnHandCard(alice, CARD_SER_ACTION);
        String serActionId = t.game().cards().byId(CARD_SER_ACTION)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, serActionId, amenophobis, concordance);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().gameActionDefinitions().byId("200073:ser_draw")
                .isUsable(t.game(), amenophobis, alice)).isTrue();
        t.playAction(alice, "200073:ser_draw", alice, amenophobis);
        assertThat(aliceLibDraw.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        while (t.game().view().currentGameAction().isPresent()) {
            CardView discard = alice.hand().stream()
                    .filter(c -> !c.id().equals(aliceLibDraw.id()))
                    .findFirst().orElseThrow();
            t.provideArg(alice, Attributes.TARGET_CARD, discard);
        }
        alice.set(Attributes.FRAGMENT_DISCARD_PENDING, (String) null);
        t.resolveCurrentActionUnblocked();

        // Antoinette Dubois (200111): Toreador cannot block her
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, antoinette, bobToreador)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, antoinette, bobSabbat)).isFalse();

        // Arriette Sylla (200141): -1 bleed without Orun, normal bleed with Orun
        int bobPoolBeforeArr = bob.pool();
        t.declareBleed(alice, arriette);
        t.resolveCurrentActionUnblocked();
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeArr); // 1 - 1 = 0
        t.attachInPlayCard(alice, arriette, CARD_ORUN);
        arriette.set(Attributes.LOCKED, false);
        arriette.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t.declareBleed(alice, arriette);
        t.resolveCurrentActionUnblocked();
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeArr - 1);

        // Baron Dieudonne (200168): burn 1 blood during POST_ACTION to unlock after successful action
        t.declareBleed(alice, dieudonne);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(dieudonne.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        int dieuBlood = dieudonne.blood();
        t.playAction(alice, "200168:unlock", alice, dieudonne);
        t.passActionImpulse(alice);
        assertThat(dieudonne.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(dieudonne.blood()).isEqualTo(dieuBlood - 1);
        // Outside POST_ACTION, Baron Dieudonne cannot unlock
        dieudonne.set(Attributes.LOCKED, true);
        assertThat(alice.gameActionEntries().stream()
                .filter(e -> "200168:unlock".equals(e.definition().id()))
                .anyMatch(e -> e.definition().isUsable(t.game(), dieudonne, alice)))
                .isFalse();

        // Black Annis (200200): D enter combat with predator/prey minion (free); other non-hunt actions cost +1 blood
        int annisBlood = blackAnnis.blood();
        t.playAction(alice, "200200:enter_combat", blackAnnis, blackAnnis,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSabbat));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(blackAnnis.blood()).isEqualTo(annisBlood);
        blackAnnis.set(Attributes.LOCKED, false);
        t.declareBleed(alice, blackAnnis);
        t.resolveCurrentActionUnblocked();
        assertThat(blackAnnis.blood()).isEqualTo(annisBlood - 1);

        // Antara (200108): Independent; +1 intercept vs Sabbat; burns 1 blood after Gehenna event
        assertThat(antara.optionalEnum(Attributes.SECT, Sect.class, null)).isEqualTo(Sect.INDEPENDENT);
        t.enterMinionPhase(bob);
        ActionView sabbatBleed = t.declareBleed(bob, bobSabbat);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), sabbatBleed, bobSabbat, antara)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        int antaraBlood = antara.blood();
        t.enterDiscardPhase(bob);
        CardView gehenna = t.spawnHandCard(bob, CARD_GEHENNA);
        String gehennaActionId = t.game().cards().byId(CARD_GEHENNA)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(bob, gehennaActionId, bob, gehenna);
        assertThat(antara.blood()).isEqualTo(antaraBlood - 1);
    }

    @Test
    void combatAndBlockAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView alessandro = t.spawnVampire(alice, "200046", 4);
        CardView alexis = t.spawnVampire(alice, "200050", 8);
        CardView andy = t.spawnVampire(alice, "200087", 1);
        CardView anton = t.spawnVampire(alice, "200114", 9);
        CardView assad = t.spawnVampire(alice, "200147", 3); // cap 5, starts at 3 blood
        CardView batsheva = t.spawnVampire(alice, "200176", 6);
        CardView cagliostro = t.spawnVampire(alice, "200231", 8);

        CardView bobLasombra = t.spawnVampire(bob, VAMP_LASOMBRA, 2);
        CardView bobTzimisce = t.spawnVampire(bob, VAMP_TZIMISCE, 8);
        CardView bobMalkavian = t.spawnVampire(bob, VAMP_MALKAVIAN, 5);
        t.game().reconcile();

        // Alessandro Garcia (200046): +1 strength vs Lasombra
        CombatView alessCombat = t.startStandaloneCombat(alessandro, bobLasombra);
        assertThat(alessandro.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        alessCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(alessandro.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);

        // Alexis Sorokin (200050): once/combat strike: dodge
        CombatView alexisCombat = t.startCombatAtStep(alexis, bobLasombra, CombatStep.CHOOSE_STRIKES, alice);
        t.playAction(alice, "200050:dodge", alexis, alexis);
        assertThat(alexis.isUsedInCombat("200050:dodge")).isTrue();
        alexisCombat.enterEndOfCombat();
        t.finishCombat();

        // Andy (200087): older opposing vampire gets 1 optional press each combat
        CombatView andyCombat = t.startStandaloneCombat(andy, bobMalkavian);
        andyCombat.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        andyCombat.set(Attributes.IMPULSE_PLAYER, bob.id());
        t.playAction(bob, "200087:older_opponent_press", bobMalkavian, andy);
        assertThat(bobMalkavian.isUsedInCombat("200087:older_opponent_press")).isTrue();
        andyCombat.enterEndOfCombat();
        t.finishCombat();

        // Antón de Concepción (200114): 1 optional maneuver during first round of combat
        CombatView antonCombat = t.startStandaloneCombat(anton, bobLasombra);
        antonCombat.set(Attributes.COMBAT_STEP, CombatStep.DETERMINE_RANGE);
        antonCombat.set(Attributes.IMPULSE_PLAYER, alice.id());
        t.playAction(alice, "200114:round1_maneuver", anton, anton);
        assertThat(anton.isUsedInCombat("200114:round1_maneuver")).isTrue();
        antonCombat.enterEndOfCombat();
        t.finishCombat();

        // Batsheva (200176): +1 strength vs Tzimisce; Batsheva (ADV) (200177): +1 vs Malkavian, MERGED +1 innate + Tzimisce
        CombatView batCombat = t.startStandaloneCombat(batsheva, bobTzimisce);
        assertThat(batsheva.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        batCombat.enterEndOfCombat();
        t.finishCombat();
        batsheva.burn();
        t.pushAndHandle(Events.checkGameState());

        CardView batshevaAdv = t.spawnVampire(alice, "200177", 6);
        CombatView batAdvMalk = t.startStandaloneCombat(batshevaAdv, bobMalkavian);
        assertThat(batshevaAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        batshevaAdv.set(Attributes.MERGED, true);
        assertThat(batshevaAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(3); // 1 + 1 merged + 1 vs Malk
        batAdvMalk.enterEndOfCombat();
        t.finishCombat();

        // Cagliostro (200231): +1 discard phase action; if blocked & combat occurs, +1 corruption counter on blocker after combat
        assertThat(alice.extraDiscardPhaseActions()).isEqualTo(1);
        t.enterMinionPhase(alice);
        t.declareBleed(alice, cagliostro);
        t.passActionImpulse(alice);
        t.declareBlock(bob, bobMalkavian);
        t.passActionImpulseTo(alice);
        t.declareBlocked(alice);
        t.passActionImpulse(bob);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(MinionActionResolvers.corruptionCounters(bobMalkavian, alice.id())).isEqualTo(1);

        // Assad Salhoum (200147): gains 1 blood when he successfully blocks (before combat begins)
        t.enterMinionPhase(bob);
        int assadBlood = assad.blood();
        t.declareBleed(bob, bobLasombra);
        t.passActionImpulse(bob);
        t.declareBlock(alice, assad);
        t.passActionImpulseTo(bob);
        t.declareBlocked(bob);
        t.passActionImpulse(alice);
        assertThat(assad.blood()).isEqualTo(assadBlood + 1);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void referendumAndDiscardPhaseAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView amaravati = t.spawnVampire(alice, "200065", 8);
        CardView aliceBanu = t.spawnVampire(alice, VAMP_BANU_HAQIM, 5);
        CardView aren = t.spawnVampire(alice, "200130", 7);
        CardView armin = t.spawnVampire(alice, "200138", 10);
        CardView ayo = t.spawnVampire(alice, "200153", 10);
        CardView bela = t.spawnVampire(alice, "200187", 10);
        CardView bernard = t.spawnVampire(alice, "200191", 5);
        CardView unctrlLaibon = t.spawnUncontrolled(alice, VAMP_LAIBON_UNCTRL, 0);

        CardView bobSmall = t.spawnVampire(bob, VAMP_LASOMBRA, 2); // cap 2
        CardView bobVoter = t.spawnVampire(bob, "201260", 7); // Sabbat Archbishop (2 votes)
        t.game().reconcile();

        // Ayo Igoli (200153): +1 vote per ready titled vampire controlled (armin = 1); discard phase move 2 blood to Laibon
        assertThat(ReferendumModifier.minionVoteBonus(
                t.game(), Mockito.mock(ReferendumView.class), ayo)).isEqualTo(1);
        t.enterDiscardPhase(alice);
        alice.set(Attributes.DISCARD_ACTIONS, 1);
        int ayoBlood = ayo.blood();
        t.playAction(alice, "200153:discard_move_blood", alice, ayo,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, unctrlLaibon));
        assertThat(ayo.blood()).isEqualTo(ayoBlood - 2);
        assertThat(unctrlLaibon.blood()).isEqualTo(2);

        t.enterMinionPhase(alice);

        // Aren, Priest of Eshu (200130): +1 stealth political; opposing voters burn 1 blood when tallied
        CardView pol1 = t.spawnHandCard(alice, CARD_POLITICAL);
        String polId = t.game().cards().byId(CARD_POLITICAL)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, polId, aren, pol1);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // base 1 + Aren 1 = 2
        t.resolveCurrentActionUnblocked();
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        // Amaravati (200065): burn 2 blood -> each ready Banu Haqim controlled gets +1 vote
        int amarBlood = amaravati.blood();
        t.playAction(alice, "200065:banu_votes", amaravati, amaravati);
        assertThat(amaravati.blood()).isEqualTo(amarBlood - 2);
        ReferendumView ref1 = t.game().view().currentReferendum().orElseThrow();
        assertThat(ref1.totalVotesForMinion(amaravati)).isEqualTo(1);
        assertThat(ref1.totalVotesForMinion(aliceBanu)).isEqualTo(1);
        // Bela Kardoza (200187): burn X blood for +X votes
        int belaBlood = bela.blood();
        t.playAction(alice, "200187:burn_x_votes", bela, bela,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "3"));
        assertThat(bela.blood()).isEqualTo(belaBlood - 3);
        assertThat(ref1.totalVotesForMinion(bela)).isEqualTo(3);

        t.castVotes(alice, bela, VoteSide.FOR, 3);
        t.passReferendumImpulse(alice);
        int bobVoterBlood = bobVoter.blood();
        t.castVotes(bob, bobVoter, VoteSide.AGAINST, 2);
        t.passReferendumImpulse(bob);
        t.passReferendumImpulse(alice);
        // Aren punished bobVoter for casting votes AGAINST!
        assertThat(bobVoter.blood()).isEqualTo(bobVoterBlood - 1);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.resolveCurrentActionUnblocked();

        // Armin Brenner (200138): +1 pool after a referendum called by Armin passes
        CardView pol2 = t.spawnHandCard(alice, CARD_POLITICAL);
        int aliceReadyVamps = (int) t.game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> alice.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(t.game(), v))
                .count();
        int alicePoolBeforeArmin = alice.pool();
        t.playAction(alice, polId, armin, pol2);
        t.resolveCurrentActionUnblocked();
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.castVotes(alice, armin, VoteSide.FOR, 2);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.resolveCurrentActionUnblocked();
        // Anarchist Uprising / Ancilla Empowerment burns 1 pool per vampire; Armin gains +1 pool!
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeArmin - aliceReadyVamps + 1);

        // Bernard, the Scourge (200191): +1 stealth political action to call blood hunt on cap <= 4 vampire (target chosen in terms)
        t.playAction(alice, "200191:blood_hunt_small", bernard, bernard);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(alice, Attributes.TARGET_MINION, bobSmall.id());
        ReferendumView bhRef = t.game().view().currentReferendum().orElseThrow();
        assertThat(bhRef.isBloodHunt()).isTrue();
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.castVotes(alice, armin, VoteSide.FOR, 2);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        assertThat(bobSmall.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }
}
